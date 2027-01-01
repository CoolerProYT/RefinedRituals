package com.coolerpromc.refinedrituals.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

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

    public static @Nullable IItemHandler getHandler(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos)) {
            return null;
        }

        IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null);
        if (handler != null) {
            return handler;
        }

        handler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.UP);
        if (handler != null) {
            return handler;
        }

        for (Direction direction : Direction.values()) {
            handler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, direction);
            if (handler != null) {
                return handler;
            }
        }
        return null;
    }

    public static int insert(IItemHandler handler, int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return 0;
        }

        ItemStack remainder = slot >= 0 && slot < handler.getSlots() ? handler.insertItem(slot, stack.copy(), simulate) : ItemHandlerHelper.insertItem(handler, stack.copy(), simulate);
        return stack.getCount() - remainder.getCount();
    }

    public static List<ItemStack> extract(IItemHandler handler, Predicate<ItemStack> filter, int maxAmount) {
        List<ItemStack> extractedStacks = new ArrayList<>();
        int remaining = maxAmount;
        for (int slot = 0; slot < handler.getSlots() && remaining > 0; slot++) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (stack.isEmpty() || !filter.test(stack.copyWithCount(1))) continue;

            int slotAmount = Math.min(stack.getCount(), remaining);
            while (slotAmount > 0) {
                ItemStack extractedStack = handler.extractItem(slot, slotAmount, false);
                if (extractedStack.isEmpty()) break;

                slotAmount -= extractedStack.getCount();
                remaining -= extractedStack.getCount();
                extractedStacks.add(extractedStack);
            }
        }
        return extractedStacks;
    }

    public static List<ItemStack> extractAll(IItemHandler handler) {
        return extract(handler, stack -> true, Integer.MAX_VALUE);
    }

    public static boolean isEmpty(IItemHandler handler) {
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            if (!handler.getStackInSlot(slot).isEmpty()) {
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
