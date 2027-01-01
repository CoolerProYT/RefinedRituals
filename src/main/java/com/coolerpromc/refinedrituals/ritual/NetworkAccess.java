package com.coolerpromc.refinedrituals.ritual;

import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

public interface NetworkAccess {
    ItemStack extract(Predicate<ItemStack> filter);

    boolean contains(Predicate<ItemStack> filter);

    // In FE
    long extractEnergy(long amount);

    long extractSource(long amount, boolean simulate);

    void insertSource(long amount);
}
