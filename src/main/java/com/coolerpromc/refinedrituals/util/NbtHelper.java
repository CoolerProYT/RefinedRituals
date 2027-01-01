package com.coolerpromc.refinedrituals.util;

import com.coolerpromc.refinedrituals.RefinedRituals;
import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;

import java.util.Optional;

public class NbtHelper {
    public static <T> void store(CompoundTag tag, HolderLookup.Provider registries, String key, Codec<T> codec, T value) {
        codec.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), value)
                .resultOrPartial(error -> RefinedRituals.LOGGER.error("Failed to save {}: {}", key, error))
                .ifPresent(encodedTag -> tag.put(key, encodedTag));
    }

    public static <T> Optional<T> read(CompoundTag tag, HolderLookup.Provider registries, String key, Codec<T> codec) {
        if (!tag.contains(key)) {
            return Optional.empty();
        }
        return codec.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.get(key))
                .resultOrPartial(error -> RefinedRituals.LOGGER.error("Failed to load {}: {}", key, error));
    }
}
