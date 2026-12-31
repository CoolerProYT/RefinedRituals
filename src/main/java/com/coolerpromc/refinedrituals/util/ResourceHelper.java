package com.coolerpromc.refinedrituals.util;

import com.coolerpromc.refinedrituals.ritual.FluidAmount;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.common.support.resource.FluidResource;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ResourceHelper {
    public static FluidResource toNetworkFluid(net.neoforged.neoforge.transfer.fluid.FluidResource fluid) {
        return new FluidResource(fluid.getFluid(), fluid.getComponentsPatch());
    }

    public static net.neoforged.neoforge.transfer.fluid.FluidResource toFluid(FluidResource fluid) {
        return net.neoforged.neoforge.transfer.fluid.FluidResource.of(fluid.fluid(), fluid.components());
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
                resources.add(new ResourceAmount(toNetworkFluid(fluid.fluid()), fluid.amount()));
            }
        }
        return resources;
    }
}
