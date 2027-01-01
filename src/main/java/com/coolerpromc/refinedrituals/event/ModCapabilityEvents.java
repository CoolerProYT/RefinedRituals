package com.coolerpromc.refinedrituals.event;

import com.coolerpromc.refinedrituals.RefinedRituals;
import com.coolerpromc.refinedrituals.block.entity.ModBlockEntities;
import com.refinedmods.refinedstorage.neoforge.api.RefinedStorageNeoForgeApi;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@EventBusSubscriber(modid = RefinedRituals.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ModCapabilityEvents {
    @SubscribeEvent
    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(RefinedStorageNeoForgeApi.INSTANCE.getNetworkNodeContainerProviderCapability(), ModBlockEntities.RITUAL_ASSEMBLER_BE.get(), (blockEntity, direction) -> blockEntity.getContainerProvider());
    }
}
