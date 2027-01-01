package com.coolerpromc.refinedrituals.compat.arsnouveau;

import com.hollingsworth.arsnouveau.common.crafting.recipes.ImbuementRecipe;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;

import java.util.Arrays;
import java.util.List;

public class ImbuementInput {
    public static List<List<ResourceAmount>> keepOnlyReagent(List<List<ResourceAmount>> inputs, Object recipe) {
        if (!(recipe instanceof ImbuementRecipe imbuementRecipe)) {
            return inputs;
        }
        return List.of(Arrays.stream(imbuementRecipe.getInput().getItems()).map(stack -> new ResourceAmount(ItemResource.ofItemStack(stack), stack.getCount())).toList());
    }
}
