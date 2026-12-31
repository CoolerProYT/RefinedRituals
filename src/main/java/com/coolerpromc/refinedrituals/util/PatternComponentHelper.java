package com.coolerpromc.refinedrituals.util;

import com.coolerpromc.refinedrituals.RefinedRituals;
import com.refinedmods.refinedstorage.api.resource.ResourceKey;
import com.refinedmods.refinedstorage.api.resource.list.MutableResourceList;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class PatternComponentHelper {
    public static final TagKey<DataComponentType<?>> IGNORED_IN_PATTERNS = TagKey.create(Registries.DATA_COMPONENT_TYPE, RefinedRituals.id("ignored_in_patterns"));

    public static boolean matches(ItemStack stack, ItemStack expectedStack) {
        if (!ItemStack.isSameItem(stack, expectedStack)) {
            return false;
        }
        return ItemStack.isSameItemSameComponents(withExpectedComponents(stack, expectedStack), expectedStack);
    }

    public static boolean matches(ItemResource resource, ItemResource expectedResource) {
        return resource.item() == expectedResource.item() && withoutIgnoredComponents(resource).equals(withoutIgnoredComponents(expectedResource));
    }

    public static boolean hasIgnoredComponents(ItemResource resource) {
        return !resource.components().isEmpty() && resource.components().entrySet().stream().anyMatch(entry -> isIgnored(entry.getKey()));
    }

    public static ItemResource withoutIgnoredComponents(ItemResource resource) {
        return hasIgnoredComponents(resource) ? new ItemResource(resource.item(), resource.components().forget(PatternComponentHelper::isIgnored)) : resource;
    }

    private static boolean isIgnored(DataComponentType<?> type) {
        return BuiltInRegistries.DATA_COMPONENT_TYPE.wrapAsHolder(type).is(IGNORED_IN_PATTERNS);
    }

    public static ResourceKey findExpectedResource(ResourceKey resource, List<MutableResourceList> expectedOutputs) {
        if (!(resource instanceof ItemResource itemResource) || expectedOutputs.stream().anyMatch(outputs -> outputs.contains(resource))) {
            return resource;
        }
        for (MutableResourceList outputs : expectedOutputs) {
            for (ResourceKey expectedResource : outputs.getAll()) {
                if (expectedResource instanceof ItemResource expectedItem && matches(itemResource, expectedItem)) {
                    return expectedResource;
                }
            }
        }
        return resource;
    }

    public static ItemStack withExpectedComponents(ItemStack stack, ItemStack expectedStack) {
        ItemStack newStack = stack.copy();
        copyIgnoredComponents(expectedStack, newStack);
        return newStack;
    }

    public static void copyIgnoredComponents(ItemStack from, ItemStack to) {
        for (Holder<DataComponentType<?>> holder : BuiltInRegistries.DATA_COMPONENT_TYPE.getTagOrEmpty(IGNORED_IN_PATTERNS)) {
            copyComponent(holder.value(), from, to);
        }
    }

    private static <T> void copyComponent(DataComponentType<T> type, ItemStack from, ItemStack to) {
        to.set(type, from.get(type));
    }
}
