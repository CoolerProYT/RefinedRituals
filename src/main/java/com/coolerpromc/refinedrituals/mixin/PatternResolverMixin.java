package com.coolerpromc.refinedrituals.mixin;

import com.coolerpromc.refinedrituals.util.PatternComponentHelper;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.refinedmods.refinedstorage.common.autocrafting.PatternResolver;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PatternResolver.class)
public class PatternResolverMixin {
    @ModifyExpressionValue(method = "getOutput", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/CraftingRecipe;assemble(Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack refinedrituals$removeRandomComponents(ItemStack result) {
        return result.isEmpty() ? result : PatternComponentHelper.withExpectedComponents(result, new ItemStack(result.getItem()));
    }
}
