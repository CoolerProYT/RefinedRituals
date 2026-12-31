package com.coolerpromc.refinedrituals.ritual;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

// In mB
public record FluidAmount(FluidResource fluid, long amount) {
    public static final Codec<FluidAmount> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            FluidResource.CODEC.fieldOf("fluid").forGetter(FluidAmount::fluid),
            Codec.LONG.fieldOf("amount").forGetter(FluidAmount::amount)
    ).apply(instance, FluidAmount::new));
}
