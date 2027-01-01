package com.coolerpromc.refinedrituals.ritual;

import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NetworkPowerSupply {
    private static final int WAIT_FOR_SOURCE_TICKS = 40;

    private final Map<BlockPos, Long> missingEnergy = new HashMap<>();
    private final Map<BlockPos, Integer> idleTicks = new HashMap<>();
    private boolean outOfPower = false;

    // rate in FE per tick
    public void tick(List<Target> targets, long rate, NetworkAccess network) {
        List<Target> idleTargets = new ArrayList<>();
        long requestedEnergy = 0;
        for (Target target : targets) {
            if (isIdle(target)) {
                idleTargets.add(target);
                requestedEnergy += getRequest(target);
            }
        }

        long amount = Math.min(requestedEnergy, rate);
        long energy = amount <= 0 ? 0 : network.extractEnergy(amount);
        this.outOfPower = !idleTargets.isEmpty() && energy <= 0;
        for (Target target : idleTargets) {
            long addedEnergy = Math.min(energy, getRequest(target));
            if (addedEnergy <= 0) break;

            target.addEnergy(addedEnergy);
            energy -= addedEnergy;
            this.missingEnergy.put(target.pos(), target.missingEnergy());
        }
    }

    private boolean isIdle(Target target) {
        long missing = target.missingEnergy();
        Long previousMissing = this.missingEnergy.put(target.pos(), missing);
        if (missing <= 0 || previousMissing == null || missing < previousMissing) {
            this.idleTicks.remove(target.pos());
            return false;
        }
        return this.idleTicks.merge(target.pos(), 1, Integer::sum) >= WAIT_FOR_SOURCE_TICKS;
    }

    private static long getRequest(Target target) {
        return Math.min(target.missingEnergy(), target.maxInput());
    }

    public boolean isOutOfPower() {
        return this.outOfPower;
    }

    public interface Target {
        BlockPos pos();

        long missingEnergy();

        long maxInput();

        void addEnergy(long amount);
    }
}
