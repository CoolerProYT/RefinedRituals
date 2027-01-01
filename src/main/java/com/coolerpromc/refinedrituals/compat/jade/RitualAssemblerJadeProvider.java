package com.coolerpromc.refinedrituals.compat.jade;

import com.coolerpromc.refinedrituals.core.AssemblerStatus;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.common.api.RefinedStorageClientApi;
import com.refinedmods.refinedstorage.common.api.support.resource.ResourceRendering;
import com.refinedmods.refinedstorage.common.support.resource.FluidResource;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.theme.IThemeHelper;
import snownee.jade.api.ui.IElementHelper;

import java.util.Optional;

public enum RitualAssemblerJadeProvider implements IBlockComponentProvider {
    INSTANCE;

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        Optional<AssemblerStatus> data = RitualAssemblerJadeDataProvider.INSTANCE.decodeFromData(accessor);
        if (data.isEmpty()) {
            return;
        }

        AssemblerStatus status = data.get();
        IThemeHelper theme = IThemeHelper.get();
        if (status.corePos().isPresent()) {
            tooltip.add(Component.translatable("jade.refinedrituals.core", theme.info(status.coreName()), status.getLinkText()));
            if (accessor.showDetails()) {
                BlockPos corePos = status.corePos().get();
                tooltip.add(Component.literal(corePos.getX() + ", " + corePos.getY() + ", " + corePos.getZ()));
            }
        }

        Component stateText = status.getStateText();
        switch (status.state()) {
            case NO_CORE, INVALID_CORE, DISABLED_CORE, PATTERN_REFUSED -> tooltip.add(theme.danger(stateText));
            case NEEDS_ITEM, NEEDS_PICKAXE, NO_POWER, NEEDS_ESSENCE, RECOVERING, RETURNING -> tooltip.add(theme.warning(stateText));
            case WORKING -> tooltip.add(theme.success(Component.translatable("jade.refinedrituals.working", stateText, AssemblerStatus.formatTicks(status.elapsedTicks()))));
            case IDLE -> tooltip.add(theme.info(stateText));
        }

        if (status.isCrafting()) {
            for (int i = 0; i < status.outputs().size(); i++) {
                ResourceAmount output = status.outputs().get(i);
                if (i == 0) {
                    tooltip.add(IElementHelper.get().smallItem(getIcon(output)));
                } else {
                    tooltip.append(IElementHelper.get().smallItem(getIcon(output)));
                }
                tooltip.append(getDisplayText(output));
            }
        }
    }

    private static ItemStack getIcon(ResourceAmount output) {
        if (output.resource() instanceof ItemResource item) {
            return item.toItemStack(output.amount());
        }
        return output.resource() instanceof FluidResource fluid ? new ItemStack(fluid.fluid().getBucket()) : ItemStack.EMPTY;
    }

    private static Component getDisplayText(ResourceAmount output) {
        ResourceRendering rendering = RefinedStorageClientApi.INSTANCE.getResourceRendering(output.resource().getClass());
        String amount = output.resource() instanceof ItemResource ? String.valueOf(output.amount()) : rendering.formatAmount(output.amount()) + " ";
        return Component.translatable("jade.refinedrituals.output", amount, rendering.getDisplayName(output.resource()));
    }

    @Override
    public ResourceLocation getUid() {
        return RitualAssemblerJadeDataProvider.UID;
    }
}
