package com.coolerpromc.refinedrituals.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;

public class ItemHelper {
    private static final Codec<ItemStack> STACK_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemStack.OPTIONAL_CODEC.fieldOf("item").forGetter(stack -> stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1)),
            Codec.INT.fieldOf("count").forGetter(ItemStack::getCount)
    ).apply(instance, (stack, count) -> stack.isEmpty() || count <= 0 ? ItemStack.EMPTY : stack.copyWithCount(count)));

    public static final Codec<List<ItemStack>> STACKS_CODEC = STACK_CODEC.listOf();

    public static @Nullable ResourceHandler<ItemResource> getHandler(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos)) {
            return null;
        }

        ResourceHandler<ItemResource> handler = level.getCapability(Capabilities.Item.BLOCK, pos, null);
        if (handler != null) {
            return handler;
        }

        handler = level.getCapability(Capabilities.Item.BLOCK, pos, Direction.UP);
        if (handler != null) {
            return handler;
        }

        for (Direction direction : Direction.values()) {
            handler = level.getCapability(Capabilities.Item.BLOCK, pos, direction);
            if (handler != null) {
                return handler;
            }
        }
        return null;
    }

    public static int insert(ResourceHandler<ItemResource> handler, int slot, ItemStack stack, TransactionContext transaction) {
        if (stack.isEmpty()) {
            return 0;
        }

        ItemResource resource = ItemResource.of(stack);
        if (slot >= 0 && slot < handler.size()) {
            return handler.insert(slot, resource, stack.getCount(), transaction);
        }
        return handler.insert(resource, stack.getCount(), transaction);
    }

    public static List<ItemStack> extract(ResourceHandler<ItemResource> handler, Predicate<ItemStack> filter, int maxAmount) {
        List<ItemStack> extractedStacks = new ArrayList<>();
        int remaining = maxAmount;
        try (Transaction transaction = Transaction.openRoot()) {
            for (int slot = 0; slot < handler.size() && remaining > 0; slot++) {
                ItemResource resource = handler.getResource(slot);
                int amount = handler.getAmountAsInt(slot);
                if (resource.isEmpty() || amount <= 0 || !filter.test(resource.toStack(1))) continue;

                int extracted = handler.extract(slot, resource, Math.min(amount, remaining), transaction);
                if (extracted > 0) {
                    extractedStacks.add(resource.toStack(extracted));
                    remaining -= extracted;
                }
            }
            transaction.commit();
        }
        return extractedStacks;
    }

    public static List<ItemStack> extractAll(ResourceHandler<ItemResource> handler) {
        return extract(handler, stack -> true, Integer.MAX_VALUE);
    }

    public static boolean isEmpty(ResourceHandler<ItemResource> handler) {
        for (int slot = 0; slot < handler.size(); slot++) {
            if (!handler.getResource(slot).isEmpty() && handler.getAmountAsInt(slot) > 0) {
                return false;
            }
        }
        return true;
    }

    public static void addStack(List<ItemStack> stacks, ItemStack stack) {
        if (stack.isEmpty()) return;

        for (ItemStack existingStack : stacks) {
            if (ItemStack.isSameItemSameComponents(existingStack, stack)) {
                existingStack.grow(stack.getCount());
                return;
            }
        }
        stacks.add(stack.copy());
    }

    public static void addStacks(List<ItemStack> stacks, List<ItemStack> stacksToAdd) {
        for (ItemStack stack : stacksToAdd) {
            addStack(stacks, stack);
        }
    }

    public static ItemStack takeOne(List<ItemStack> stacks, Predicate<ItemStack> filter) {
        Iterator<ItemStack> iterator = stacks.iterator();
        while (iterator.hasNext()) {
            ItemStack stack = iterator.next();
            if (!stack.isEmpty() && filter.test(stack)) {
                ItemStack takenStack = stack.split(1);
                if (stack.isEmpty()) {
                    iterator.remove();
                }
                return takenStack;
            }
        }
        return ItemStack.EMPTY;
    }

    public static List<ItemStack> copyStacks(List<ItemStack> stacks) {
        return stacks.stream().filter(stack -> !stack.isEmpty()).map(ItemStack::copy).toList();
    }
}
