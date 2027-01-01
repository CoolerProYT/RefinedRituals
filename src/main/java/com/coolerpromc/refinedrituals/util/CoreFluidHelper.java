package com.coolerpromc.refinedrituals.util;

import com.coolerpromc.refinedrituals.compat.neovitae.AltarBasin;
import com.coolerpromc.refinedrituals.config.ServerConfig;
import com.refinedmods.refinedstorage.common.support.resource.FluidResource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

public class CoreFluidHelper {
    private static final int PAUSE_MARGIN = 20;

    public static long fill(ServerLevel level, BlockPos pos, FluidResource fluid, long amount) {
        int fillAmount = (int) Math.min(Integer.MAX_VALUE, amount);
        if (level.getBlockEntity(pos) instanceof AltarBasin altarBasin) {
            altarBasin.refinedrituals$pauseOutput(level.getGameTime() + ServerConfig.CONFIG.pollInterval.get() + PAUSE_MARGIN);
            return altarBasin.refinedrituals$fill(fillAmount);
        }

        IFluidHandler handler = getHandler(level, pos);
        if (handler == null || fillAmount <= 0) {
            return 0;
        }
        return handler.fill(ResourceHelper.toFluidStack(fluid, fillAmount), IFluidHandler.FluidAction.EXECUTE);
    }

    public static long takeBack(ServerLevel level, BlockPos pos, FluidResource fluid, long filledAmount) {
        int amount = (int) Math.min(Integer.MAX_VALUE, filledAmount);
        if (level.getBlockEntity(pos) instanceof AltarBasin altarBasin) {
            return altarBasin.refinedrituals$drain(amount - altarBasin.refinedrituals$getUsedAmount());
        }

        IFluidHandler handler = getHandler(level, pos);
        if (handler == null || amount <= 0) {
            return 0;
        }
        return handler.drain(ResourceHelper.toFluidStack(fluid, amount), IFluidHandler.FluidAction.EXECUTE).getAmount();
    }

    private static @Nullable IFluidHandler getHandler(ServerLevel level, BlockPos pos) {
        IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, null);
        return handler != null ? handler : level.getCapability(Capabilities.FluidHandler.BLOCK, pos, Direction.UP);
    }
}
