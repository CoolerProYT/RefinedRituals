package com.coolerpromc.refinedrituals.block;

import com.coolerpromc.refinedrituals.RefinedRituals;
import com.coolerpromc.refinedrituals.block.custom.RitualAssemblerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(RefinedRituals.MODID);

    public static final DeferredBlock<RitualAssemblerBlock> RITUAL_ASSEMBLER = BLOCKS.registerBlock("ritual_assembler", RitualAssemblerBlock::new, () -> BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(2.2F, 11.0F)
            .lightLevel(state -> state.getValue(RitualAssemblerBlock.WORKING) ? 7 : 0)
            .sound(SoundType.METAL));

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
