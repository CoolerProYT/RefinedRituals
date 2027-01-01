package com.coolerpromc.refinedrituals;

import com.coolerpromc.refinedrituals.block.ModBlocks;
import com.coolerpromc.refinedrituals.block.entity.ModBlockEntities;
import com.coolerpromc.refinedrituals.config.ServerConfig;
import com.coolerpromc.refinedrituals.datacomponent.ModDataComponents;
import com.coolerpromc.refinedrituals.item.ModCreativeTab;
import com.coolerpromc.refinedrituals.item.ModItems;
import com.coolerpromc.refinedrituals.screen.ModMenuTypes;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(RefinedRituals.MODID)
public class RefinedRituals {
    public static final String MODID = "refinedrituals";
    public static final Logger LOGGER = LogUtils.getLogger();

    public RefinedRituals(IEventBus modEventBus, ModContainer modContainer) {
        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModCreativeTab.register(modEventBus);
        ModDataComponents.register(modEventBus);
        ModMenuTypes.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.SERVER, ServerConfig.CONFIG_SPEC);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
