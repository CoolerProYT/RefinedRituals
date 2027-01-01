package com.coolerpromc.refinedrituals.ritual;

import com.coolerpromc.refinedrituals.util.CodecHelper;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class ItemFilter {
    public static final Codec<ItemFilter> CODEC = CodecHelper.STRING_OR_LIST.xmap(ItemFilter::new, filter -> filter.entries);

    private final List<String> entries;
    private Set<Item> items;
    private List<TagKey<Item>> tags;

    public ItemFilter(List<String> entries) {
        this.entries = List.copyOf(entries);
    }

    public boolean matches(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }

        loadEntries();
        if (this.items.contains(stack.getItem())) {
            return true;
        }

        for (TagKey<Item> tag : this.tags) {
            if (stack.is(tag)) {
                return true;
            }
        }
        return false;
    }

    public ItemStack getFirstStack() {
        loadEntries();
        if (this.items.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(this.items.iterator().next());
    }

    public List<ItemStack> getDisplayStacks(int maxCount) {
        loadEntries();
        List<ItemStack> stacks = new ArrayList<>();
        for (Item item : this.items) {
            stacks.add(new ItemStack(item));
        }
        for (TagKey<Item> tag : this.tags) {
            for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(tag)) {
                stacks.add(new ItemStack(holder));
            }
        }
        return List.copyOf(stacks.subList(0, Math.min(maxCount, stacks.size())));
    }

    private void loadEntries() {
        if (this.items != null) return;

        Set<Item> loadedItems = new LinkedHashSet<>();
        List<TagKey<Item>> loadedTags = new ArrayList<>();
        for (String entry : this.entries) {
            boolean isTag = entry.startsWith("#");
            ResourceLocation id = ResourceLocation.tryParse(isTag ? entry.substring(1) : entry);
            if (id == null) continue;

            if (isTag) {
                loadedTags.add(TagKey.create(Registries.ITEM, id));
            } else {
                BuiltInRegistries.ITEM.getOptional(id).ifPresent(loadedItems::add);
            }
        }
        this.tags = List.copyOf(loadedTags);
        this.items = loadedItems;
    }
}
