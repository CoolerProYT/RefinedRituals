package com.coolerpromc.refinedrituals.util;

import com.refinedmods.refinedstorage.api.autocrafting.Ingredient;
import com.refinedmods.refinedstorage.api.autocrafting.PatternRepository;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.api.resource.ResourceKey;
import com.refinedmods.refinedstorage.api.storage.root.RootStorage;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ResourceVariants {
    private static final ThreadLocal<ResourceVariants> CURRENT = new ThreadLocal<>();

    private final RootStorage storage;
    private final Set<ResourceKey> patternOutputs;
    private final Map<Item, Set<ItemResource>> variants = new HashMap<>();

    private ResourceVariants(RootStorage storage, PatternRepository patternRepository) {
        this.storage = storage;
        this.patternOutputs = patternRepository.getOutputs();
        for (ResourceAmount resourceAmount : storage.getAll()) {
            addVariant(resourceAmount.resource());
        }
        this.patternOutputs.forEach(this::addVariant);
    }

    public static void begin(RootStorage storage, PatternRepository patternRepository) {
        CURRENT.set(new ResourceVariants(storage, patternRepository));
    }

    public static void end() {
        CURRENT.remove();
    }

    public static List<Ingredient> addVariants(List<Ingredient> ingredients) {
        ResourceVariants current = CURRENT.get();
        return current == null ? ingredients : ingredients.stream().map(current::addVariants).toList();
    }

    private void addVariant(ResourceKey resource) {
        if (resource instanceof ItemResource itemResource && PatternComponentHelper.hasIgnoredComponents(itemResource)) {
            this.variants.computeIfAbsent(itemResource.item(), item -> new LinkedHashSet<>()).add(itemResource);
        }
    }

    private Ingredient addVariants(Ingredient ingredient) {
        Set<ResourceKey> inputs = new LinkedHashSet<>(ingredient.inputs());
        for (ResourceKey input : ingredient.inputs()) {
            if (!(input instanceof ItemResource itemResource)) continue;

            if (PatternComponentHelper.hasIgnoredComponents(itemResource)) {
                ItemResource plainResource = PatternComponentHelper.withoutIgnoredComponents(itemResource);
                if (this.storage.contains(plainResource) || this.patternOutputs.contains(plainResource)) {
                    inputs.add(plainResource);
                }
            }
            for (ItemResource variant : this.variants.getOrDefault(itemResource.item(), Set.of())) {
                if (PatternComponentHelper.matches(variant, itemResource)) {
                    inputs.add(variant);
                }
            }
        }
        return inputs.size() == ingredient.inputs().size() ? ingredient : new Ingredient(ingredient.amount(), new ArrayList<>(inputs));
    }
}
