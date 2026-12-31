package com.coolerpromc.refinedrituals.mixin;

import com.coolerpromc.refinedrituals.util.ResourceVariants;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.refinedmods.refinedstorage.api.autocrafting.PatternRepository;
import com.refinedmods.refinedstorage.api.autocrafting.calculation.CancellationToken;
import com.refinedmods.refinedstorage.api.autocrafting.calculation.CraftingCalculatorImpl;
import com.refinedmods.refinedstorage.api.autocrafting.calculation.CraftingCalculatorListener;
import com.refinedmods.refinedstorage.api.resource.ResourceKey;
import com.refinedmods.refinedstorage.api.storage.root.RootStorage;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(CraftingCalculatorImpl.class)
public class CraftingCalculatorImplMixin {
    @Shadow
    @Final
    private PatternRepository patternRepository;

    @Shadow
    @Final
    private RootStorage rootStorage;

    @WrapMethod(method = "calculate")
    private <T> void refinedrituals$findVariants(ResourceKey resource, long amount, CraftingCalculatorListener<T> listener, CancellationToken cancellationToken, Operation<Void> original) {
        ResourceVariants.begin(this.rootStorage, this.patternRepository);
        try {
            original.call(resource, amount, listener, cancellationToken);
        } finally {
            ResourceVariants.end();
        }
    }
}
