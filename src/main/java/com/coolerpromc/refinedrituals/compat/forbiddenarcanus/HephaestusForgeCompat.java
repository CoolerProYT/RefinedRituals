package com.coolerpromc.refinedrituals.compat.forbiddenarcanus;

import com.coolerpromc.refinedrituals.util.FakePlayerHelper;
import com.coolerpromc.refinedrituals.util.ItemHelper;
import com.stal111.forbidden_arcanus.common.block.entity.PedestalBlockEntity;
import com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HephaestusForgeCompat {
    private static final String VALID_RITUAL_KEY = "valid_ritual";

    public static void addRitualData(BlockEntity blockEntity, CompoundTag data) {
        if (blockEntity instanceof HephaestusForgeBlockEntity forge && !forge.getRitualManager().isRitualActive() && forge.getRitualManager().getValidRitual().isPresent()) {
            data.putBoolean(VALID_RITUAL_KEY, true);
        }
    }

    public static void stopRitual(ServerLevel level, BlockPos forgePos, List<BlockPos> pedestalPositions, List<ItemStack> stacks) {
        if (!(level.getBlockEntity(forgePos) instanceof HephaestusForgeBlockEntity forge) || !forge.getRitualManager().isRitualActive()) return;

        Map<PedestalBlockEntity, ItemStack> pedestalItems = new HashMap<>();
        for (BlockPos pos : pedestalPositions) {
            if (level.isLoaded(pos) && level.getBlockEntity(pos) instanceof PedestalBlockEntity pedestal && pedestal.hasStack()) {
                pedestalItems.put(pedestal, pedestal.getStack().copy());
            }
        }

        ItemHelper.addStack(stacks, FakePlayerHelper.takeFromMenu(level, forgePos, HephaestusForgeBlockEntity.MAIN_SLOT, stack -> true));
        pedestalItems.forEach((pedestal, stack) -> {
            if (!pedestal.hasStack()) {
                ItemHelper.addStack(stacks, stack);
            }
        });
    }
}
