package com.coolerpromc.refinedrituals;

import com.coolerpromc.refinedrituals.screen.ModMenuTypes;
import com.coolerpromc.refinedrituals.screen.custom.RitualAssemblerScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = RefinedRituals.MODID, value = Dist.CLIENT)
public class RefinedRitualsClient {
    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.RITUAL_ASSEMBLER.get(), RitualAssemblerScreen::new);
    }
}
