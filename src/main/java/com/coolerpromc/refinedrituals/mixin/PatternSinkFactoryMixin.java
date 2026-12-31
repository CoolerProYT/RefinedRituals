package com.coolerpromc.refinedrituals.mixin;

import com.coolerpromc.refinedrituals.ritual.RitualAssemblerPatternSink;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.refinedmods.refinedstorage.common.api.autocrafting.PlatformPatternProviderExternalPatternSink;
import com.refinedmods.refinedstorage.neoforge.autocrafting.ResourceHandlerPatternProviderExternalPatternSinkFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ResourceHandlerPatternProviderExternalPatternSinkFactory.class)
public class PatternSinkFactoryMixin {
    @ModifyReturnValue(method = "create", at = @At("RETURN"))
    private PlatformPatternProviderExternalPatternSink refinedrituals$supportAssembler(PlatformPatternProviderExternalPatternSink original, ServerLevel level, BlockPos pos, Direction direction) {
        return new RitualAssemblerPatternSink(original, level, pos.immutable(), direction);
    }
}
