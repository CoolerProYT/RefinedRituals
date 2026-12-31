package com.coolerpromc.refinedrituals.mixin;

import com.coolerpromc.refinedrituals.util.PatternComponentHelper;
import com.refinedmods.refinedstorage.api.autocrafting.Pattern;
import com.refinedmods.refinedstorage.api.autocrafting.task.TaskImpl;
import com.refinedmods.refinedstorage.api.resource.ResourceKey;
import com.refinedmods.refinedstorage.api.resource.list.MutableResourceList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;
import java.util.Map;

@Mixin(TaskImpl.class)
public class TaskImplMixin {
    @Shadow
    @Final
    private Map<Pattern, ?> patterns;

    @ModifyVariable(method = {"beforeInsert", "afterInsert"}, at = @At("HEAD"), argsOnly = true, name = "insertedResource")
    private ResourceKey refinedrituals$findExpectedResource(ResourceKey resource) {
        List<MutableResourceList> expectedOutputs = this.patterns.values().stream()
                .filter(ExternalTaskPatternAccessor.class::isInstance)
                .map(pattern -> ((ExternalTaskPatternAccessor) pattern).refinedrituals$getExpectedOutputs())
                .toList();
        return PatternComponentHelper.findExpectedResource(resource, expectedOutputs);
    }
}
