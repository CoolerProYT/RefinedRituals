package com.coolerpromc.refinedrituals.mixin;

import com.coolerpromc.refinedrituals.util.HeldFluidHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public class ServerLevelMixin {
    @Inject(method = "tickFluid", at = @At("HEAD"), cancellable = true)
    private void refinedrituals$holdFluid(BlockPos pos, Fluid fluid, CallbackInfo ci) {
        if (HeldFluidHelper.isHeld((Level) (Object) this, pos)) {
            ci.cancel();
        }
    }
}
