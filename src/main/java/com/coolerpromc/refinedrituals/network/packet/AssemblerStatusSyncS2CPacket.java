package com.coolerpromc.refinedrituals.network.packet;

import com.coolerpromc.refinedrituals.RefinedRituals;
import com.coolerpromc.refinedrituals.core.AssemblerStatus;
import com.coolerpromc.refinedrituals.screen.custom.RitualAssemblerMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record AssemblerStatusSyncS2CPacket(int containerId, AssemblerStatus status) implements CustomPacketPayload {
    public static final Type<AssemblerStatusSyncS2CPacket> TYPE = new Type<>(RefinedRituals.id("assembler_status"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AssemblerStatusSyncS2CPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            AssemblerStatusSyncS2CPacket::containerId,
            AssemblerStatus.STREAM_CODEC,
            AssemblerStatusSyncS2CPacket::status,
            AssemblerStatusSyncS2CPacket::new
    );

    public static void handle(AssemblerStatusSyncS2CPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().containerMenu instanceof RitualAssemblerMenu menu && menu.containerId == packet.containerId()) {
                menu.setStatus(packet.status());
            }
        }).exceptionally(e -> {
            context.disconnect(Component.literal(e.getMessage()));
            return null;
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
