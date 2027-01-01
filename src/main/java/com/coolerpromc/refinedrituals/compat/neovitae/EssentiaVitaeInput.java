package com.coolerpromc.refinedrituals.compat.neovitae;

import com.breakinblocks.neovitae.api.recipe.AraVitaeRecipe;
import com.breakinblocks.neovitae.common.fluid.NVFluids;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.common.support.resource.FluidResource;

import java.util.ArrayList;
import java.util.List;

public class EssentiaVitaeInput {
    public static List<List<ResourceAmount>> addTo(List<List<ResourceAmount>> inputs, Object recipe) {
        if (!(recipe instanceof AraVitaeRecipe araVitaeRecipe) || araVitaeRecipe.getTotalBlood() <= 0) {
            return inputs;
        }

        List<List<ResourceAmount>> newInputs = new ArrayList<>(inputs);
        newInputs.add(List.of(new ResourceAmount(new FluidResource(NVFluids.ESSENTIA_VITAE_SOURCE.get()), araVitaeRecipe.getTotalBlood())));
        return newInputs;
    }
}
