package com.coolerpromc.refinedrituals.ritual;

import com.coolerpromc.refinedrituals.util.CoreFluidHelper;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.refinedmods.refinedstorage.common.support.resource.FluidResource;
import com.refinedmods.refinedstorage.common.support.resource.ResourceCodecs;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidType;

public class FluidFill {
    public static final Codec<FluidFill> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceCodecs.FLUID_CODEC.fieldOf("fluid").forGetter(FluidFill::getFluid),
            Codec.LONG.fieldOf("held").forGetter(FluidFill::getHeldAmount),
            Codec.LONG.fieldOf("filled").forGetter(fluidFill -> fluidFill.filledAmount)
    ).apply(instance, FluidFill::new));

    private final FluidResource fluid;
    private long heldAmount;
    private long filledAmount;

    public FluidFill(FluidResource fluid, long heldAmount, long filledAmount) {
        this.fluid = fluid;
        this.heldAmount = heldAmount;
        this.filledAmount = filledAmount;
    }

    public void fill(ServerLevel level, BlockPos corePos) {
        long filled = CoreFluidHelper.fill(level, corePos, this.fluid, this.heldAmount);
        this.heldAmount -= filled;
        this.filledAmount += filled;
    }

    public BlockState getBlock() {
        return this.fluid.fluid().defaultFluidState().createLegacyBlock();
    }

    public boolean canPlaceBlock() {
        return this.heldAmount >= FluidType.BUCKET_VOLUME && !getBlock().isAir();
    }

    public void placeBlock() {
        this.heldAmount -= FluidType.BUCKET_VOLUME;
        this.filledAmount += FluidType.BUCKET_VOLUME;
    }

    public void takeBack(ServerLevel level, BlockPos corePos) {
        this.heldAmount += CoreFluidHelper.takeBack(level, corePos, this.fluid, this.filledAmount);
        this.filledAmount = 0;
    }

    public FluidResource getFluid() {
        return this.fluid;
    }

    public long getHeldAmount() {
        return this.heldAmount;
    }

    public long getTotalAmount() {
        return this.heldAmount + this.filledAmount;
    }
}
