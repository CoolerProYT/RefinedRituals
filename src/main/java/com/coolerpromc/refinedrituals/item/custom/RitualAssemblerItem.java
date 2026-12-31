package com.coolerpromc.refinedrituals.item.custom;

import com.refinedmods.refinedstorage.common.api.support.HelpTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.Optional;

public class RitualAssemblerItem extends BlockItem {
    public RitualAssemblerItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return Optional.of(new HelpTooltipComponent(Component.translatable("block.refinedrituals.ritual_assembler.help")));
    }
}
