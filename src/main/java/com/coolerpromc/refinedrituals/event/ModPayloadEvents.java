package com.coolerpromc.refinedrituals.event;

import com.coolerpromc.refinedrituals.RefinedRituals;
import com.coolerpromc.refinedrituals.network.packet.AssemblerStatusSyncS2CPacket;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = RefinedRituals.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ModPayloadEvents {
    @SubscribeEvent
    public static void onRegisterPayloadHandlers(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");

        registrar.playToClient(AssemblerStatusSyncS2CPacket.TYPE, AssemblerStatusSyncS2CPacket.STREAM_CODEC, AssemblerStatusSyncS2CPacket::handle);
    }
}
