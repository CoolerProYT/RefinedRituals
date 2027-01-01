package com.coolerpromc.refinedrituals.compat.actuallyadditions;

import com.coolerpromc.refinedrituals.ritual.NetworkPowerSupply;
import de.ellpeck.actuallyadditions.mod.crafting.EmpowererRecipe;
import de.ellpeck.actuallyadditions.mod.tile.TileEntityDisplayStand;
import de.ellpeck.actuallyadditions.mod.tile.TileEntityEmpowerer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.List;

public class EmpowererCompat {
    private static final int STAND_DISTANCE = 3;
    private static final int MAX_STAND_INPUT = 1000;

    public static List<NetworkPowerSupply.Target> getPowerTargets(ServerLevel level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof TileEntityEmpowerer empowerer) || empowerer.getCurrentRecipe() == null) {
            return List.of();
        }

        EmpowererRecipe recipe = empowerer.getCurrentRecipe().value();
        int neededEnergy = recipe.getEnergyPerStand() / recipe.getTime() * (recipe.getTime() - empowerer.processTime);
        List<NetworkPowerSupply.Target> targets = new ArrayList<>();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (level.getBlockEntity(pos.relative(direction, STAND_DISTANCE)) instanceof TileEntityDisplayStand stand) {
                targets.add(new StandTarget(stand, Math.min(neededEnergy, stand.storage.getMaxEnergyStored())));
            }
        }
        return targets;
    }

    private record StandTarget(TileEntityDisplayStand stand, int neededEnergy) implements NetworkPowerSupply.Target {
        @Override
        public BlockPos pos() {
            return this.stand.getBlockPos();
        }

        @Override
        public long missingEnergy() {
            return Math.max(0, this.neededEnergy - this.stand.storage.getEnergyStored());
        }

        @Override
        public long maxInput() {
            return MAX_STAND_INPUT;
        }

        @Override
        public void addEnergy(long amount) {
            this.stand.storage.receiveEnergyInternal((int) amount, false);
            this.stand.setChanged();
        }
    }
}
