package com.coolerpromc.refinedrituals.item.custom;

import com.coolerpromc.refinedrituals.block.entity.custom.RitualAssemblerBlockEntity;
import com.coolerpromc.refinedrituals.config.ServerConfig;
import com.coolerpromc.refinedrituals.datacomponent.ModDataComponents;
import com.coolerpromc.refinedrituals.ritual.RitualProfiles;
import com.refinedmods.refinedstorage.common.api.support.HelpTooltipComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.function.Consumer;

public class RitualLinkerItem extends Item {
    public RitualLinkerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        if (!(context.getLevel() instanceof ServerLevel level)) {
            return InteractionResult.SUCCESS;
        }

        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        if (level.getBlockEntity(pos) instanceof RitualAssemblerBlockEntity blockEntity) {
            linkAssembler(level, pos, blockEntity, stack, player, context.isSecondaryUseActive());
            return InteractionResult.SUCCESS;
        }

        BlockState state = level.getBlockState(pos);
        if (RitualProfiles.find(level, state).isEmpty()) {
            return InteractionResult.PASS;
        }

        stack.set(ModDataComponents.LINKED_POS.get(), pos.immutable());
        sendMessage(player, Component.translatable("message.refinedrituals.core_selected", state.getBlock().getName()));
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getLevel() instanceof ServerLevel level) {
            BlockState state = level.getBlockState(context.getClickedPos());
            String message = RitualProfiles.isDisabledCore(level, state) ? "message.refinedrituals.disabled_core" : "message.refinedrituals.not_a_core";
            sendMessage(context.getPlayer(), Component.translatable(message, state.getBlock().getName()));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        BlockPos corePos = stack.get(ModDataComponents.LINKED_POS.get());
        if (corePos == null) {
            tooltipComponents.accept(Component.translatable("item.refinedrituals.ritual_linker.empty").withStyle(ChatFormatting.GRAY));
        } else {
            tooltipComponents.accept(Component.translatable("item.refinedrituals.ritual_linker.selected", corePos.getX(), corePos.getY(), corePos.getZ()).withStyle(ChatFormatting.AQUA));
        }
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return Optional.of(new HelpTooltipComponent(Component.translatable("item.refinedrituals.ritual_linker.help")));
    }

    private void linkAssembler(ServerLevel level, BlockPos pos, RitualAssemblerBlockEntity blockEntity, ItemStack stack, @Nullable Player player, boolean isSneaking) {
        BlockPos corePos = stack.get(ModDataComponents.LINKED_POS.get());
        if (corePos == null) {
            if (isSneaking) {
                blockEntity.setLinkedCore(null);
                sendMessage(player, Component.translatable("message.refinedrituals.unlinked"));
            } else {
                sendMessage(player, Component.translatable("message.refinedrituals.select_core_first"));
            }
            return;
        }

        int maxDistance = ServerConfig.CONFIG.maxLinkDistance.get();
        if (corePos.distSqr(pos) > (double) maxDistance * maxDistance) {
            sendMessage(player, Component.translatable("message.refinedrituals.too_far", maxDistance));
            return;
        }

        blockEntity.setLinkedCore(corePos);
        stack.remove(ModDataComponents.LINKED_POS.get());
        sendMessage(player, Component.translatable("message.refinedrituals.link_done", level.getBlockState(corePos).getBlock().getName()));
    }

    private static void sendMessage(@Nullable Player player, Component message) {
        if (player != null) {
            player.sendOverlayMessage(message);
        }
    }
}
