package com.coolerpromc.refinedrituals.mixin.neovitae;

import com.breakinblocks.neovitae.common.blockentity.AraVitaeTile;
import com.coolerpromc.refinedrituals.compat.neovitae.AltarBasin;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AraVitaeTile.class)
public abstract class AraVitaeTileMixin implements AltarBasin {
    @Unique
    private long refinedrituals$outputPausedUntil = Long.MIN_VALUE;

    @Shadow
    public abstract int getMainCapacity();

    @Shadow
    public abstract int getMainTank();

    @Shadow
    public abstract int getOutputTank();

    @Shadow
    public abstract int getProgress();

    @Shadow
    private void setMainTank(int mainTank) {
    }

    @Override
    public int refinedrituals$fill(int amount) {
        int filled = Math.max(0, Math.min(amount, getMainCapacity() - getMainTank()));
        refinedrituals$changeMainTank(filled);
        return filled;
    }

    @Override
    public int refinedrituals$drain(int amount) {
        int drained = Math.max(0, Math.min(amount, getMainTank()));
        refinedrituals$changeMainTank(-drained);
        return drained;
    }

    @Override
    public int refinedrituals$getUsedAmount() {
        return getProgress();
    }

    @Override
    public void refinedrituals$pauseOutput(long untilGameTime) {
        this.refinedrituals$outputPausedUntil = untilGameTime;
    }

    @ModifyExpressionValue(method = "tickFluidTransfer", at = @At(value = "INVOKE", target = "Lcom/breakinblocks/neovitae/common/blockentity/AraVitaeTile;getIOCapacity()I"))
    private int refinedrituals$keepInMainTank(int original) {
        Level level = ((BlockEntity) (Object) this).getLevel();
        if (level != null && level.getGameTime() < this.refinedrituals$outputPausedUntil) {
            return Math.min(original, getOutputTank());
        }
        return original;
    }

    @Unique
    private void refinedrituals$changeMainTank(int amount) {
        if (amount != 0) {
            setMainTank(getMainTank() + amount);
            ((BlockEntity) (Object) this).setChanged();
        }
    }
}
