package com.coolerpromc.refinedrituals.mixin.neovitae.client;

import com.breakinblocks.neovitae.api.recipe.AraVitaeRecipe;
import com.breakinblocks.neovitae.common.fluid.NVFluids;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.common.support.resource.FluidResource;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

@Mixin(targets = "com.refinedmods.refinedstorage.jei.common.PatternGridProcessingRecipeTransferHandler")
public class PatternGridTransferHandlerMixin {
    @ModifyExpressionValue(method = "transferRecipe(Lcom/refinedmods/refinedstorage/common/autocrafting/patterngrid/PatternGridContainerMenu;Ljava/lang/Object;Lmezz/jei/api/gui/ingredient/IRecipeSlotsView;Lnet/minecraft/world/entity/player/Player;ZZ)Lmezz/jei/api/recipe/transfer/IRecipeTransferError;",
            at = @At(value = "INVOKE", target = "Lcom/refinedmods/refinedstorage/jei/common/SlotUtil;getResources(Lmezz/jei/api/gui/ingredient/IRecipeSlotsView;Lmezz/jei/api/recipe/RecipeIngredientRole;)Ljava/util/List;", ordinal = 0))
    private List<List<ResourceAmount>> refinedrituals$addEssentiaVitae(List<List<ResourceAmount>> inputs, @Local(argsOnly = true) Object recipeBase) {
        Object recipe = recipeBase instanceof RecipeHolder<?> recipeHolder ? recipeHolder.value() : recipeBase;
        if (!(recipe instanceof AraVitaeRecipe araVitaeRecipe) || araVitaeRecipe.getTotalBlood() <= 0) {
            return inputs;
        }

        List<List<ResourceAmount>> newInputs = new ArrayList<>(inputs);
        newInputs.add(List.of(new ResourceAmount(new FluidResource(NVFluids.ESSENTIA_VITAE_SOURCE.get()), araVitaeRecipe.getTotalBlood())));
        return newInputs;
    }
}
