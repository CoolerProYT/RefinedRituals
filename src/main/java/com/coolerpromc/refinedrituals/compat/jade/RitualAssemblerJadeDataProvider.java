package com.coolerpromc.refinedrituals.compat.jade;

import com.coolerpromc.refinedrituals.RefinedRituals;
import com.coolerpromc.refinedrituals.block.entity.custom.RitualAssemblerBlockEntity;
import com.coolerpromc.refinedrituals.core.AssemblerStatus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.StreamServerDataProvider;

public enum RitualAssemblerJadeDataProvider implements StreamServerDataProvider<BlockAccessor, AssemblerStatus> {
    INSTANCE;

    static final ResourceLocation UID = RefinedRituals.id("ritual_assembler");

    @Override
    public @Nullable AssemblerStatus streamData(BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof RitualAssemblerBlockEntity blockEntity && accessor.getLevel() instanceof ServerLevel level) {
            return blockEntity.getStatus(level);
        }
        return null;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, AssemblerStatus> streamCodec() {
        return AssemblerStatus.STREAM_CODEC;
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
