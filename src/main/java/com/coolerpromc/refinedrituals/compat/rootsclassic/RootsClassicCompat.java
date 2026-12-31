package com.coolerpromc.refinedrituals.compat.rootsclassic;

import elucent.rootsclassic.block.altar.AltarBlockEntity;
import elucent.rootsclassic.block.brazier.BrazierBlockEntity;
import elucent.rootsclassic.ritual.RitualPillars;
import elucent.rootsclassic.ritual.RitualRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class RootsClassicCompat {
    public static void resumeRitual(ServerLevel level, BlockPos corePos) {
        if (level.getBlockEntity(corePos) instanceof AltarBlockEntity altar && altar.getProgress() > 0 && altar.getCurrentRitual() == null) {
            RitualRegistry.findMatchingByIngredients(altar).ifPresent(altar::setCurrentRitual);
        }
    }

    public static void lightBraziers(ServerLevel level, List<BlockPos> brazierPositions) {
        for (BlockPos pos : brazierPositions) {
            if (level.getBlockEntity(pos) instanceof BrazierBlockEntity brazier && !brazier.isBurning() && !brazier.getHeldItem().isEmpty()) {
                setBurning(level, brazier, true);
            }
        }
    }

    public static void extinguishBraziers(ServerLevel level, BlockPos corePos, List<BlockPos> brazierPositions) {
        if (!(level.getBlockEntity(corePos) instanceof AltarBlockEntity)) return;

        for (BrazierBlockEntity brazier : RitualPillars.getRecipeBraziers(level, corePos)) {
            if (brazier.isBurning() && (brazier.getHeldItem().isEmpty() || brazierPositions.contains(brazier.getBlockPos()))) {
                setBurning(level, brazier, false);
            }
        }
    }

    public static boolean syncBraziers(ServerLevel level, BlockPos corePos) {
        if (!(level.getBlockEntity(corePos) instanceof AltarBlockEntity altar) || altar.getProgress() <= 0) {
            return false;
        }

        for (BrazierBlockEntity brazier : RitualPillars.getRecipeBraziers(level, corePos)) {
            level.sendBlockUpdated(brazier.getBlockPos(), brazier.getBlockState(), brazier.getBlockState(), Block.UPDATE_CLIENTS);
        }
        return true;
    }

    private static void setBurning(ServerLevel level, BrazierBlockEntity brazier, boolean burning) {
        brazier.setBurning(burning);
        brazier.setChanged();
        level.sendBlockUpdated(brazier.getBlockPos(), brazier.getBlockState(), brazier.getBlockState(), Block.UPDATE_CLIENTS);
    }

    public static boolean cancelRitual(ServerLevel level, BlockPos corePos) {
        if (!(level.getBlockEntity(corePos) instanceof AltarBlockEntity altar) || altar.getProgress() <= 0) {
            return false;
        }

        altar.setProgress(0);
        altar.setCurrentRitual(null);
        level.sendBlockUpdated(corePos, altar.getBlockState(), altar.getBlockState(), 3);
        return true;
    }
}
