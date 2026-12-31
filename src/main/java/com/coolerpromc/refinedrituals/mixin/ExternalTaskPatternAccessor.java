package com.coolerpromc.refinedrituals.mixin;

import com.refinedmods.refinedstorage.api.resource.list.MutableResourceList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "com.refinedmods.refinedstorage.api.autocrafting.task.ExternalTaskPattern")
public interface ExternalTaskPatternAccessor {
    @Accessor("expectedOutputs")
    MutableResourceList refinedrituals$getExpectedOutputs();
}
