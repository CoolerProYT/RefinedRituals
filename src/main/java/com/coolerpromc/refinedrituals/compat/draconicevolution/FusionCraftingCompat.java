package com.coolerpromc.refinedrituals.compat.draconicevolution;

import com.brandon3055.draconicevolution.api.crafting.IFusionInjector;
import com.brandon3055.draconicevolution.blocks.tileentity.TileFusionCraftingCore;
import com.brandon3055.draconicevolution.blocks.tileentity.TileFusionCraftingInjector;
import com.coolerpromc.refinedrituals.ritual.NetworkPowerSupply;
import com.coolerpromc.refinedrituals.util.ItemHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FusionCraftingCompat {
    public static @Nullable List<BlockPos> getInjectorPositions(ServerLevel level, BlockPos corePos) {
        if (!(level.getBlockEntity(corePos) instanceof TileFusionCraftingCore core)) {
            return null;
        }

        core.updateInjectors();
        return core.getInjectors().stream().filter(TileFusionCraftingInjector.class::isInstance).map(TileFusionCraftingInjector.class::cast)
                .sorted(Comparator.comparingInt((TileFusionCraftingInjector injector) -> -injector.getInjectorTier().index)
                        .thenComparingDouble(injector -> injector.getBlockPos().distSqr(corePos))
                        .thenComparingLong(injector -> injector.getBlockPos().asLong()))
                .map(BlockEntity::getBlockPos).toList();
    }

    public static void startCraft(ServerLevel level, BlockPos corePos) {
        if (level.getBlockEntity(corePos) instanceof TileFusionCraftingCore core && !core.isCrafting() && !core.getCatalystStack().isEmpty() && core.getOutputStack().isEmpty()) {
            core.startCraft();
        }
    }

    public static List<NetworkPowerSupply.Target> getPowerTargets(ServerLevel level, BlockPos corePos) {
        if (!(level.getBlockEntity(corePos) instanceof TileFusionCraftingCore core) || !core.isCrafting()) {
            return List.of();
        }

        List<NetworkPowerSupply.Target> targets = new ArrayList<>();
        for (IFusionInjector injector : core.getInjectors()) {
            if (injector instanceof TileFusionCraftingInjector injectorTile) {
                targets.add(new InjectorTarget(injectorTile));
            }
        }
        return targets;
    }

    public static void takeCatalyst(ServerLevel level, BlockPos corePos, List<ItemStack> stacks) {
        if (level.getBlockEntity(corePos) instanceof TileFusionCraftingCore core && !core.getCatalystStack().isEmpty()) {
            ItemStack catalyst = core.getCatalystStack().copy();
            core.setCatalystStack(ItemStack.EMPTY);
            ItemHelper.addStack(stacks, catalyst);
        }
    }

    private record InjectorTarget(TileFusionCraftingInjector injector) implements NetworkPowerSupply.Target {
        @Override
        public BlockPos pos() {
            return this.injector.getBlockPos();
        }

        @Override
        public long missingEnergy() {
            return Math.max(0, this.injector.getEnergyRequirement() - this.injector.getInjectorEnergy());
        }

        @Override
        public long maxInput() {
            return this.injector.chargeRate.get();
        }

        @Override
        public void addEnergy(long amount) {
            this.injector.setInjectorEnergy(this.injector.getInjectorEnergy() + amount);
        }
    }
}
