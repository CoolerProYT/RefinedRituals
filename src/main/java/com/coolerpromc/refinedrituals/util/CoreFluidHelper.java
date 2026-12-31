package com.coolerpromc.refinedrituals.util;

import com.coolerpromc.refinedrituals.compat.neovitae.AltarBasin;
import com.coolerpromc.refinedrituals.config.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

public class CoreFluidHelper {
    private static final int PAUSE_MARGIN = 20;

    public static long fill(ServerLevel level, BlockPos pos, FluidResource fluid, long amount) {
        int fillAmount = (int) Math.min(Integer.MAX_VALUE, amount);
        if (level.getBlockEntity(pos) instanceof AltarBasin altarBasin) {
            altarBasin.refinedrituals$pauseOutput(level.getGameTime() + ServerConfig.CONFIG.pollInterval.get() + PAUSE_MARGIN);
            return altarBasin.refinedrituals$fill(fillAmount);
        }

        ResourceHandler<FluidResource> handler = getHandler(level, pos);
        if (handler == null) {
            return 0;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            int filled = handler.insert(fluid, fillAmount, transaction);
            transaction.commit();
            return filled;
        }
    }

    public static long takeBack(ServerLevel level, BlockPos pos, FluidResource fluid, long filledAmount) {
        int amount = (int) Math.min(Integer.MAX_VALUE, filledAmount);
        if (level.getBlockEntity(pos) instanceof AltarBasin altarBasin) {
            return altarBasin.refinedrituals$drain(amount - altarBasin.refinedrituals$getUsedAmount());
        }

        ResourceHandler<FluidResource> handler = getHandler(level, pos);
        if (handler == null) {
            return 0;
        }
        try (Transaction transaction = Transaction.openRoot()) {
            int drained = handler.extract(fluid, amount, transaction);
            transaction.commit();
            return drained;
        }
    }

    private static @Nullable ResourceHandler<FluidResource> getHandler(ServerLevel level, BlockPos pos) {
        ResourceHandler<FluidResource> handler = level.getCapability(Capabilities.Fluid.BLOCK, pos, null);
        return handler != null ? handler : level.getCapability(Capabilities.Fluid.BLOCK, pos, Direction.UP);
    }
}
