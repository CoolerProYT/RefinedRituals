package com.coolerpromc.refinedrituals.ritual;

import com.coolerpromc.refinedrituals.util.CodecHelper;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BlockFilter {
    private static final Codec<BlockFilter> FULL_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            CodecHelper.STRING_OR_LIST.fieldOf("blocks").forGetter(filter -> filter.entries),
            Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("state", Map.of()).forGetter(filter -> filter.stateProperties)
    ).apply(instance, BlockFilter::new));

    public static final Codec<BlockFilter> CODEC = Codec.either(CodecHelper.STRING_OR_LIST, FULL_CODEC).xmap(
            either -> either.map(entries -> new BlockFilter(entries, Map.of()), filter -> filter),
            filter -> filter.stateProperties.isEmpty() ? Either.left(filter.entries) : Either.right(filter)
    );

    private final List<String> entries;
    private final Map<String, String> stateProperties;
    private Set<Block> blocks;
    private List<TagKey<Block>> tags;

    public BlockFilter(List<String> entries, Map<String, String> stateProperties) {
        this.entries = List.copyOf(entries);
        this.stateProperties = Map.copyOf(stateProperties);
    }

    public boolean matches(BlockState state) {
        return matchesBlock(state) && matchesProperties(state, this.stateProperties);
    }

    public boolean matchesBlock(BlockState state) {
        loadEntries();
        if (this.blocks.contains(state.getBlock())) {
            return true;
        }

        for (TagKey<Block> tag : this.tags) {
            if (state.is(tag)) {
                return true;
            }
        }
        return false;
    }

    private void loadEntries() {
        if (this.blocks != null) return;

        Set<Block> loadedBlocks = new HashSet<>();
        List<TagKey<Block>> loadedTags = new ArrayList<>();
        for (String entry : this.entries) {
            boolean isTag = entry.startsWith("#");
            ResourceLocation id = ResourceLocation.tryParse(isTag ? entry.substring(1) : entry);
            if (id == null) continue;

            if (isTag) {
                loadedTags.add(TagKey.create(Registries.BLOCK, id));
            } else {
                BuiltInRegistries.BLOCK.getOptional(id).ifPresent(loadedBlocks::add);
            }
        }
        this.tags = List.copyOf(loadedTags);
        this.blocks = Set.copyOf(loadedBlocks);
    }

    public static boolean matchesProperties(BlockState state, Map<String, String> stateProperties) {
        for (Map.Entry<String, String> entry : stateProperties.entrySet()) {
            Property<?> property = state.getBlock().getStateDefinition().getProperty(entry.getKey());
            if (property == null || !getValueName(state, property).equals(entry.getValue())) {
                return false;
            }
        }
        return true;
    }

    private static <T extends Comparable<T>> String getValueName(BlockState state, Property<T> property) {
        return property.getName(state.getValue(property));
    }
}
