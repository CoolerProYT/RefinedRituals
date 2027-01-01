package com.coolerpromc.refinedrituals.compat;

import com.coolerpromc.refinedrituals.compat.arsnouveau.ImbuementInput;
import com.coolerpromc.refinedrituals.compat.neovitae.EssentiaVitaeInput;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class PatternInputs {
    private static final boolean NEO_VITAE_LOADED = ModList.get().isLoaded("neovitae");
    private static final boolean ARS_NOUVEAU_LOADED = ModList.get().isLoaded("ars_nouveau");

    public static List<List<ResourceAmount>> adjust(List<List<ResourceAmount>> inputs, @Nullable Object recipeBase) {
        Object recipe = recipeBase instanceof RecipeHolder<?> recipeHolder ? recipeHolder.value() : recipeBase;
        if (recipe == null) {
            return inputs;
        }

        List<List<ResourceAmount>> newInputs = inputs;
        if (NEO_VITAE_LOADED) {
            newInputs = EssentiaVitaeInput.addTo(newInputs, recipe);
        }
        if (ARS_NOUVEAU_LOADED) {
            newInputs = ImbuementInput.keepOnlyReagent(newInputs, recipe);
        }
        return newInputs;
    }
}
