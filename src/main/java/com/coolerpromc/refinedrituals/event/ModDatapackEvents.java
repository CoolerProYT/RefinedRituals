package com.coolerpromc.refinedrituals.event;

import com.coolerpromc.refinedrituals.RefinedRituals;
import com.coolerpromc.refinedrituals.registry.ModRegistries;
import com.coolerpromc.refinedrituals.ritual.RitualProfile;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.DataPackRegistryEvent;

@EventBusSubscriber(modid = RefinedRituals.MODID, bus = EventBusSubscriber.Bus.MOD)
public class ModDatapackEvents {
    @SubscribeEvent
    public static void onNewDatapackRegistry(DataPackRegistryEvent.NewRegistry event) {
        event.dataPackRegistry(ModRegistries.RITUAL_PROFILE_KEY, RitualProfile.CODEC);
    }
}
