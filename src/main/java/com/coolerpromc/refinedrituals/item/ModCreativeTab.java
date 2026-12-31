package com.coolerpromc.refinedrituals.item;

import com.coolerpromc.refinedrituals.RefinedRituals;
import com.coolerpromc.refinedrituals.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RefinedRituals.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> REFINED_RITUALS_TAB = CREATIVE_MODE_TABS.register("main",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(ModBlocks.RITUAL_ASSEMBLER))
                    .title(Component.translatable("creativetab.refinedrituals"))
                    .displayItems((parameters, output) -> {
                        output.accept(ModBlocks.RITUAL_ASSEMBLER);
                        output.accept(ModItems.RITUAL_LINKER);
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
