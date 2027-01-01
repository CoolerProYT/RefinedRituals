package com.coolerpromc.refinedrituals.ritual;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.refinedmods.refinedstorage.common.support.resource.FluidResource;
import com.refinedmods.refinedstorage.common.support.resource.ResourceCodecs;

// In mB
public record FluidAmount(FluidResource fluid, long amount) {
    public static final Codec<FluidAmount> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceCodecs.FLUID_CODEC.fieldOf("fluid").forGetter(FluidAmount::fluid),
            Codec.LONG.fieldOf("amount").forGetter(FluidAmount::amount)
    ).apply(instance, FluidAmount::new));
}
