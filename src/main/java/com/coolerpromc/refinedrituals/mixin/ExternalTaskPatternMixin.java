package com.coolerpromc.refinedrituals.mixin;

import com.coolerpromc.refinedrituals.util.PatternPushHelper;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.refinedmods.refinedstorage.api.autocrafting.task.ExternalPatternSinkProvider;
import com.refinedmods.refinedstorage.api.resource.list.MutableResourceList;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = "com.refinedmods.refinedstorage.api.autocrafting.task.ExternalTaskPattern")
public class ExternalTaskPatternMixin {
    @WrapMethod(method = "acceptsIterationInputs")
    private boolean refinedrituals$trackPattern(MutableResourceList internalStorage, ExternalPatternSinkProvider sinkProvider, Operation<Boolean> original) {
        PatternPushHelper.begin(((AbstractTaskPatternAccessor) this).refinedrituals$getPattern());
        try {
            return original.call(internalStorage, sinkProvider);
        } finally {
            PatternPushHelper.end();
        }
    }
}
