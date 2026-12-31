package com.coolerpromc.refinedrituals.util;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.WeakHashMap;

public class HeldFluidHelper {
    private static final Map<Level, Long2LongMap> HELD_POSITIONS = new WeakHashMap<>();

    public static void hold(Level level, BlockPos pos, int ticks) {
        HELD_POSITIONS.computeIfAbsent(level, key -> new Long2LongOpenHashMap()).put(pos.asLong(), level.getGameTime() + ticks);
    }

    public static void release(Level level, BlockPos pos) {
        Long2LongMap positions = HELD_POSITIONS.get(level);
        if (positions != null) {
            positions.remove(pos.asLong());
        }
    }

    public static boolean isHeld(Level level, BlockPos pos) {
        Long2LongMap positions = HELD_POSITIONS.get(level);
        if (positions == null || !positions.containsKey(pos.asLong())) {
            return false;
        }
        if (level.getGameTime() > positions.get(pos.asLong())) {
            positions.remove(pos.asLong());
            return false;
        }
        return true;
    }
}
