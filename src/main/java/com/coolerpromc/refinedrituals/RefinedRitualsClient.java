package com.coolerpromc.refinedrituals;

import com.coolerpromc.refinedrituals.datacomponent.ModDataComponents;
import com.coolerpromc.refinedrituals.item.ModItems;
import com.coolerpromc.refinedrituals.screen.ModMenuTypes;
import com.coolerpromc.refinedrituals.screen.custom.RitualAssemblerScreen;
import net.minecraft.client.renderer.item.ItemProperties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = RefinedRituals.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class RefinedRitualsClient {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(ModItems.RITUAL_LINKER.get(), RefinedRituals.id("selected"),
                (stack, level, entity, seed) -> stack.has(ModDataComponents.LINKED_POS.get()) ? 1.0F : 0.0F));
    }

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.RITUAL_ASSEMBLER.get(), RitualAssemblerScreen::new);
    }
}
