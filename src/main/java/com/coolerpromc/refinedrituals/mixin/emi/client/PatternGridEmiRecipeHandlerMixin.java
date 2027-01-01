package com.coolerpromc.refinedrituals.mixin.emi.client;

import com.coolerpromc.refinedrituals.compat.PatternInputs;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import dev.emi.emi.api.recipe.EmiRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(targets = "com.refinedmods.refinedstorage.emi.common.PatternGridEmiRecipeHandler")
public class PatternGridEmiRecipeHandlerMixin {
    @ModifyExpressionValue(method = "transferProcessingRecipe", at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;toList()Ljava/util/List;", ordinal = 0))
    private List<List<ResourceAmount>> refinedrituals$adjustInputs(List<List<ResourceAmount>> inputs, @Local(argsOnly = true) EmiRecipe recipe) {
        return PatternInputs.adjust(inputs, recipe.getBackingRecipe());
    }
}
