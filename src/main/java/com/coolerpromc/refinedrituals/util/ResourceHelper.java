package com.coolerpromc.refinedrituals.util;

import com.coolerpromc.refinedrituals.ritual.FluidAmount;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.common.support.resource.FluidResource;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

public class ResourceHelper {
    public static FluidStack toFluidStack(FluidResource fluid, int amount) {
        return new FluidStack(BuiltInRegistries.FLUID.wrapAsHolder(fluid.fluid()), amount, fluid.components());
    }

    public static List<ResourceAmount> toResourceAmounts(List<ItemStack> stacks, List<FluidAmount> fluids) {
        List<ResourceAmount> resources = new ArrayList<>();
        for (ItemStack stack : stacks) {
            if (!stack.isEmpty()) {
                resources.add(new ResourceAmount(ItemResource.ofItemStack(stack), stack.getCount()));
            }
        }
        for (FluidAmount fluid : fluids) {
            if (fluid.amount() > 0) {
                resources.add(new ResourceAmount(fluid.fluid(), fluid.amount()));
            }
        }
        return resources;
    }
}
