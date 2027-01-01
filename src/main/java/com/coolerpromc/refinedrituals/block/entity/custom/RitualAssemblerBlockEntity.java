package com.coolerpromc.refinedrituals.block.entity.custom;

import com.coolerpromc.refinedrituals.block.custom.RitualAssemblerBlock;
import com.coolerpromc.refinedrituals.block.entity.ModBlockEntities;
import com.coolerpromc.refinedrituals.compat.refinedtypes.RefinedTypesCompat;
import com.coolerpromc.refinedrituals.config.ServerConfig;
import com.coolerpromc.refinedrituals.core.AssemblerStatus;
import com.coolerpromc.refinedrituals.ritual.FluidAmount;
import com.coolerpromc.refinedrituals.ritual.NetworkAccess;
import com.coolerpromc.refinedrituals.ritual.RitualJob;
import com.coolerpromc.refinedrituals.ritual.RitualProfiles;
import com.coolerpromc.refinedrituals.util.ItemHelper;
import com.coolerpromc.refinedrituals.util.NbtHelper;
import com.coolerpromc.refinedrituals.util.PatternPushHelper;
import com.coolerpromc.refinedrituals.util.ResourceHelper;
import com.mojang.serialization.Codec;
import com.refinedmods.refinedstorage.api.autocrafting.Ingredient;
import com.refinedmods.refinedstorage.api.autocrafting.Pattern;
import com.refinedmods.refinedstorage.api.autocrafting.task.ExternalPatternSink;
import com.refinedmods.refinedstorage.api.core.Action;
import com.refinedmods.refinedstorage.api.network.Network;
import com.refinedmods.refinedstorage.api.network.energy.EnergyNetworkComponent;
import com.refinedmods.refinedstorage.api.network.impl.node.SimpleNetworkNode;
import com.refinedmods.refinedstorage.api.network.storage.StorageNetworkComponent;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.api.storage.Actor;
import com.refinedmods.refinedstorage.common.api.support.network.AbstractNetworkNodeContainerBlockEntity;
import com.refinedmods.refinedstorage.common.api.support.network.InWorldNetworkNodeContainer;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Nameable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class RitualAssemblerBlockEntity extends AbstractNetworkNodeContainerBlockEntity<SimpleNetworkNode> implements Nameable {
    private static final Codec<List<FluidAmount>> FLUIDS_CODEC = FluidAmount.CODEC.listOf();
    private static final Actor ACTOR = () -> "Ritual Assembler";
    private static final boolean REFINED_TYPES_LOADED = ModList.get().isLoaded("refinedtypes");
    private static final double POWER_RESERVE = 0.25;
    private static final int DETECT_INTERVAL = 100;
    private static final int REFUSED_DISPLAY_TICKS = 40;
    private static final int REFUSED_RETRY_TICKS = 20;
    private static final int ABORT_COOLDOWN = 20;

    private @Nullable BlockPos linkedCore;
    private @Nullable BlockPos detectedCore;
    private @Nullable RitualJob currentJob;
    private @Nullable RitualJob preparedJob;
    private List<ResourceAmount> preparedResources = List.of();
    private @Nullable Direction autocrafterSide;
    private final List<ItemStack> outputBuffer = new ArrayList<>();
    private final List<FluidAmount> fluidBuffer = new ArrayList<>();
    private boolean emitting = false;
    private int pollTicks = 0;
    private int detectCooldown = 0;
    private int abortCooldown = 0;
    private long lastRefusedTime = Long.MIN_VALUE;
    private @Nullable Pattern refusedPattern;

    public RitualAssemblerBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.RITUAL_ASSEMBLER_BE.get(), pos, blockState, new SimpleNetworkNode(0));
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        if (!(level instanceof ServerLevel serverLevel)) return;

        if (this.detectCooldown > 0) {
            this.detectCooldown--;
        }
        if (this.abortCooldown > 0) {
            this.abortCooldown--;
        }

        if (this.currentJob != null) {
            this.currentJob.supplyPower(serverLevel, createNetworkAccess(serverLevel, this.autocrafterSide));
        }

        int pollInterval = ServerConfig.CONFIG.pollInterval.get();
        this.pollTicks++;
        if (this.pollTicks < pollInterval) return;
        this.pollTicks = 0;

        if (this.currentJob != null) {
            this.currentJob.tick(serverLevel, pollInterval, createNetworkAccess(serverLevel, this.autocrafterSide), this.outputBuffer);
            collectFluids(this.currentJob);
            clearFinishedJob();
            setChanged();
        }

        returnOutputs(serverLevel);
        returnFluids(serverLevel);
        updateNetworkNode();
        updateRedstone(serverLevel);
        updateWorkingState(serverLevel);
    }

    public ExternalPatternSink.Result prepareJob(ServerLevel level, Collection<ResourceAmount> resources, Direction autocrafterSide) {
        Pattern pattern = PatternPushHelper.getCurrentPattern();
        if (!isIdle()) {
            return ExternalPatternSink.Result.LOCKED;
        }
        if (pattern == null || !hasAllInputs(pattern, resources)) {
            return ExternalPatternSink.Result.REJECTED;
        }

        BlockPos corePos = findCore(level);
        if (corePos == null) {
            return ExternalPatternSink.Result.SKIPPED;
        }

        Optional<RitualProfiles.Match> match = RitualProfiles.find(level, level.getBlockState(corePos));
        if (match.isEmpty()) {
            return ExternalPatternSink.Result.SKIPPED;
        }

        if (match.get().profile().usesFakePlayer() && pattern.equals(this.refusedPattern) && level.getGameTime() - this.lastRefusedTime < REFUSED_RETRY_TICKS) {
            return ExternalPatternSink.Result.REJECTED;
        }

        RitualJob job = RitualJob.start(level, corePos, match.get(), pattern.layout().outputs(), resources, createNetworkAccess(level, autocrafterSide));
        if (job == null) {
            this.lastRefusedTime = level.getGameTime();
            this.refusedPattern = pattern;
            return ExternalPatternSink.Result.REJECTED;
        }

        PatternPushHelper.setPreparedAssembler(this);
        this.preparedJob = job;
        this.preparedResources = List.copyOf(resources);
        return ExternalPatternSink.Result.ACCEPTED;
    }

    public ExternalPatternSink.Result startPreparedJob(Collection<ResourceAmount> resources, Direction autocrafterSide) {
        if (this.preparedJob == null || !this.preparedResources.equals(List.copyOf(resources))) {
            return ExternalPatternSink.Result.REJECTED;
        }

        this.currentJob = this.preparedJob;
        this.preparedJob = null;
        this.preparedResources = List.of();
        this.autocrafterSide = autocrafterSide;
        this.lastRefusedTime = Long.MIN_VALUE;
        this.refusedPattern = null;
        this.pollTicks = 0;
        setChanged();
        return ExternalPatternSink.Result.ACCEPTED;
    }

    public void discardPreparedJob() {
        if (this.preparedJob != null && this.level instanceof ServerLevel serverLevel) {
            this.preparedJob.cancel(serverLevel, new ArrayList<>());
        }
        this.preparedJob = null;
        this.preparedResources = List.of();
    }

    private static boolean hasAllInputs(Pattern pattern, Collection<ResourceAmount> resources) {
        return resources.stream().mapToLong(ResourceAmount::amount).sum() == pattern.layout().ingredients().stream().mapToLong(Ingredient::amount).sum();
    }

    public boolean isIdle() {
        return this.currentJob == null && this.preparedJob == null && this.outputBuffer.isEmpty() && this.fluidBuffer.isEmpty() && this.abortCooldown <= 0;
    }

    @Override
    public Component getName() {
        BlockPos corePos = this.linkedCore != null ? this.linkedCore : this.detectedCore;
        if (corePos != null && this.level != null && this.level.isLoaded(corePos)) {
            return this.level.getBlockState(corePos).getBlock().getName();
        }
        return getBlockState().getBlock().getName();
    }

    private @Nullable BlockPos findCore(ServerLevel level) {
        if (this.linkedCore != null) {
            return this.linkedCore;
        }

        if (this.detectedCore != null && level.isLoaded(this.detectedCore) && RitualProfiles.find(level, level.getBlockState(this.detectedCore)).isPresent()) {
            return this.detectedCore;
        }

        if (this.detectCooldown <= 0) {
            this.detectCooldown = DETECT_INTERVAL;
            this.detectedCore = RitualProfiles.findNearestCore(level, this.worldPosition, ServerConfig.CONFIG.autoDetectRadius.get()).orElse(null);
        }
        return this.detectedCore;
    }

    private NetworkAccess createNetworkAccess(ServerLevel level, @Nullable Direction side) {
        return new NetworkAccess() {
            @Override
            public ItemStack extract(Predicate<ItemStack> filter) {
                return extractFromNetwork(level, side, filter);
            }

            @Override
            public boolean contains(Predicate<ItemStack> filter) {
                Network network = findNetwork(level, side);
                return network != null && findInNetwork(network.getComponent(StorageNetworkComponent.class), filter) != null;
            }

            @Override
            public long extractEnergy(long amount) {
                Network network = findNetwork(level, side);
                return network == null ? 0 : extractEnergyFromNetwork(network, amount);
            }

            @Override
            public long extractSource(long amount, boolean simulate) {
                Network network = REFINED_TYPES_LOADED ? findNetwork(level, side) : null;
                return network == null ? 0 : RefinedTypesCompat.extractSource(network.getComponent(StorageNetworkComponent.class), amount, simulate, ACTOR);
            }

            @Override
            public void insertSource(long amount) {
                Network network = REFINED_TYPES_LOADED ? findNetwork(level, side) : null;
                if (network != null) {
                    RefinedTypesCompat.insertSource(network.getComponent(StorageNetworkComponent.class), amount, ACTOR);
                }
            }
        };
    }

    private static long extractEnergyFromNetwork(Network network, long amount) {
        long energy = REFINED_TYPES_LOADED ? RefinedTypesCompat.extractEnergy(network.getComponent(StorageNetworkComponent.class), amount, ACTOR) : 0;
        if (energy >= amount) {
            return energy;
        }

        EnergyNetworkComponent energyComponent = network.getComponent(EnergyNetworkComponent.class);
        long availableEnergy = energyComponent.getStored() - (long) (energyComponent.getCapacity() * POWER_RESERVE);
        long networkEnergy = Math.min(amount - energy, availableEnergy);
        return networkEnergy <= 0 ? energy : energy + energyComponent.extract(networkEnergy);
    }

    private @Nullable Network findNetwork(ServerLevel level, @Nullable Direction side) {
        if (side != null) {
            BlockPos autocrafterPos = this.worldPosition.relative(side);
            if (level.isLoaded(autocrafterPos) && level.getBlockEntity(autocrafterPos) instanceof AbstractNetworkNodeContainerBlockEntity<?> autocrafter) {
                for (InWorldNetworkNodeContainer container : autocrafter.getContainerProvider().getContainers()) {
                    Network network = container.getNode().getNetwork();
                    if (network != null) {
                        return network;
                    }
                }
            }
        }
        return this.mainNetworkNode.getNetwork();
    }

    private void updateNetworkNode() {
        boolean active = this.mainNetworkNode.getNetwork() != null;
        if (this.mainNetworkNode.isActive() != active) {
            this.mainNetworkNode.setActive(active);
        }
    }

    private ItemStack extractFromNetwork(ServerLevel level, @Nullable Direction side, Predicate<ItemStack> filter) {
        Network network = findNetwork(level, side);
        if (network == null) {
            return ItemStack.EMPTY;
        }

        StorageNetworkComponent storage = network.getComponent(StorageNetworkComponent.class);
        ItemResource resource = findInNetwork(storage, filter);
        return resource == null || storage.extract(resource, 1, Action.EXECUTE, ACTOR) != 1 ? ItemStack.EMPTY : resource.toItemStack();
    }

    private static @Nullable ItemResource findInNetwork(StorageNetworkComponent storage, Predicate<ItemStack> filter) {
        ItemResource bestResource = null;
        int bestDurability = Integer.MAX_VALUE;
        for (ResourceAmount resourceAmount : storage.getAll()) {
            if (!(resourceAmount.resource() instanceof ItemResource resource)) continue;

            ItemStack stack = resource.toItemStack();
            int durability = stack.getMaxDamage() - stack.getDamageValue();
            if (filter.test(stack) && (bestResource == null || durability < bestDurability)) {
                bestResource = resource;
                bestDurability = durability;
            }
        }
        return bestResource;
    }

    private void returnOutputs(ServerLevel level) {
        if (this.outputBuffer.isEmpty()) return;

        Network network = findNetwork(level, this.autocrafterSide);
        if (network == null) return;

        StorageNetworkComponent storage = network.getComponent(StorageNetworkComponent.class);
        boolean changed = false;
        for (ItemStack stack : this.outputBuffer) {
            long inserted = storage.insert(ItemResource.ofItemStack(stack), stack.getCount(), Action.EXECUTE, ACTOR);
            if (inserted > 0) {
                stack.shrink((int) inserted);
                changed = true;
            }
        }

        if (changed) {
            this.outputBuffer.removeIf(ItemStack::isEmpty);
            setChanged();
        }
    }

    private void returnFluids(ServerLevel level) {
        if (this.fluidBuffer.isEmpty()) return;

        Network network = findNetwork(level, this.autocrafterSide);
        if (network == null) return;

        StorageNetworkComponent storage = network.getComponent(StorageNetworkComponent.class);
        List<FluidAmount> remainingFluids = new ArrayList<>();
        for (FluidAmount fluid : this.fluidBuffer) {
            long inserted = storage.insert(fluid.fluid(), fluid.amount(), Action.EXECUTE, ACTOR);
            if (inserted < fluid.amount()) {
                remainingFluids.add(new FluidAmount(fluid.fluid(), fluid.amount() - inserted));
            }
        }

        if (!remainingFluids.equals(this.fluidBuffer)) {
            this.fluidBuffer.clear();
            this.fluidBuffer.addAll(remainingFluids);
            setChanged();
        }
    }

    private void updateRedstone(ServerLevel level) {
        boolean shouldEmit = this.currentJob != null && this.currentJob.shouldEmitRedstone(level);
        if (shouldEmit != this.emitting) {
            this.emitting = shouldEmit;
            level.updateNeighborsAt(this.worldPosition, getBlockState().getBlock());
            setChanged();
        }
    }

    private void updateWorkingState(ServerLevel level) {
        boolean working = this.currentJob != null;
        if (getBlockState().getValue(RitualAssemblerBlock.WORKING) != working) {
            level.setBlock(this.worldPosition, getBlockState().setValue(RitualAssemblerBlock.WORKING, working), Block.UPDATE_CLIENTS);
        }
    }

    private void clearFinishedJob() {
        if (this.currentJob == null || !this.currentJob.isFinished()) return;

        this.abortCooldown = this.currentJob.isAborted() ? ABORT_COOLDOWN : 0;
        this.currentJob = null;
    }

    private void collectFluids(RitualJob job) {
        for (FluidAmount fluid : job.takeReturnedFluids()) {
            FluidAmount existingFluid = this.fluidBuffer.stream().filter(bufferedFluid -> bufferedFluid.fluid().equals(fluid.fluid())).findFirst().orElse(null);
            this.fluidBuffer.remove(existingFluid);
            this.fluidBuffer.add(existingFluid == null ? fluid : new FluidAmount(fluid.fluid(), existingFluid.amount() + fluid.amount()));
        }
    }

    public void cancelJob() {
        if (this.currentJob != null && this.level instanceof ServerLevel serverLevel) {
            this.currentJob.stop(serverLevel, this.outputBuffer);
            collectFluids(this.currentJob);
            clearFinishedJob();
            setChanged();
        }
    }

    public AssemblerStatus getStatus(ServerLevel level) {
        BlockPos corePos = this.currentJob != null ? this.currentJob.getCorePos() : findCore(level);
        Component coreName = Component.empty();
        ItemStack coreStack = ItemStack.EMPTY;
        boolean validCore = corePos != null;
        boolean disabledCore = false;
        if (corePos != null && level.isLoaded(corePos)) {
            BlockState coreState = level.getBlockState(corePos);
            coreName = coreState.getBlock().getName();
            coreStack = new ItemStack(coreState.getBlock().asItem());
            validCore = RitualProfiles.find(level, coreState).isPresent();
            disabledCore = RitualProfiles.isDisabledCore(level, coreState);
        }

        boolean linked = this.linkedCore != null;
        if (this.currentJob != null) {
            List<ItemStack> missingEssences = this.currentJob.getMissingEssences();
            List<ItemStack> neededItems = missingEssences.isEmpty() ? this.currentJob.getNeededItems() : missingEssences;
            AssemblerStatus.State state = AssemblerStatus.State.WORKING;
            if (this.currentJob.isRecovering()) {
                state = AssemblerStatus.State.RECOVERING;
            } else if (!missingEssences.isEmpty()) {
                state = AssemblerStatus.State.NEEDS_ESSENCE;
            } else if (this.currentJob.isOutOfPower()) {
                state = AssemblerStatus.State.NO_POWER;
            } else if (this.currentJob.needsPickaxe()) {
                state = AssemblerStatus.State.NEEDS_PICKAXE;
            } else if (!neededItems.isEmpty()) {
                state = AssemblerStatus.State.NEEDS_ITEM;
            }
            return new AssemblerStatus(state, Optional.ofNullable(corePos), coreName, coreStack, linked, this.currentJob.getTicks(), this.currentJob.getTimeout(level),
                    this.currentJob.getInputs(), this.currentJob.getOutputs(), neededItems);
        }

        AssemblerStatus.State state = AssemblerStatus.State.IDLE;
        if (!this.outputBuffer.isEmpty() || !this.fluidBuffer.isEmpty()) {
            state = AssemblerStatus.State.RETURNING;
        } else if (corePos == null) {
            state = AssemblerStatus.State.NO_CORE;
        } else if (disabledCore) {
            state = AssemblerStatus.State.DISABLED_CORE;
        } else if (!validCore) {
            state = AssemblerStatus.State.INVALID_CORE;
        } else if (isPatternRefused(level)) {
            state = AssemblerStatus.State.PATTERN_REFUSED;
        }
        return new AssemblerStatus(state, Optional.ofNullable(corePos), coreName, coreStack, linked, 0, 0, ResourceHelper.toResourceAmounts(this.outputBuffer, this.fluidBuffer), List.of(), List.of());
    }

    private boolean isPatternRefused(ServerLevel level) {
        return this.lastRefusedTime != Long.MIN_VALUE && level.getGameTime() - this.lastRefusedTime <= REFUSED_DISPLAY_TICKS;
    }

    public void setLinkedCore(@Nullable BlockPos corePos) {
        this.linkedCore = corePos == null ? null : corePos.immutable();
        this.detectedCore = null;
        this.detectCooldown = 0;
        setChanged();
    }

    public boolean isEmitting() {
        return this.emitting;
    }

    public void onBroken() {
        if (this.level instanceof ServerLevel serverLevel) {
            if (this.currentJob != null) {
                this.currentJob.cancel(serverLevel, this.outputBuffer);
                collectFluids(this.currentJob);
                this.currentJob = null;
            }

            returnFluids(serverLevel);
            this.fluidBuffer.clear();
            for (ItemStack stack : this.outputBuffer) {
                Block.popResource(serverLevel, this.worldPosition, stack);
            }
            this.outputBuffer.clear();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.linkedCore != null) {
            NbtHelper.store(tag, registries, "linked_core", BlockPos.CODEC, this.linkedCore);
        }
        if (this.autocrafterSide != null) {
            NbtHelper.store(tag, registries, "autocrafter_side", Direction.CODEC, this.autocrafterSide);
        }
        NbtHelper.store(tag, registries, "output_buffer", ItemHelper.STACKS_CODEC, this.outputBuffer);
        NbtHelper.store(tag, registries, "fluid_buffer", FLUIDS_CODEC, this.fluidBuffer);
        tag.putBoolean("emitting", this.emitting);
        if (this.currentJob != null) {
            CompoundTag jobTag = new CompoundTag();
            this.currentJob.save(jobTag, registries);
            tag.put("job", jobTag);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.linkedCore = NbtHelper.read(tag, registries, "linked_core", BlockPos.CODEC).orElse(null);
        this.autocrafterSide = NbtHelper.read(tag, registries, "autocrafter_side", Direction.CODEC).orElse(null);
        this.outputBuffer.clear();
        this.outputBuffer.addAll(ItemHelper.copyStacks(NbtHelper.read(tag, registries, "output_buffer", ItemHelper.STACKS_CODEC).orElse(List.of())));
        this.fluidBuffer.clear();
        NbtHelper.read(tag, registries, "fluid_buffer", FLUIDS_CODEC).ifPresent(this.fluidBuffer::addAll);
        this.emitting = tag.getBoolean("emitting");
        this.currentJob = tag.contains("job") ? RitualJob.load(tag.getCompound("job"), registries).orElse(null) : null;
    }
}
