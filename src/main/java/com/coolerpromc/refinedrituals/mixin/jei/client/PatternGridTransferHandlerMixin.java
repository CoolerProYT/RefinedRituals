package com.coolerpromc.refinedrituals.mixin.jei.client;

import com.coolerpromc.refinedrituals.compat.PatternInputs;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(targets = "com.refinedmods.refinedstorage.jei.common.PatternGridProcessingRecipeTransferHandler")
public class PatternGridTransferHandlerMixin {
    @ModifyExpressionValue(method = "transferRecipe(Lcom/refinedmods/refinedstorage/common/autocrafting/patterngrid/PatternGridContainerMenu;Ljava/lang/Object;Lmezz/jei/api/gui/ingredient/IRecipeSlotsView;Lnet/minecraft/world/entity/player/Player;ZZ)Lmezz/jei/api/recipe/transfer/IRecipeTransferError;",
            at = @At(value = "INVOKE", target = "Lcom/refinedmods/refinedstorage/jei/common/SlotUtil;getResources(Lmezz/jei/api/gui/ingredient/IRecipeSlotsView;Lmezz/jei/api/recipe/RecipeIngredientRole;)Ljava/util/List;", ordinal = 0))
    private List<List<ResourceAmount>> refinedrituals$adjustInputs(List<List<ResourceAmount>> inputs, @Local(argsOnly = true) Object recipeBase) {
        return PatternInputs.adjust(inputs, recipeBase);
    }
}
