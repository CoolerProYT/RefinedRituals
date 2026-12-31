package com.coolerpromc.refinedrituals.core;

import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.common.support.resource.ResourceCodecs;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public record AssemblerStatus(State state, Optional<BlockPos> corePos, Component coreName, ItemStack coreStack, boolean linked, int elapsedTicks, int timeout, List<ResourceAmount> inputs, List<ResourceAmount> outputs, List<ItemStack> neededItems) {
    private static final int MAX_ITEM_NAMES = 2;
    private static final StreamCodec<RegistryFriendlyByteBuf, Optional<BlockPos>> OPTIONAL_POS_STREAM_CODEC = ByteBufCodecs.optional(BlockPos.STREAM_CODEC.cast());
    private static final StreamCodec<RegistryFriendlyByteBuf, List<ResourceAmount>> RESOURCES_STREAM_CODEC = ResourceCodecs.AMOUNT_STREAM_CODEC.apply(ByteBufCodecs.list());

    public static final StreamCodec<RegistryFriendlyByteBuf, AssemblerStatus> STREAM_CODEC = StreamCodec.of(AssemblerStatus::encode, AssemblerStatus::decode);

    private static void encode(RegistryFriendlyByteBuf byteBuf, AssemblerStatus status) {
        byteBuf.writeEnum(status.state);
        OPTIONAL_POS_STREAM_CODEC.encode(byteBuf, status.corePos);
        ComponentSerialization.STREAM_CODEC.encode(byteBuf, status.coreName);
        ItemStack.OPTIONAL_STREAM_CODEC.encode(byteBuf, status.coreStack);
        byteBuf.writeBoolean(status.linked);
        byteBuf.writeVarInt(status.elapsedTicks);
        byteBuf.writeVarInt(status.timeout);
        RESOURCES_STREAM_CODEC.encode(byteBuf, status.inputs);
        RESOURCES_STREAM_CODEC.encode(byteBuf, status.outputs);
        ItemStack.OPTIONAL_LIST_STREAM_CODEC.encode(byteBuf, status.neededItems);
    }

    private static AssemblerStatus decode(RegistryFriendlyByteBuf byteBuf) {
        return new AssemblerStatus(
                byteBuf.readEnum(State.class),
                OPTIONAL_POS_STREAM_CODEC.decode(byteBuf),
                ComponentSerialization.STREAM_CODEC.decode(byteBuf),
                ItemStack.OPTIONAL_STREAM_CODEC.decode(byteBuf),
                byteBuf.readBoolean(),
                byteBuf.readVarInt(),
                byteBuf.readVarInt(),
                RESOURCES_STREAM_CODEC.decode(byteBuf),
                RESOURCES_STREAM_CODEC.decode(byteBuf),
                ItemStack.OPTIONAL_LIST_STREAM_CODEC.decode(byteBuf)
        );
    }

    public boolean isCrafting() {
        return this.state == State.WORKING || this.state == State.NEEDS_ITEM || this.state == State.NEEDS_PICKAXE || this.state == State.NO_POWER || this.state == State.NEEDS_ESSENCE;
    }

    public Component getStateText() {
        return Component.translatable("gui.refinedrituals.state." + this.state.name().toLowerCase(Locale.ROOT), getNeededItemsText());
    }

    private Component getNeededItemsText() {
        if (this.state == State.NEEDS_ESSENCE) {
            return ComponentUtils.formatList(this.neededItems, Component.literal(", "), ItemStack::getHoverName);
        }
        if (this.neededItems.size() > MAX_ITEM_NAMES) {
            return Component.translatable("gui.refinedrituals.similar_items", this.neededItems.getFirst().getHoverName());
        }
        return ComponentUtils.formatList(this.neededItems, Component.literal(" / "), ItemStack::getHoverName);
    }

    public Component getLinkText() {
        return Component.translatable(this.linked ? "gui.refinedrituals.linked" : "gui.refinedrituals.detected");
    }

    public static String formatTicks(int ticks) {
        int seconds = ticks / 20;
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    public enum State {
        NO_CORE,
        INVALID_CORE,
        DISABLED_CORE,
        IDLE,
        PATTERN_REFUSED,
        WORKING,
        NEEDS_ITEM,
        NEEDS_PICKAXE,
        NO_POWER,
        NEEDS_ESSENCE,
        RECOVERING,
        RETURNING
    }
}
