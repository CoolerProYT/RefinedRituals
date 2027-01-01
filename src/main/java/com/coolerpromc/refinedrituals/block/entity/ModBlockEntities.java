package com.coolerpromc.refinedrituals.block.entity;

import com.coolerpromc.refinedrituals.RefinedRituals;
import com.coolerpromc.refinedrituals.block.ModBlocks;
import com.coolerpromc.refinedrituals.block.entity.custom.RitualAssemblerBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RefinedRituals.MODID);

    public static final Supplier<BlockEntityType<RitualAssemblerBlockEntity>> RITUAL_ASSEMBLER_BE = BLOCK_ENTITIES.register("ritual_assembler",
            () -> BlockEntityType.Builder.of(RitualAssemblerBlockEntity::new, ModBlocks.RITUAL_ASSEMBLER.get()).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
