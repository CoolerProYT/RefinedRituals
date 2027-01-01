package com.coolerpromc.refinedrituals.util;

import com.coolerpromc.refinedrituals.ritual.RitualProfile;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

public class FakePlayerHelper {
    private static final GameProfile PROFILE = new GameProfile(UUID.nameUUIDFromBytes("refinedrituals:ritual_assembler".getBytes()), "[RefinedRituals]");

    private static final int MAX_TAKEN_ITEMS = 16;

    public static FakePlayer getFakePlayer(ServerLevel level) {
        FakePlayer fakePlayer = FakePlayerFactory.get(level, PROFILE);
        fakePlayer.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        return fakePlayer;
    }

    public static ItemStack useItemOn(ServerLevel level, BlockPos pos, ItemStack stack, RitualProfile.Click click) {
        return useItemOn(level, pos, stack, click, false);
    }

    public static ItemStack useItemOn(ServerLevel level, BlockPos pos, ItemStack stack, RitualProfile.Click click, boolean sneak) {
        FakePlayer fakePlayer = getFakePlayer(level);
        Vec3 center = Vec3.atCenterOf(pos);
        InteractionHand hand = InteractionHand.MAIN_HAND;
        BlockHitResult hitResult = new BlockHitResult(center.add(0, 0.5, 0), Direction.UP, pos, false);

        fakePlayer.setPos(center.x, center.y + 1.0, center.z);
        fakePlayer.setItemInHand(hand, stack);
        fakePlayer.setShiftKeyDown(sneak);
        try {
            switch (click) {
                case ITEM -> stack.useOn(new UseOnContext(fakePlayer, hand, hitResult));
                case BLOCK -> {
                    BlockState state = level.getBlockState(pos);
                    ItemInteractionResult result = state.useItemOn(stack, level, fakePlayer, hand, hitResult);
                    if (result == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) {
                        state.useWithoutItem(level, fakePlayer, hitResult);
                    }
                }
                case PLACE -> level.getBlockState(pos).useItemOn(stack, level, fakePlayer, hand, hitResult);
                case FULL -> fakePlayer.gameMode.useItemOn(fakePlayer, level, stack, hand, hitResult);
            }
            return fakePlayer.getItemInHand(hand).copy();
        } finally {
            fakePlayer.setItemInHand(hand, ItemStack.EMPTY);
            fakePlayer.setShiftKeyDown(false);
        }
    }

    public static boolean placeItem(ServerLevel level, BlockPos pos, ItemStack stack) {
        return useItemOn(level, pos, stack.copyWithCount(1), RitualProfile.Click.PLACE).isEmpty();
    }

    public static List<ItemStack> takeItems(ServerLevel level, BlockPos pos) {
        List<ItemStack> stacks = new ArrayList<>();
        AABB area = new AABB(pos).inflate(1);
        for (int i = 0; i < MAX_TAKEN_ITEMS; i++) {
            List<ItemEntity> existingEntities = level.getEntitiesOfClass(ItemEntity.class, area);
            List<ItemStack> takenStacks = new ArrayList<>();
            ItemHelper.addStack(takenStacks, useItemOn(level, pos, ItemStack.EMPTY, RitualProfile.Click.BLOCK));

            for (ItemEntity itemEntity : level.getEntitiesOfClass(ItemEntity.class, area)) {
                if (!existingEntities.contains(itemEntity)) {
                    ItemHelper.addStack(takenStacks, itemEntity.getItem());
                    itemEntity.discard();
                }
            }

            if (takenStacks.isEmpty()) break;
            ItemHelper.addStacks(stacks, takenStacks);
        }
        return stacks;
    }

    public static boolean insertIntoMenu(ServerLevel level, BlockPos pos, int slotIndex, ItemStack stack) {
        Slot slot = getMenuSlot(level, pos, slotIndex);
        return slot != null && !slot.hasItem() && slot.safeInsert(stack.copyWithCount(1)).isEmpty();
    }

    public static ItemStack takeFromMenu(ServerLevel level, BlockPos pos, int slotIndex, Predicate<ItemStack> filter) {
        Slot slot = getMenuSlot(level, pos, slotIndex);
        if (slot == null || !slot.hasItem() || !filter.test(slot.getItem())) {
            return ItemStack.EMPTY;
        }
        return slot.safeTake(slot.getItem().getCount(), Integer.MAX_VALUE, getFakePlayer(level));
    }

    public static ItemStack getMenuItem(ServerLevel level, BlockPos pos, int slotIndex) {
        Slot slot = getMenuSlot(level, pos, slotIndex);
        return slot == null ? ItemStack.EMPTY : slot.getItem();
    }

    private static @Nullable Slot getMenuSlot(ServerLevel level, BlockPos pos, int slotIndex) {
        MenuProvider menuProvider = level.getBlockState(pos).getMenuProvider(level, pos);
        if (menuProvider == null && level.getBlockEntity(pos) instanceof MenuProvider blockEntity) {
            menuProvider = blockEntity;
        }
        if (menuProvider == null) {
            return null;
        }

        FakePlayer fakePlayer = getFakePlayer(level);
        AbstractContainerMenu menu = menuProvider.createMenu(0, fakePlayer.getInventory(), fakePlayer);
        return menu != null && menu.isValidSlotIndex(slotIndex) && slotIndex >= 0 ? menu.getSlot(slotIndex) : null;
    }
}
