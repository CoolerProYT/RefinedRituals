package com.coolerpromc.refinedrituals.ritual;

import com.coolerpromc.refinedrituals.RefinedRituals;
import com.coolerpromc.refinedrituals.compat.actuallyadditions.EmpowererCompat;
import com.coolerpromc.refinedrituals.compat.arsnouveau.ArsNouveauCompat;
import com.coolerpromc.refinedrituals.compat.draconicevolution.FusionCraftingCompat;
import com.coolerpromc.refinedrituals.compat.forbiddenarcanus.ForgeEssenceSupply;
import com.coolerpromc.refinedrituals.compat.forbiddenarcanus.HephaestusForgeCompat;
import com.coolerpromc.refinedrituals.compat.powah.OrbPowerSupply;
import com.coolerpromc.refinedrituals.compat.rootsclassic.RootsClassicCompat;
import com.coolerpromc.refinedrituals.config.ServerConfig;
import com.coolerpromc.refinedrituals.util.FakePlayerHelper;
import com.coolerpromc.refinedrituals.util.HeldFluidHelper;
import com.coolerpromc.refinedrituals.util.ItemHelper;
import com.coolerpromc.refinedrituals.util.NbtHelper;
import com.coolerpromc.refinedrituals.util.PatternComponentHelper;
import com.coolerpromc.refinedrituals.util.ResourceHelper;
import com.mojang.serialization.Codec;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.common.support.resource.FluidResource;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class RitualJob {
    private static final Codec<List<BlockPos>> POSITIONS_CODEC = BlockPos.CODEC.listOf();
    private static final Codec<List<FluidFill>> FLUIDS_CODEC = FluidFill.CODEC.listOf();
    private static final Codec<List<BlockState>> STATES_CODEC = BlockState.CODEC.listOf();
    private static final BlockPos DEFAULT_RADIUS = new BlockPos(3, 1, 3);
    private static final int NETWORK_RETRY_TICKS = 20;
    private static final int HOLD_FLUID_TICKS = 100;
    private static final int MAX_ACTIVATIONS = 31;
    private static final int MAX_DISPLAY_ITEMS = 3;
    private static final int NO_CORE_INPUT = -1;
    private static final int INVALID_CORE_INPUT = -2;
    private static final boolean ROOTS_CLASSIC_LOADED = ModList.get().isLoaded("rootsclassic");
    private static final boolean POWAH_LOADED = ModList.get().isLoaded("powah");
    private static final boolean FORBIDDEN_ARCANUS_LOADED = ModList.get().isLoaded("forbidden_arcanus");
    private static final boolean ARS_NOUVEAU_LOADED = ModList.get().isLoaded("ars_nouveau");
    private static final boolean DRACONIC_EVOLUTION_LOADED = ModList.get().isLoaded("draconicevolution");
    private static final boolean ACTUALLY_ADDITIONS_LOADED = ModList.get().isLoaded("actuallyadditions");

    private final ResourceLocation profileId;
    private final BlockPos corePos;
    private final ItemStack mainOutput;
    private final List<ItemStack> outputs = new ArrayList<>();
    private final List<ItemStack> inputs = new ArrayList<>();
    private final List<ItemStack> activationItems = new ArrayList<>();
    private final List<ItemStack> missingItems = new ArrayList<>();
    private final List<FluidFill> fluids = new ArrayList<>();
    private final List<FluidAmount> fluidOutputs = new ArrayList<>();
    private final List<FluidAmount> returnedFluids = new ArrayList<>();

    private final List<BlockPos> filledPositions = new ArrayList<>();
    private boolean coreFilled = false;

    private final List<ItemStack> blocksToPlace = new ArrayList<>();
    private final List<BlockPos> placedPositions = new ArrayList<>();
    private final List<BlockState> placedStates = new ArrayList<>();
    private boolean justPlaced = false;
    private boolean stalled = false;
    private boolean braziersSynced = false;

    private final NetworkPowerSupply powerSupply = new NetworkPowerSupply();
    private final @Nullable OrbPowerSupply orbPowerSupply = POWAH_LOADED ? new OrbPowerSupply() : null;
    private @Nullable ForgeEssenceSupply essenceSupply = FORBIDDEN_ARCANUS_LOADED ? new ForgeEssenceSupply(0) : null;
    private @Nullable ItemFilter neededItem;
    private List<ItemStack> neededTools = List.of();
    private int ticks = 0;
    private int previousTicks = 0;
    private int finishedActivations = 0;
    private int recoverUntil = 0;
    private int nextNetworkTicks = 0;
    private int nextToolTicks = 0;
    private int nextToolCheckTicks = 0;
    private boolean toolMissing = false;
    private boolean finished = false;
    private boolean aborted = false;

    private RitualJob(ResourceLocation profileId, BlockPos corePos, ItemStack mainOutput) {
        this.profileId = profileId;
        this.corePos = corePos;
        this.mainOutput = mainOutput;
    }

    public static @Nullable RitualJob start(ServerLevel level, BlockPos corePos, RitualProfiles.Match match, List<ResourceAmount> patternOutputs, Collection<ResourceAmount> patternInputs, NetworkAccess network) {
        RitualProfile profile = match.profile();
        if (!profile.core().matches(level.getBlockState(corePos))) {
            return null;
        }

        boolean transformsWorld = profile.mode() == RitualProfile.Mode.WORLD_TRANSFORM;
        List<FluidAmount> fluidOutputs = new ArrayList<>();
        List<ItemStack> outputs = getPatternOutputs(patternOutputs, fluidOutputs);
        List<FluidFill> fluids = new ArrayList<>();
        List<ItemStack> remainingInputs = getPatternInputs(profile, patternInputs, fluids);
        if (outputs == null || remainingInputs == null || (!fluidOutputs.isEmpty() && (!transformsWorld || profile.coreInput().fluids().isEmpty()))) {
            return null;
        }

        RitualJob job = new RitualJob(match.id(), corePos, outputs.isEmpty() ? ItemStack.EMPTY : outputs.getFirst().copy());
        job.fluids.addAll(fluids);
        job.fluidOutputs.addAll(fluidOutputs);
        job.outputs.addAll(outputs);
        ItemHelper.addStacks(job.inputs, remainingInputs);
        job.takeActivationItems(profile, remainingInputs);

        boolean started = transformsWorld ? job.startWorldTransform(remainingInputs) : job.startAltar(level, profile, remainingInputs, network);
        if (!started) {
            return null;
        }
        if (!transformsWorld) {
            job.fillCore(level);
        }
        return job;
    }

    private static @Nullable List<ItemStack> getPatternOutputs(List<ResourceAmount> patternOutputs, List<FluidAmount> fluidOutputs) {
        List<ItemStack> outputs = new ArrayList<>();
        for (ResourceAmount output : patternOutputs) {
            if (output.resource() instanceof FluidResource fluid) {
                fluidOutputs.add(new FluidAmount(fluid, output.amount()));
                continue;
            }
            if (!(output.resource() instanceof ItemResource item)) {
                return null;
            }
            ItemHelper.addStack(outputs, item.toItemStack(Math.min(Integer.MAX_VALUE, output.amount())));
        }
        return outputs;
    }

    private static @Nullable List<ItemStack> getPatternInputs(RitualProfile profile, Collection<ResourceAmount> patternInputs, List<FluidFill> fluids) {
        List<ItemStack> inputs = new ArrayList<>();
        for (ResourceAmount input : patternInputs) {
            if (input.resource() instanceof FluidResource fluid && profile.coreInput().acceptsFluid(fluid.fluid())) {
                fluids.add(new FluidFill(fluid, input.amount(), 0));
                continue;
            }
            if (!(input.resource() instanceof ItemResource item)) {
                return null;
            }

            long amount = input.amount();
            int maxStackSize = Math.max(1, item.toItemStack().getMaxStackSize());
            while (amount > 0) {
                int count = (int) Math.min(amount, maxStackSize);
                inputs.add(item.toItemStack(count));
                amount -= count;
            }
        }
        return inputs;
    }

    private void fillCore(ServerLevel level) {
        for (FluidFill fluid : this.fluids) {
            fluid.fill(level, this.corePos);
        }
    }

    private void takeActivationItems(RitualProfile profile, List<ItemStack> remainingInputs) {
        for (RitualProfile.Activation activation : profile.activations()) {
            if (activation.source() == RitualProfile.Source.VIRTUAL || activation.item().isEmpty()) continue;

            Iterator<ItemStack> iterator = remainingInputs.iterator();
            while (iterator.hasNext()) {
                ItemStack stack = iterator.next();
                if (activation.item().get().matches(stack)) {
                    ItemHelper.addStack(this.activationItems, stack);
                    iterator.remove();
                }
            }
        }
    }

    private boolean startWorldTransform(List<ItemStack> remainingInputs) {
        for (ItemStack stack : remainingInputs) {
            if (stack.getItem() instanceof BlockItem) {
                ItemHelper.addStack(this.blocksToPlace, stack);
            } else {
                ItemHelper.addStack(this.activationItems, stack);
            }
        }

        for (FluidFill fluid : this.fluids) {
            if (!fluid.canPlaceBlock() || fluid.getHeldAmount() % FluidType.BUCKET_VOLUME != 0) {
                return false;
            }
        }
        return hasBlocksToPlace();
    }

    private boolean hasBlocksToPlace() {
        return !this.blocksToPlace.isEmpty() || this.fluids.stream().anyMatch(FluidFill::canPlaceBlock);
    }

    private boolean startAltar(ServerLevel level, RitualProfile profile, List<ItemStack> remainingInputs, NetworkAccess network) {
        RitualProfile.CoreInput coreInput = profile.coreInput();
        if (profile.usesFakePlayer()) {
            return startByHand(level, profile, remainingInputs);
        }
        if (coreInput.select() == RitualProfile.Select.ALL) {
            return insertAllIntoCore(level, coreInput, remainingInputs);
        }

        int coreInputIndex = ARS_NOUVEAU_LOADED ? ArsNouveauCompat.findApparatusInput(level, this.corePos, remainingInputs) : NO_CORE_INPUT;
        if (coreInputIndex == NO_CORE_INPUT) {
            coreInputIndex = findCoreInput(level, coreInput, coreInput.select(), remainingInputs);
        }
        if (coreInputIndex == INVALID_CORE_INPUT) {
            return false;
        }
        if (coreInputIndex == NO_CORE_INPUT && coreInput.select() == RitualProfile.Select.RECIPE) {
            coreInputIndex = findCoreInput(level, coreInput, coreInput.fallback(), remainingInputs);
        }

        ItemStack coreStack = ItemStack.EMPTY;
        if (coreInputIndex >= 0) {
            ItemStack stack = remainingInputs.get(coreInputIndex);
            coreStack = stack.split(coreInput.wholeStack() ? stack.getCount() : 1);
            if (stack.isEmpty()) {
                remainingInputs.remove(coreInputIndex);
            }
        }
        if (ARS_NOUVEAU_LOADED && !ArsNouveauCompat.canImbue(level, this.corePos, coreStack, this.mainOutput)) {
            return false;
        }
        List<ItemStack> extraStacks = takeExtraStacks(coreInput, remainingInputs);

        IItemHandler coreHandler = coreStack.isEmpty() ? null : ItemHelper.getHandler(level, this.corePos);
        if (!coreStack.isEmpty() && coreHandler == null) {
            return false;
        }

        Map<Integer, ItemStack> plannedSlots = new LinkedHashMap<>();
        if (coreHandler != null && coreInput.simulate() && !(planCoreSlots(plannedSlots, coreHandler, coreInput.slot(), List.of(coreStack)) && planCoreSlots(plannedSlots, coreHandler, -1, extraStacks))) {
            return false;
        }

        List<PlacedStack> placedStacks = insertIntoContainers(level, profile, remainingInputs);
        if (placedStacks == null) {
            return false;
        }
        if (coreHandler == null) {
            return true;
        }

        if (coreInput.simulate()) {
            this.coreFilled = insertIntoSlots(coreHandler, plannedSlots);
        } else {
            ItemStack insertedStack = coreStack;
            Supplier<Boolean> insertion = () -> ItemHelper.insert(coreHandler, coreInput.slot(), insertedStack, false) == insertedStack.getCount();
            this.coreFilled = ARS_NOUVEAU_LOADED ? ArsNouveauCompat.withNetworkSource(level, this.corePos, network, insertion) : insertion.get();
        }
        if (!this.coreFilled) {
            takeBackPlacedStacks(level, placedStacks);
            RefinedRituals.LOGGER.debug("Core at {} refused {}", this.corePos, coreStack);
        }
        return this.coreFilled;
    }

    private static List<ItemStack> takeExtraStacks(RitualProfile.CoreInput coreInput, List<ItemStack> remainingInputs) {
        if (coreInput.extraItems().isEmpty()) {
            return List.of();
        }

        List<ItemStack> extraStacks = remainingInputs.stream().filter(coreInput.extraItems().get()::matches).toList();
        remainingInputs.removeAll(extraStacks);
        return extraStacks;
    }

    private boolean startByHand(ServerLevel level, RitualProfile profile, List<ItemStack> remainingInputs) {
        List<ItemStack> coreStacks = takeCoreStacks(level, profile.coreInput(), remainingInputs);
        if (coreStacks == null) {
            return false;
        }

        List<ItemStack> placedStacks = new ArrayList<>();
        if (placeInCore(level, profile.coreInput(), coreStacks, placedStacks) && placeInContainers(level, profile, remainingInputs, placedStacks)) {
            return true;
        }

        List<ItemStack> takenStacks = new ArrayList<>();
        emptyContainers(level, profile, takenStacks);
        for (ItemStack placedStack : placedStacks) {
            ItemHelper.takeOne(takenStacks, stack -> ItemStack.isSameItemSameComponents(stack, placedStack));
        }
        for (ItemStack stack : takenStacks) {
            Block.popResource(level, this.corePos.above(), stack);
        }
        return false;
    }

    private @Nullable List<ItemStack> takeCoreStacks(ServerLevel level, RitualProfile.CoreInput coreInput, List<ItemStack> remainingInputs) {
        boolean usesRecipe = coreInput.select() == RitualProfile.Select.RECIPE;
        List<Integer> indexes = usesRecipe && coreInput.recipe().isPresent() ? RitualRecipeHelper.findCoreInputs(level, coreInput.recipe().get(), remainingInputs, this.mainOutput) : List.of();
        if (indexes.isEmpty()) {
            int index = findCoreInput(level, coreInput, usesRecipe ? coreInput.fallback() : coreInput.select(), remainingInputs);
            if (index == INVALID_CORE_INPUT) {
                return null;
            }
            if (index != NO_CORE_INPUT) {
                indexes = List.of(index);
            }
        }

        List<ItemStack> coreStacks = new ArrayList<>();
        for (int index : indexes) {
            coreStacks.add(remainingInputs.get(index).split(1));
        }
        remainingInputs.removeIf(ItemStack::isEmpty);
        return coreStacks;
    }

    private boolean placeInCore(ServerLevel level, RitualProfile.CoreInput coreInput, List<ItemStack> coreStacks, List<ItemStack> placedStacks) {
        for (ItemStack stack : coreStacks) {
            if (!placeOne(level, this.corePos, coreInput.access(), coreInput.slot(), stack)) {
                return false;
            }
            this.coreFilled = true;
            placedStacks.add(stack);
        }
        return true;
    }

    private boolean placeInContainers(ServerLevel level, RitualProfile profile, List<ItemStack> remainingInputs, List<ItemStack> placedStacks) {
        for (RitualProfile.ContainerGroup group : profile.groups()) {
            for (BlockPos pos : getContainerPositions(level, this.corePos, group)) {
                if (remainingInputs.isEmpty()) break;

                ItemStack stack = remainingInputs.getFirst();
                if (placeOne(level, pos, group.access(), group.slot(), stack)) {
                    this.filledPositions.add(pos);
                    placedStacks.add(stack.split(1));
                    remainingInputs.removeIf(ItemStack::isEmpty);
                }
            }
        }
        return remainingInputs.isEmpty();
    }

    private static boolean placeOne(ServerLevel level, BlockPos pos, RitualProfile.Access access, int slot, ItemStack stack) {
        return switch (access) {
            case CLICK -> FakePlayerHelper.placeItem(level, pos, stack);
            case MENU -> FakePlayerHelper.insertIntoMenu(level, pos, slot, stack);
            case HANDLER -> {
                IItemHandler handler = ItemHelper.getHandler(level, pos);
                yield handler != null && ItemHelper.isEmpty(handler) && ItemHelper.insert(handler, slot, stack.copyWithCount(1), false) == 1;
            }
        };
    }

    private boolean insertAllIntoCore(ServerLevel level, RitualProfile.CoreInput coreInput, List<ItemStack> remainingInputs) {
        IItemHandler coreHandler = ItemHelper.getHandler(level, this.corePos);
        if (coreHandler == null || !ItemHelper.isEmpty(coreHandler)) {
            return false;
        }

        Map<Integer, ItemStack> plannedSlots = new LinkedHashMap<>();
        this.coreFilled = planCoreSlots(plannedSlots, coreHandler, coreInput.slot(), remainingInputs) && insertIntoSlots(coreHandler, plannedSlots);
        return this.coreFilled;
    }

    private static boolean insertIntoSlots(IItemHandler handler, Map<Integer, ItemStack> plannedSlots) {
        List<ItemStack> insertedStacks = new ArrayList<>();
        for (Map.Entry<Integer, ItemStack> entry : plannedSlots.entrySet()) {
            int inserted = ItemHelper.insert(handler, entry.getKey(), entry.getValue(), false);
            insertedStacks.add(entry.getValue().copyWithCount(inserted));
            if (inserted != entry.getValue().getCount()) {
                for (ItemStack insertedStack : insertedStacks) {
                    ItemHelper.extract(handler, stack -> ItemStack.isSameItemSameComponents(stack, insertedStack), insertedStack.getCount());
                }
                return false;
            }
        }
        return true;
    }

    private static boolean planCoreSlots(Map<Integer, ItemStack> plannedSlots, IItemHandler coreHandler, int coreSlot, List<ItemStack> stacks) {
        for (ItemStack plannedStack : stacks) {
            ItemStack stack = plannedStack.copy();
            for (int slot = 0; slot < coreHandler.getSlots() && !stack.isEmpty(); slot++) {
                if (plannedSlots.containsKey(slot) || (coreSlot >= 0 && slot != coreSlot)) continue;

                int inserted = ItemHelper.insert(coreHandler, slot, stack, true);
                if (inserted > 0) {
                    plannedSlots.put(slot, stack.split(inserted));
                }
            }
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private int findCoreInput(ServerLevel level, RitualProfile.CoreInput coreInput, RitualProfile.Select select, List<ItemStack> remainingInputs) {
        return switch (select) {
            case NONE -> NO_CORE_INPUT;
            case FIRST -> remainingInputs.isEmpty() ? INVALID_CORE_INPUT : 0;
            case LAST -> remainingInputs.isEmpty() ? INVALID_CORE_INPUT : remainingInputs.size() - 1;
            case MATCH -> {
                if (coreInput.match().isPresent()) {
                    for (int i = 0; i < remainingInputs.size(); i++) {
                        if (coreInput.match().get().matches(remainingInputs.get(i))) {
                            yield i;
                        }
                    }
                }
                yield INVALID_CORE_INPUT;
            }
            case ALL, REFUSE -> INVALID_CORE_INPUT;
            case RECIPE -> coreInput.recipe().map(recipeLink -> RitualRecipeHelper.findCoreInput(level, recipeLink, remainingInputs, this.mainOutput)).orElse(NO_CORE_INPUT);
        };
    }

    private @Nullable List<PlacedStack> insertIntoContainers(ServerLevel level, RitualProfile profile, List<ItemStack> remainingInputs) {
        Map<BlockPos, PlannedStack> plannedStacks = new LinkedHashMap<>();
        for (RitualProfile.ContainerGroup group : profile.groups()) {
            for (BlockPos pos : getContainerPositions(level, this.corePos, group)) {
                if (remainingInputs.isEmpty()) break;

                IItemHandler handler = plannedStacks.containsKey(pos) ? null : ItemHelper.getHandler(level, pos);
                if (handler == null) continue;

                ItemStack stack = group.fill() == RitualProfile.Fill.ONE_EACH ? planOne(handler, group.slot(), remainingInputs) : planStack(handler, group.slot(), remainingInputs);
                if (!stack.isEmpty()) {
                    plannedStacks.put(pos, new PlannedStack(handler, group.slot(), stack));
                }
            }
        }
        if (!remainingInputs.isEmpty()) {
            return null;
        }

        List<PlacedStack> placedStacks = new ArrayList<>();
        for (Map.Entry<BlockPos, PlannedStack> entry : plannedStacks.entrySet()) {
            PlannedStack plannedStack = entry.getValue();
            int inserted = ItemHelper.insert(plannedStack.handler(), plannedStack.slot(), plannedStack.stack(), false);
            if (inserted > 0) {
                placedStacks.add(new PlacedStack(entry.getKey(), plannedStack.stack().copyWithCount(inserted)));
            }
            if (inserted != plannedStack.stack().getCount()) {
                takeBackPlacedStacks(level, placedStacks);
                return null;
            }
        }
        this.filledPositions.addAll(plannedStacks.keySet());
        return placedStacks;
    }

    private static ItemStack planOne(IItemHandler handler, int slot, List<ItemStack> remainingInputs) {
        ItemStack stack = remainingInputs.getFirst();
        if (!ItemHelper.isEmpty(handler) || ItemHelper.insert(handler, slot, stack.copyWithCount(1), true) != 1) {
            return ItemStack.EMPTY;
        }

        ItemStack plannedStack = stack.split(1);
        if (stack.isEmpty()) {
            remainingInputs.removeFirst();
        }
        return plannedStack;
    }

    private static ItemStack planStack(IItemHandler handler, int slot, List<ItemStack> remainingInputs) {
        Iterator<ItemStack> iterator = remainingInputs.iterator();
        while (iterator.hasNext()) {
            ItemStack stack = iterator.next();
            int inserted = ItemHelper.insert(handler, slot, stack, true);
            if (inserted > 0) {
                ItemStack plannedStack = stack.split(inserted);
                if (stack.isEmpty()) {
                    iterator.remove();
                }
                return plannedStack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static void takeBackPlacedStacks(ServerLevel level, List<PlacedStack> placedStacks) {
        for (PlacedStack placedStack : placedStacks) {
            IItemHandler handler = ItemHelper.getHandler(level, placedStack.pos());
            if (handler != null) {
                ItemHelper.extract(handler, stack -> ItemStack.isSameItemSameComponents(stack, placedStack.stack()), placedStack.stack().getCount());
            }
        }
    }

    private static List<BlockPos> getContainerPositions(ServerLevel level, BlockPos corePos, RitualProfile.ContainerGroup group) {
        List<BlockPos> injectorPositions = DRACONIC_EVOLUTION_LOADED ? FusionCraftingCompat.getInjectorPositions(level, corePos) : null;
        if (injectorPositions != null) {
            return injectorPositions.stream().filter(pos -> group.blocks().matches(level.getBlockState(pos))).toList();
        }

        List<BlockPos> positions = new ArrayList<>();
        if (!group.offsets().isEmpty()) {
            for (BlockPos offset : group.offsets()) {
                BlockPos pos = corePos.offset(offset);
                if (level.isLoaded(pos) && group.blocks().matches(level.getBlockState(pos))) {
                    positions.add(pos);
                }
            }
            return positions;
        }

        BlockPos radius = group.radius().orElse(DEFAULT_RADIUS);
        for (BlockPos pos : BlockPos.betweenClosed(corePos.subtract(radius), corePos.offset(radius))) {
            if (!pos.equals(corePos) && level.isLoaded(pos) && group.blocks().matches(level.getBlockState(pos))) {
                positions.add(pos.immutable());
            }
        }
        positions.sort(Comparator.comparingDouble((BlockPos pos) -> pos.distSqr(corePos)).thenComparingLong(BlockPos::asLong));
        return positions;
    }

    public void tick(ServerLevel level, int elapsedTicks, NetworkAccess network, List<ItemStack> outputBuffer) {
        if (this.finished || !level.isLoaded(this.corePos)) return;

        this.previousTicks = this.ticks;
        this.ticks += elapsedTicks;
        RitualProfile profile = RitualProfiles.get(level, this.profileId).orElse(null);
        if (isRecovering()) {
            recoverMissingItems(level, profile, outputBuffer);
            return;
        }

        if (profile == null || !profile.core().matchesBlock(level.getBlockState(this.corePos))) {
            abort(level, profile, outputBuffer);
            return;
        }

        if (profile.mode() == RitualProfile.Mode.WORLD_TRANSFORM) {
            tickWorldTransform(level, profile, network, outputBuffer);
        } else {
            tickAltar(level, profile, network, outputBuffer);
        }

        if (!this.finished && this.ticks > getTimeout(profile)) {
            RefinedRituals.LOGGER.debug("Ritual at {} timed out", this.corePos);
            abort(level, profile, outputBuffer);
        }
    }

    public void supplyPower(ServerLevel level, NetworkAccess network) {
        if (this.finished || isRecovering() || !level.isLoaded(this.corePos)) return;

        if (this.orbPowerSupply != null) {
            this.orbPowerSupply.tick(level, this.corePos, network);
        }
        tickPowerSupply(level, network);
    }

    private void tickAltar(ServerLevel level, RitualProfile profile, NetworkAccess network, List<ItemStack> outputBuffer) {
        if (ROOTS_CLASSIC_LOADED) {
            RootsClassicCompat.resumeRitual(level, this.corePos);
            RootsClassicCompat.lightBraziers(level, this.filledPositions);
        }
        if (DRACONIC_EVOLUTION_LOADED) {
            FusionCraftingCompat.startCraft(level, this.corePos);
        }
        if (ARS_NOUVEAU_LOADED) {
            ArsNouveauCompat.fillImbuementChamber(level, this.corePos, network);
        }
        if (this.essenceSupply != null) {
            this.essenceSupply.tick(level, this.corePos, this.filledPositions, network, outputBuffer);
        }

        runActivations(level, profile, network, true);
        if (ROOTS_CLASSIC_LOADED && !this.braziersSynced) {
            this.braziersSynced = RootsClassicCompat.syncBraziers(level, this.corePos);
        }
        collectOutputs(level, profile, outputBuffer);
        if (getRemainingAmount(this.mainOutput) <= 0) {
            finish(level, profile, outputBuffer);
        } else {
            fillCore(level);
        }
    }

    private void tickPowerSupply(ServerLevel level, NetworkAccess network) {
        List<NetworkPowerSupply.Target> targets = DRACONIC_EVOLUTION_LOADED ? FusionCraftingCompat.getPowerTargets(level, this.corePos) : List.of();
        int rate = ServerConfig.CONFIG.injectorPowerRate.get();
        if (targets.isEmpty() && ACTUALLY_ADDITIONS_LOADED) {
            targets = EmpowererCompat.getPowerTargets(level, this.corePos);
            rate = ServerConfig.CONFIG.standPowerRate.get();
        }
        this.powerSupply.tick(targets, rate, network);
    }

    private void tickWorldTransform(ServerLevel level, RitualProfile profile, NetworkAccess network, List<ItemStack> outputBuffer) {
        if (profile.transform().isEmpty()) {
            abort(level, profile, outputBuffer);
            return;
        }

        RitualProfile.WorldTransform transform = profile.transform().get();
        this.neededTools = List.of();
        for (int i = this.placedPositions.size() - 1; i >= 0; i--) {
            BlockPos pos = this.placedPositions.get(i);
            if (level.getBlockState(pos) != this.placedStates.get(i) && harvestBlock(level, transform, pos, network, outputBuffer)) {
                HeldFluidHelper.release(level, pos);
                this.placedPositions.remove(i);
                this.placedStates.remove(i);
            } else {
                HeldFluidHelper.hold(level, pos, HOLD_FLUID_TICKS);
            }
        }

        if (this.neededTools.isEmpty() && isToolMissing(level, transform, network)) {
            this.neededTools = getUsableTools(level, transform.tool().get(), Blocks.STONE.defaultBlockState());
        }

        this.stalled = !isCoreReady(level, transform) && !this.placedPositions.isEmpty() && (this.stalled || this.justPlaced);
        this.justPlaced = false;
        boolean needsCore = transform.requiredCoreState().isEmpty() || this.stalled || (hasBlocksToPlace() && hasFreeFace(level, transform));
        runActivations(level, profile, network, needsCore);

        if (isCoreReady(level, transform)) {
            placeBlocks(level, transform);
        }

        if (!hasBlocksToPlace() && this.placedPositions.isEmpty()) {
            finish(level, profile, outputBuffer);
        }
    }

    private void placeBlocks(ServerLevel level, RitualProfile.WorldTransform transform) {
        for (Direction face : transform.faces()) {
            if (!hasBlocksToPlace()) return;

            BlockPos pos = this.corePos.relative(face);
            if (!isFaceFree(level, pos)) continue;

            HeldFluidHelper.hold(level, pos, HOLD_FLUID_TICKS);
            if (placeNextBlock(level, pos)) {
                this.placedPositions.add(pos);
                this.placedStates.add(level.getBlockState(pos));
                this.justPlaced = true;
            } else {
                HeldFluidHelper.release(level, pos);
            }
        }
    }

    private boolean placeNextBlock(ServerLevel level, BlockPos pos) {
        if (!this.blocksToPlace.isEmpty()) {
            ItemStack stack = this.blocksToPlace.getFirst();
            if (!(stack.getItem() instanceof BlockItem blockItem) || !level.setBlock(pos, blockItem.getBlock().defaultBlockState(), Block.UPDATE_ALL)) {
                return false;
            }
            stack.shrink(1);
            if (stack.isEmpty()) {
                this.blocksToPlace.removeFirst();
            }
            return true;
        }

        for (FluidFill fluid : this.fluids) {
            if (fluid.canPlaceBlock() && level.setBlock(pos, fluid.getBlock(), Block.UPDATE_ALL)) {
                fluid.placeBlock();
                return true;
            }
        }
        return false;
    }

    private boolean isCoreReady(ServerLevel level, RitualProfile.WorldTransform transform) {
        return BlockFilter.matchesProperties(level.getBlockState(this.corePos), transform.requiredCoreState());
    }

    private boolean hasFreeFace(ServerLevel level, RitualProfile.WorldTransform transform) {
        for (Direction face : transform.faces()) {
            if (isFaceFree(level, this.corePos.relative(face))) {
                return true;
            }
        }
        return false;
    }

    private boolean isFaceFree(ServerLevel level, BlockPos pos) {
        return !this.placedPositions.contains(pos) && level.isLoaded(pos) && level.getBlockState(pos).canBeReplaced() && !level.getFluidState(pos).isSource();
    }

    private boolean harvestBlock(ServerLevel level, RitualProfile.WorldTransform transform, BlockPos pos, NetworkAccess network, List<ItemStack> outputBuffer) {
        if (!level.isLoaded(pos)) {
            return false;
        }

        BlockState state = level.getBlockState(pos);
        if (state.isAir() || collectFluid(level, pos, state)) {
            return true;
        }

        ItemStack blockStack = new ItemStack(state.getBlock());
        boolean takesBlock = transform.harvest() == RitualProfile.Harvest.BLOCK_ITEM || (transform.harvest() == RitualProfile.Harvest.AUTO && getRemainingAmount(blockStack) > 0);
        if (!blockStack.isEmpty() && takesBlock) {
            removeBlock(level, pos, List.of(blockStack), outputBuffer);
            return true;
        }

        ItemStack tool = transform.tool().isEmpty() ? new ItemStack(Items.NETHERITE_PICKAXE) : takeTool(level, transform.tool().get(), state, network);
        if (tool.isEmpty()) {
            return false;
        }

        removeBlock(level, pos, getBlockDrops(level, pos, state, tool), outputBuffer);
        if (transform.tool().isPresent()) {
            wearDown(level, tool);
            ItemHelper.addStack(this.activationItems, tool);
        }
        return true;
    }

    private void returnPlacedBlock(ServerLevel level, BlockPos pos, List<ItemStack> returnedItems) {
        HeldFluidHelper.release(level, pos);
        if (!level.isLoaded(pos)) return;

        BlockState state = level.getBlockState(pos);
        if (state.isAir() || collectFluid(level, pos, state)) return;

        ItemStack blockStack = new ItemStack(state.getBlock());
        removeBlock(level, pos, blockStack.isEmpty() ? getBlockDrops(level, pos, state, new ItemStack(Items.NETHERITE_PICKAXE)) : List.of(blockStack), returnedItems);
    }

    private boolean collectFluid(ServerLevel level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof LiquidBlock)) {
            return false;
        }
        if (state.getFluidState().isSource()) {
            this.returnedFluids.add(new FluidAmount(new FluidResource(state.getFluidState().getType()), FluidType.BUCKET_VOLUME));
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
        return true;
    }

    private void removeBlock(ServerLevel level, BlockPos pos, List<ItemStack> drops, List<ItemStack> outputBuffer) {
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        for (ItemStack drop : drops) {
            addOutput(drop, outputBuffer);
        }
    }

    private static List<ItemStack> getBlockDrops(ServerLevel level, BlockPos pos, BlockState state, ItemStack tool) {
        return Block.getDrops(state, level, pos, level.getBlockEntity(pos), FakePlayerHelper.getFakePlayer(level), tool);
    }

    private ItemStack takeTool(ServerLevel level, ItemFilter toolFilter, BlockState state, NetworkAccess network) {
        Predicate<ItemStack> filter = stack -> toolFilter.matches(stack) && canMine(stack, state) && canUseUp(level, stack);
        ItemStack tool = ItemHelper.takeOne(this.activationItems, filter);
        if (tool.isEmpty() && this.ticks >= this.nextToolTicks) {
            tool = network.extract(filter);
            if (tool.isEmpty()) {
                this.nextToolTicks = this.ticks + NETWORK_RETRY_TICKS;
            }
        }
        if (tool.isEmpty()) {
            this.neededTools = getUsableTools(level, toolFilter, state);
        }
        return tool;
    }

    private static List<ItemStack> getUsableTools(ServerLevel level, ItemFilter toolFilter, BlockState state) {
        return toolFilter.getDisplayStacks(Integer.MAX_VALUE).stream().filter(stack -> canMine(stack, state) && canUseUp(level, stack))
                .sorted(Comparator.comparingDouble(stack -> stack.getDestroySpeed(state))).limit(MAX_DISPLAY_ITEMS).toList();
    }

    private boolean isToolMissing(ServerLevel level, RitualProfile.WorldTransform transform, NetworkAccess network) {
        boolean needsTool = transform.harvest() == RitualProfile.Harvest.DROPS
                || (transform.harvest() == RitualProfile.Harvest.AUTO && this.outputs.stream().anyMatch(output -> !output.isEmpty() && !(output.getItem() instanceof BlockItem)));
        if (transform.tool().isEmpty() || !needsTool) {
            return false;
        }

        if (this.ticks >= this.nextToolCheckTicks) {
            this.nextToolCheckTicks = this.ticks + NETWORK_RETRY_TICKS;
            ItemFilter toolFilter = transform.tool().get();
            Predicate<ItemStack> filter = stack -> toolFilter.matches(stack) && canUseUp(level, stack);
            this.toolMissing = this.activationItems.stream().noneMatch(filter) && !network.contains(filter);
        }
        return this.toolMissing;
    }

    private static boolean canUseUp(ServerLevel level, ItemStack stack) {
        if (stack.isEnchanted() || stack.has(DataComponents.CUSTOM_NAME)) {
            return false;
        }

        ItemStack usedStack = stack.copyWithCount(1);
        wearDown(level, usedStack);
        return usedStack.isEmpty() || usedStack.getDamageValue() > stack.getDamageValue();
    }

    private static void wearDown(ServerLevel level, ItemStack tool) {
        tool.hurtAndBreak(1, level, (LivingEntity) null, item -> {
        });
    }

    private static boolean canMine(ItemStack stack, BlockState state) {
        return !state.requiresCorrectToolForDrops() || stack.isCorrectToolForDrops(state);
    }

    private void runActivations(ServerLevel level, RitualProfile profile, NetworkAccess network, boolean canUseItems) {
        this.neededItem = null;
        List<RitualProfile.Activation> activations = profile.activations();
        for (int i = 0; i < Math.min(activations.size(), MAX_ACTIVATIONS); i++) {
            RitualProfile.Activation activation = activations.get(i);
            boolean isVirtual = activation.source() == RitualProfile.Source.VIRTUAL;
            boolean isFinished = (this.finishedActivations & (1 << i)) != 0;
            if (activation.type() == RitualProfile.ActivationType.REDSTONE || (!canUseItems && !isVirtual)) continue;
            if ((isFinished && (!activation.repeat() || !isIntervalOver(activation))) || !canActivate(level, activation)) continue;

            ItemStack stack = isVirtual ? activation.item().map(ItemFilter::getFirstStack).orElse(ItemStack.EMPTY) : getActivationItem(activation, network);
            if (stack.isEmpty() && !isVirtual) {
                this.neededItem = activation.item().orElse(null);
                continue;
            }

            if (activation.type() == RitualProfile.ActivationType.DROP_ITEM) {
                Vec3 dropPos = Vec3.upFromBottomCenterOf(this.corePos, 1);
                level.addFreshEntity(new ItemEntity(level, dropPos.x, dropPos.y, dropPos.z, stack, 0, 0, 0));
                this.finishedActivations |= 1 << i;
                continue;
            }

            ItemStack remainder = FakePlayerHelper.useItemOn(level, this.corePos, stack, activation.click(), activation.sneak());
            if (!isVirtual) {
                ItemHelper.addStack(this.activationItems, remainder);
            }
            this.finishedActivations |= 1 << i;
        }
    }

    private boolean canActivate(ServerLevel level, RitualProfile.Activation activation) {
        return this.ticks >= activation.delay() && BlockFilter.matchesProperties(level.getBlockState(this.corePos), activation.whenState()) && hasData(level, activation.whenData());
    }

    private boolean isIntervalOver(RitualProfile.Activation activation) {
        return activation.interval() <= 0 || this.ticks / activation.interval() != this.previousTicks / activation.interval();
    }

    private boolean hasData(ServerLevel level, List<String> keys) {
        if (keys.isEmpty()) {
            return true;
        }

        BlockEntity blockEntity = level.getBlockEntity(this.corePos);
        if (blockEntity == null) {
            return false;
        }
        CompoundTag data = blockEntity.saveWithoutMetadata(level.registryAccess());
        if (FORBIDDEN_ARCANUS_LOADED) {
            HephaestusForgeCompat.addRitualData(blockEntity, data);
        }
        return keys.stream().allMatch(data::contains);
    }

    private ItemStack getActivationItem(RitualProfile.Activation activation, NetworkAccess network) {
        Predicate<ItemStack> filter = stack -> activation.item().isEmpty() || activation.item().get().matches(stack);
        return takeItem(filter, activation.source() == RitualProfile.Source.NETWORK, network);
    }

    private ItemStack takeItem(Predicate<ItemStack> filter, boolean useNetwork, NetworkAccess network) {
        ItemStack stack = ItemHelper.takeOne(this.activationItems, filter);
        if (stack.isEmpty() && useNetwork && this.ticks >= this.nextNetworkTicks) {
            stack = network.extract(filter);
            if (stack.isEmpty()) {
                this.nextNetworkTicks = this.ticks + NETWORK_RETRY_TICKS;
            }
        }
        return stack;
    }

    private void collectOutputs(ServerLevel level, RitualProfile profile, List<ItemStack> outputBuffer) {
        RitualProfile.Collect collect = profile.collect();
        if (collect.core() && profile.coreInput().access() == RitualProfile.Access.MENU) {
            ItemStack stack = FakePlayerHelper.takeFromMenu(level, this.corePos, profile.coreInput().slot(), menuStack -> getRemainingAmount(menuStack) > 0);
            if (!stack.isEmpty()) {
                addOutput(stack, outputBuffer);
            }
        } else if (collect.core()) {
            collectFromContainer(level, this.corePos, outputBuffer);
        }

        if (collect.containers().isPresent()) {
            for (BlockPos pos : getContainerPositions(level, this.corePos, collect.containers().get())) {
                collectFromContainer(level, pos, outputBuffer);
            }
        }

        collectItemEntities(level, profile, outputBuffer);
    }

    private boolean collectItemEntities(ServerLevel level, RitualProfile profile, List<ItemStack> outputBuffer) {
        if (profile.collect().itemEntityRadius() <= 0) {
            return false;
        }

        boolean collected = false;
        for (ItemEntity itemEntity : getItemEntities(level, profile.collect().itemEntityRadius())) {
            ItemStack stack = itemEntity.getItem().copy();
            int amount = Math.min(stack.getCount(), getRemainingAmount(stack));
            if (amount > 0) {
                addOutput(stack.split(amount), outputBuffer);
                updateItemEntity(itemEntity, stack);
                collected = true;
            }
        }
        return collected;
    }

    private void collectFromContainer(ServerLevel level, BlockPos pos, List<ItemStack> outputBuffer) {
        IItemHandler handler = ItemHelper.getHandler(level, pos);
        if (handler == null) return;

        for (ItemStack output : this.outputs) {
            if (output.getCount() <= 0) continue;

            for (ItemStack stack : ItemHelper.extract(handler, extractedStack -> ItemStack.isSameItem(extractedStack, output), output.getCount())) {
                addOutput(stack, outputBuffer);
            }
        }
    }

    private int getRemainingAmount(ItemStack stack) {
        for (ItemStack output : this.outputs) {
            if (ItemStack.isSameItem(output, stack)) {
                return output.getCount();
            }
        }
        return 0;
    }

    private void addOutput(ItemStack stack, List<ItemStack> outputBuffer) {
        for (ItemStack output : this.outputs) {
            if (ItemStack.isSameItem(output, stack)) {
                if (PatternComponentHelper.matches(stack, output)) {
                    PatternComponentHelper.copyIgnoredComponents(output, stack);
                }
                output.shrink(Math.min(output.getCount(), stack.getCount()));
                break;
            }
        }
        ItemHelper.addStack(outputBuffer, stack);
    }

    private void finish(ServerLevel level, RitualProfile profile, List<ItemStack> outputBuffer) {
        if (profile.collect().leftovers()) {
            emptyContainers(level, profile, outputBuffer);
        }
        ItemHelper.addStacks(outputBuffer, this.activationItems);
        this.activationItems.clear();
        returnEssenceItems(level, outputBuffer);
        returnHeldFluids();
        this.finished = true;
    }

    public void cancel(ServerLevel level, List<ItemStack> outputBuffer) {
        stop(level, outputBuffer);
        this.missingItems.clear();
        this.finished = true;
    }

    public void stop(ServerLevel level, List<ItemStack> outputBuffer) {
        if (!this.finished && !isRecovering()) {
            abort(level, RitualProfiles.get(level, this.profileId).orElse(null), outputBuffer);
        }
    }

    private void abort(ServerLevel level, @Nullable RitualProfile profile, List<ItemStack> outputBuffer) {
        List<ItemStack> returnedItems = new ArrayList<>();
        returnEssenceItems(level, returnedItems);
        for (FluidFill fluid : this.fluids) {
            fluid.takeBack(level, this.corePos);
        }
        returnHeldFluids();
        boolean ritualCancelled = ROOTS_CLASSIC_LOADED && RootsClassicCompat.cancelRitual(level, this.corePos);
        returnInputs(level, profile, returnedItems);

        if (profile != null && profile.collect().itemEntityRadius() > 0) {
            for (ItemStack input : this.inputs) {
                int missingAmount = input.getCount();
                for (ItemStack returnedItem : returnedItems) {
                    if (PatternComponentHelper.matches(returnedItem, input)) {
                        missingAmount -= returnedItem.getCount();
                    }
                }
                if (missingAmount > 0) {
                    (ritualCancelled ? returnedItems : this.missingItems).add(input.copyWithCount(missingAmount));
                }
            }
        }

        ItemHelper.addStacks(outputBuffer, returnedItems);
        this.recoverUntil = this.ticks + (profile == null ? 0 : profile.collect().recoveryTime());
        this.finished = this.missingItems.isEmpty();
        this.aborted = true;
    }

    private void returnEssenceItems(ServerLevel level, List<ItemStack> stacks) {
        if (this.essenceSupply != null) {
            this.essenceSupply.takeBack(level, this.corePos, stacks);
        }
    }

    private void returnHeldFluids() {
        for (FluidFill fluid : this.fluids) {
            if (fluid.getHeldAmount() > 0) {
                this.returnedFluids.add(new FluidAmount(fluid.getFluid(), fluid.getHeldAmount()));
            }
        }
        this.fluids.clear();
    }

    public List<FluidAmount> takeReturnedFluids() {
        List<FluidAmount> takenFluids = List.copyOf(this.returnedFluids);
        this.returnedFluids.clear();
        return takenFluids;
    }

    private void returnInputs(ServerLevel level, @Nullable RitualProfile profile, List<ItemStack> returnedItems) {
        emptyContainers(level, profile, returnedItems);
        if (this.coreFilled) {
            takeCoreItemsByHand(level, returnedItems);
        }
        this.filledPositions.clear();
        this.coreFilled = false;

        for (BlockPos pos : this.placedPositions) {
            returnPlacedBlock(level, pos, returnedItems);
        }
        this.placedPositions.clear();
        this.placedStates.clear();

        ItemHelper.addStacks(returnedItems, this.blocksToPlace);
        this.blocksToPlace.clear();
        ItemHelper.addStacks(returnedItems, this.activationItems);
        this.activationItems.clear();
    }

    private void emptyContainers(ServerLevel level, @Nullable RitualProfile profile, List<ItemStack> stacks) {
        if (ROOTS_CLASSIC_LOADED) {
            RootsClassicCompat.extinguishBraziers(level, this.corePos, this.filledPositions);
        }
        if (FORBIDDEN_ARCANUS_LOADED) {
            HephaestusForgeCompat.stopRitual(level, this.corePos, this.filledPositions, stacks);
        }
        if (this.coreFilled && ARS_NOUVEAU_LOADED) {
            ArsNouveauCompat.cancelCraft(level, this.corePos);
        }
        if (this.coreFilled && DRACONIC_EVOLUTION_LOADED) {
            FusionCraftingCompat.takeCatalyst(level, this.corePos, stacks);
        }
        boolean usesFakePlayer = profile != null && profile.usesFakePlayer();
        List<BlockPos> positions = new ArrayList<>(this.filledPositions);
        if (this.coreFilled && usesFakePlayer && profile.coreInput().access() == RitualProfile.Access.MENU) {
            ItemHelper.addStack(stacks, FakePlayerHelper.takeFromMenu(level, this.corePos, profile.coreInput().slot(), stack -> true));
        } else if (this.coreFilled) {
            positions.add(this.corePos);
        }

        for (BlockPos pos : positions) {
            IItemHandler handler = ItemHelper.getHandler(level, pos);
            if (handler != null) {
                ItemHelper.addStacks(stacks, ItemHelper.extractAll(handler));
            } else if (usesFakePlayer && level.isLoaded(pos) && level.getBlockEntity(pos) != null) {
                ItemHelper.addStacks(stacks, FakePlayerHelper.takeItems(level, pos));
            }
        }
    }

    private void takeCoreItemsByHand(ServerLevel level, List<ItemStack> stacks) {
        IItemHandler coreHandler = ItemHelper.getHandler(level, this.corePos);
        if (coreHandler == null) return;

        if (!ItemHelper.isEmpty(coreHandler)) {
            ItemHelper.addStacks(stacks, FakePlayerHelper.takeItems(level, this.corePos));
        }
    }

    private void recoverMissingItems(ServerLevel level, @Nullable RitualProfile profile, List<ItemStack> outputBuffer) {
        if (profile != null) {
            for (ItemEntity itemEntity : getItemEntities(level, profile.collect().itemEntityRadius())) {
                ItemStack stack = itemEntity.getItem().copy();
                for (ItemStack missingItem : this.missingItems) {
                    if (stack.isEmpty() || !PatternComponentHelper.matches(stack, missingItem)) continue;

                    ItemStack recoveredStack = stack.split(missingItem.getCount());
                    missingItem.shrink(recoveredStack.getCount());
                    ItemHelper.addStack(outputBuffer, recoveredStack);
                    updateItemEntity(itemEntity, stack);
                }
                this.missingItems.removeIf(ItemStack::isEmpty);
            }
            if (!this.missingItems.isEmpty() && collectItemEntities(level, profile, outputBuffer)) {
                this.missingItems.clear();
            }
        }

        if (this.missingItems.isEmpty() || this.ticks >= this.recoverUntil) {
            this.missingItems.clear();
            this.finished = true;
        }
    }

    private List<ItemEntity> getItemEntities(ServerLevel level, int radius) {
        return level.getEntitiesOfClass(ItemEntity.class, new AABB(this.corePos).inflate(radius), ItemEntity::isAlive);
    }

    private static void updateItemEntity(ItemEntity itemEntity, ItemStack stack) {
        if (stack.isEmpty()) {
            itemEntity.discard();
        } else {
            itemEntity.setItem(stack);
        }
    }

    public boolean shouldEmitRedstone(ServerLevel level) {
        Optional<RitualProfile> profile = RitualProfiles.get(level, this.profileId);
        if (this.finished || isRecovering() || profile.isEmpty()) {
            return false;
        }

        for (RitualProfile.Activation activation : profile.get().activations()) {
            if (activation.type() == RitualProfile.ActivationType.REDSTONE && canActivate(level, activation)) {
                return true;
            }
        }
        return false;
    }

    public BlockPos getCorePos() {
        return this.corePos;
    }

    public List<ResourceAmount> getInputs() {
        if (isRecovering()) {
            return ResourceHelper.toResourceAmounts(this.missingItems, List.of());
        }
        return ResourceHelper.toResourceAmounts(this.inputs, this.fluids.stream().map(fluid -> new FluidAmount(fluid.getFluid(), fluid.getTotalAmount())).toList());
    }

    public List<ResourceAmount> getOutputs() {
        return isRecovering() ? List.of() : ResourceHelper.toResourceAmounts(this.outputs, this.fluidOutputs);
    }

    public List<ItemStack> getNeededItems() {
        if (isRecovering()) {
            return List.of();
        }
        if (this.neededItem == null) {
            return this.neededTools;
        }
        return this.neededItem.getDisplayStacks(MAX_DISPLAY_ITEMS);
    }

    public List<ItemStack> getMissingEssences() {
        return this.essenceSupply == null ? List.of() : this.essenceSupply.getMissingEssences();
    }

    public boolean isOutOfPower() {
        return this.powerSupply.isOutOfPower() || (this.orbPowerSupply != null && this.orbPowerSupply.isOutOfPower());
    }

    public boolean needsPickaxe() {
        return this.neededItem == null && !this.neededTools.isEmpty() && this.neededTools.getFirst().is(ItemTags.PICKAXES);
    }

    public int getTicks() {
        return this.ticks;
    }

    public int getTimeout(ServerLevel level) {
        return RitualProfiles.get(level, this.profileId).map(RitualJob::getTimeout).orElse(0);
    }

    private static int getTimeout(RitualProfile profile) {
        return (int) Math.min(Integer.MAX_VALUE, profile.timeout() * ServerConfig.CONFIG.timeoutMultiplier.get());
    }

    public boolean isRecovering() {
        return !this.missingItems.isEmpty();
    }

    public boolean isFinished() {
        return this.finished;
    }

    public boolean isAborted() {
        return this.aborted;
    }

    public void save(CompoundTag tag, HolderLookup.Provider registries) {
        NbtHelper.store(tag, registries, "profile", ResourceLocation.CODEC, this.profileId);
        NbtHelper.store(tag, registries, "core", BlockPos.CODEC, this.corePos);
        NbtHelper.store(tag, registries, "primary", ItemHelper.STACKS_CODEC, List.of(this.mainOutput));
        NbtHelper.store(tag, registries, "expected", ItemHelper.STACKS_CODEC, this.outputs);
        NbtHelper.store(tag, registries, "inputs", ItemHelper.STACKS_CODEC, this.inputs);
        NbtHelper.store(tag, registries, "reserved", ItemHelper.STACKS_CODEC, this.activationItems);
        NbtHelper.store(tag, registries, "missing", ItemHelper.STACKS_CODEC, this.missingItems);
        NbtHelper.store(tag, registries, "fluids", FLUIDS_CODEC, this.fluids);
        NbtHelper.store(tag, registries, "fluid_outputs", FluidAmount.CODEC.listOf(), this.fluidOutputs);
        NbtHelper.store(tag, registries, "filled", POSITIONS_CODEC, this.filledPositions);
        tag.putBoolean("core_filled", this.coreFilled);
        NbtHelper.store(tag, registries, "to_place", ItemHelper.STACKS_CODEC, this.blocksToPlace);
        NbtHelper.store(tag, registries, "placed", POSITIONS_CODEC, this.placedPositions);
        NbtHelper.store(tag, registries, "placed_states", STATES_CODEC, this.placedStates);
        tag.putBoolean("stalled", this.stalled || this.justPlaced);
        if (this.essenceSupply != null) {
            tag.putInt("essence_slots", this.essenceSupply.getSuppliedSlots());
        }
        tag.putInt("ticks", this.ticks);
        tag.putInt("activations", this.finishedActivations);
        tag.putInt("recover_until", this.recoverUntil);
    }

    public static Optional<RitualJob> load(CompoundTag tag, HolderLookup.Provider registries) {
        Optional<ResourceLocation> profileId = NbtHelper.read(tag, registries, "profile", ResourceLocation.CODEC);
        Optional<BlockPos> corePos = NbtHelper.read(tag, registries, "core", BlockPos.CODEC);
        if (profileId.isEmpty() || corePos.isEmpty()) {
            return Optional.empty();
        }

        List<ItemStack> mainOutput = NbtHelper.read(tag, registries, "primary", ItemHelper.STACKS_CODEC).orElse(List.of());
        RitualJob job = new RitualJob(profileId.get(), corePos.get(), mainOutput.isEmpty() ? ItemStack.EMPTY : mainOutput.getFirst());
        NbtHelper.read(tag, registries, "expected", ItemHelper.STACKS_CODEC).ifPresent(job.outputs::addAll);
        NbtHelper.read(tag, registries, "inputs", ItemHelper.STACKS_CODEC).ifPresent(job.inputs::addAll);
        NbtHelper.read(tag, registries, "reserved", ItemHelper.STACKS_CODEC).ifPresent(job.activationItems::addAll);
        NbtHelper.read(tag, registries, "missing", ItemHelper.STACKS_CODEC).ifPresent(job.missingItems::addAll);
        NbtHelper.read(tag, registries, "fluids", FLUIDS_CODEC).ifPresent(job.fluids::addAll);
        NbtHelper.read(tag, registries, "fluid_outputs", FluidAmount.CODEC.listOf()).ifPresent(job.fluidOutputs::addAll);
        NbtHelper.read(tag, registries, "filled", POSITIONS_CODEC).ifPresent(job.filledPositions::addAll);
        NbtHelper.read(tag, registries, "to_place", ItemHelper.STACKS_CODEC).ifPresent(job.blocksToPlace::addAll);

        List<BlockPos> placedPositions = NbtHelper.read(tag, registries, "placed", POSITIONS_CODEC).orElse(List.of());
        List<BlockState> placedStates = NbtHelper.read(tag, registries, "placed_states", STATES_CODEC).orElse(List.of());
        if (placedPositions.size() == placedStates.size()) {
            job.placedPositions.addAll(placedPositions);
            job.placedStates.addAll(placedStates);
        }

        job.coreFilled = tag.getBoolean("core_filled");
        job.justPlaced = tag.getBoolean("stalled");
        if (FORBIDDEN_ARCANUS_LOADED) {
            job.essenceSupply = new ForgeEssenceSupply(tag.getInt("essence_slots"));
        }
        job.ticks = tag.getInt("ticks");
        job.finishedActivations = tag.getInt("activations");
        job.recoverUntil = tag.getInt("recover_until");
        return Optional.of(job);
    }

    private record PlacedStack(BlockPos pos, ItemStack stack) {
    }

    private record PlannedStack(IItemHandler handler, int slot, ItemStack stack) {
    }
}
