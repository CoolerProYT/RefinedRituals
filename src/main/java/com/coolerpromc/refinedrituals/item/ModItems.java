package com.coolerpromc.refinedrituals.item;

import com.coolerpromc.refinedrituals.RefinedRituals;
import com.coolerpromc.refinedrituals.block.ModBlocks;
import com.coolerpromc.refinedrituals.item.custom.RitualAssemblerItem;
import com.coolerpromc.refinedrituals.item.custom.RitualLinkerItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RefinedRituals.MODID);

    public static final DeferredItem<RitualAssemblerItem> RITUAL_ASSEMBLER = ITEMS.registerItem("ritual_assembler", properties -> new RitualAssemblerItem(ModBlocks.RITUAL_ASSEMBLER.get(), properties), () -> new Item.Properties().useBlockDescriptionPrefix());
    public static final DeferredItem<RitualLinkerItem> RITUAL_LINKER = ITEMS.registerItem("ritual_linker", RitualLinkerItem::new, () -> new Item.Properties().stacksTo(1));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
