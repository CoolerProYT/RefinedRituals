package com.coolerpromc.refinedrituals.compat.powah;

import com.coolerpromc.refinedrituals.config.ServerConfig;
import com.coolerpromc.refinedrituals.ritual.NetworkAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import owmii.powah.block.energizing.EnergizingOrbBlockEntity;

public class OrbPowerSupply {
    private static final int WAIT_FOR_ROD_TICKS = 40;
    private static final long NO_RECIPE = -1;

    private long missingEnergy = NO_RECIPE;
    private int idleTicks = 0;
    private boolean outOfPower = false;

    public void tick(ServerLevel level, BlockPos orbPos, NetworkAccess network) {
        if (!(level.getBlockEntity(orbPos) instanceof EnergizingOrbBlockEntity orb) || !orb.containRecipe()) {
            this.missingEnergy = NO_RECIPE;
            this.outOfPower = false;
            return;
        }

        long missing = orb.getBuffer().getEmpty();
        boolean isCharging = this.missingEnergy == NO_RECIPE || missing < this.missingEnergy;
        this.idleTicks = isCharging ? 0 : this.idleTicks + 1;
        this.missingEnergy = missing;
        if (this.idleTicks < WAIT_FOR_ROD_TICKS) {
            this.outOfPower = false;
            return;
        }

        long amount = Math.min(missing, ServerConfig.CONFIG.orbPowerRate.get());
        long energy = amount <= 0 ? 0 : network.extractEnergy(amount);
        if (energy > 0) {
            orb.fillEnergy(energy);
            this.missingEnergy = orb.containRecipe() ? orb.getBuffer().getEmpty() : NO_RECIPE;
        }
        this.outOfPower = energy <= 0;
    }

    public boolean isOutOfPower() {
        return this.outOfPower;
    }
}
