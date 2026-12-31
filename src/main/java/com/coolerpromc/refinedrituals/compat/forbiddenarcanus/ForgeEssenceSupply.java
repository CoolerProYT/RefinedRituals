package com.coolerpromc.refinedrituals.compat.forbiddenarcanus;

import com.coolerpromc.refinedrituals.RefinedRituals;
import com.coolerpromc.refinedrituals.ritual.NetworkAccess;
import com.coolerpromc.refinedrituals.util.FakePlayerHelper;
import com.coolerpromc.refinedrituals.util.ItemHelper;
import com.stal111.forbidden_arcanus.common.block.entity.PedestalBlockEntity;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeBlockEntity;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.Ritual;
import com.stal111.forbidden_arcanus.common.essence.EssenceSet;
import com.stal111.forbidden_arcanus.common.essence.EssenceType;
import com.stal111.forbidden_arcanus.common.essence.source.EssenceSource;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerDefinition;
import com.stal111.forbidden_arcanus.common.item.enhancer.EnhancerHelper;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ForgeEssenceSupply {
    private static final TagKey<Item> NOT_USED_AS_ESSENCE = TagKey.create(Registries.ITEM, RefinedRituals.id("not_used_as_essence"));
    private static final int ENHANCER_SLOT_COUNT = 4;
    private static final int FIRST_ESSENCE_SLOT = 5;
    private static final EssenceSet UNLIMITED = new EssenceSet(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE);

    private int suppliedSlots;
    private List<ItemStack> missingEssences = List.of();

    public ForgeEssenceSupply(int suppliedSlots) {
        this.suppliedSlots = suppliedSlots;
    }

    public void tick(ServerLevel level, BlockPos forgePos, List<BlockPos> pedestalPositions, NetworkAccess network, List<ItemStack> outputBuffer) {
        this.missingEssences = List.of();
        if (!(level.getBlockEntity(forgePos) instanceof HephaestusForgeBlockEntity forge)) return;

        EssenceSet cost = forge.hasActiveRitual() ? null : findCost(level, forge, forgePos, pedestalPositions);
        if (cost == null) {
            takeBack(level, forgePos, outputBuffer);
            return;
        }

        List<ItemStack> missing = new ArrayList<>();
        for (EssenceType type : EssenceType.values()) {
            boolean hasEnough = forge.getEssenceAmount(type) >= cost.get(type);
            takeBackFromSlot(level, forgePos, type, hasEnough, outputBuffer);
            if (!hasEnough && !supply(level, forgePos, type, network)) {
                missing.add(createIcon(type));
            }
        }
        this.missingEssences = missing;
    }

    private boolean supply(ServerLevel level, BlockPos forgePos, EssenceType type, NetworkAccess network) {
        int slot = FIRST_ESSENCE_SLOT + type.ordinal();
        ItemStack existingStack = FakePlayerHelper.getMenuItem(level, forgePos, slot);
        if (!existingStack.isEmpty()) {
            return EssenceSource.findValidSource(existingStack, type).isPresent();
        }

        ItemStack stack = network.extract(item -> !item.is(NOT_USED_AS_ESSENCE) && EssenceSource.findValidSource(item, type).isPresent());
        if (stack.isEmpty() || !FakePlayerHelper.insertIntoMenu(level, forgePos, slot, stack)) {
            return false;
        }
        this.suppliedSlots |= 1 << type.ordinal();
        return true;
    }

    public void takeBack(ServerLevel level, BlockPos forgePos, List<ItemStack> outputBuffer) {
        for (EssenceType type : EssenceType.values()) {
            takeBackFromSlot(level, forgePos, type, true, outputBuffer);
        }
    }

    private void takeBackFromSlot(ServerLevel level, BlockPos forgePos, EssenceType type, boolean takeFilled, List<ItemStack> outputBuffer) {
        int bit = 1 << type.ordinal();
        if ((this.suppliedSlots & bit) == 0) return;

        int slot = FIRST_ESSENCE_SLOT + type.ordinal();
        ItemStack stack = FakePlayerHelper.takeFromMenu(level, forgePos, slot, item -> takeFilled || EssenceSource.findValidSource(item, type).isEmpty());
        ItemHelper.addStack(outputBuffer, stack);
        if (FakePlayerHelper.getMenuItem(level, forgePos, slot).isEmpty()) {
            this.suppliedSlots &= ~bit;
        }
    }

    private static @Nullable EssenceSet findCost(ServerLevel level, HephaestusForgeBlockEntity forge, BlockPos forgePos, List<BlockPos> pedestalPositions) {
        List<ItemStack> pedestalItems = new ArrayList<>();
        for (BlockPos pos : pedestalPositions) {
            if (level.getBlockEntity(pos) instanceof PedestalBlockEntity pedestal && pedestal.hasStack()) {
                pedestalItems.add(pedestal.getStack());
            }
        }

        ItemStack mainItem = forge.getSharedData().getMainSlotInventory().getStack();
        HolderSet<EnhancerDefinition> enhancers = getEnhancers(level, forgePos);
        return level.registryAccess().lookupOrThrow(FARegistries.RITUAL).listElements().map(Holder::value)
                .filter(ritual -> ritual.checkIngredients(pedestalItems, mainItem) && ritual.requirements().checkRequirements(forge.getSharedData().getTier(), enhancers, UNLIMITED))
                .findFirst().map(ritual -> ritual.requirements().getEffectiveEssences(enhancers)).orElse(null);
    }

    private static HolderSet<EnhancerDefinition> getEnhancers(ServerLevel level, BlockPos forgePos) {
        List<Holder<EnhancerDefinition>> enhancers = new ArrayList<>();
        for (int slot = 0; slot < ENHANCER_SLOT_COUNT; slot++) {
            EnhancerHelper.getEnhancerHolder(FakePlayerHelper.getMenuItem(level, forgePos, slot)).ifPresent(enhancers::add);
        }
        return HolderSet.direct(enhancers);
    }

    private static ItemStack createIcon(EssenceType type) {
        ItemStack stack = new ItemStack(Items.PAPER);
        stack.set(DataComponents.ITEM_NAME, type.getComponent());
        return stack;
    }

    public List<ItemStack> getMissingEssences() {
        return this.missingEssences;
    }

    public int getSuppliedSlots() {
        return this.suppliedSlots;
    }
}
