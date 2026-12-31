package com.coolerpromc.refinedrituals.mixin;

import com.coolerpromc.refinedrituals.util.ResourceVariants;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.refinedmods.refinedstorage.api.autocrafting.Ingredient;
import com.refinedmods.refinedstorage.api.autocrafting.Pattern;
import com.refinedmods.refinedstorage.api.autocrafting.PatternType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(targets = "com.refinedmods.refinedstorage.api.autocrafting.calculation.CraftingTree")
public class CraftingTreeMixin {
    @Shadow
    @Final
    private Pattern pattern;

    @ModifyExpressionValue(method = "calculate", at = @At(value = "INVOKE", target = "Lcom/refinedmods/refinedstorage/api/autocrafting/PatternLayout;ingredients()Ljava/util/List;"))
    private List<Ingredient> refinedrituals$addVariants(List<Ingredient> ingredients) {
        return this.pattern.layout().type() == PatternType.EXTERNAL ? ResourceVariants.addVariants(ingredients) : ingredients;
    }
}
