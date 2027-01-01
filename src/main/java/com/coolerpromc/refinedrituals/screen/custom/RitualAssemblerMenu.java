package com.coolerpromc.refinedrituals.screen.custom;

import com.coolerpromc.refinedrituals.block.ModBlocks;
import com.coolerpromc.refinedrituals.block.entity.custom.RitualAssemblerBlockEntity;
import com.coolerpromc.refinedrituals.core.AssemblerStatus;
import com.coolerpromc.refinedrituals.network.packet.AssemblerStatusSyncS2CPacket;
import com.coolerpromc.refinedrituals.screen.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

public class RitualAssemblerMenu extends AbstractContainerMenu {
    public static final int CANCEL_BUTTON_ID = 0;
    public static final int CLEAR_LINK_BUTTON_ID = 1;
    private static final int SYNC_INTERVAL = 5;

    private final Player player;
    private final BlockPos pos;
    private final @Nullable RitualAssemblerBlockEntity blockEntity;
    private AssemblerStatus status;
    private int syncTicks = 0;

    public RitualAssemblerMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf byteBuf) {
        this(containerId, playerInventory, byteBuf.readBlockPos(), null, AssemblerStatus.STREAM_CODEC.decode(byteBuf));
    }

    public RitualAssemblerMenu(int containerId, Inventory playerInventory, BlockPos pos, @Nullable RitualAssemblerBlockEntity blockEntity, AssemblerStatus status) {
        super(ModMenuTypes.RITUAL_ASSEMBLER.get(), containerId);
        this.player = playerInventory.player;
        this.pos = pos;
        this.blockEntity = blockEntity;
        this.status = status;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (this.blockEntity != null && this.player instanceof ServerPlayer serverPlayer) {
            this.syncTicks++;
            if (this.syncTicks >= SYNC_INTERVAL) {
                this.syncTicks = 0;
                this.status = this.blockEntity.getStatus(serverPlayer.serverLevel());
                PacketDistributor.sendToPlayer(serverPlayer, new AssemblerStatusSyncS2CPacket(this.containerId, this.status));
            }
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (this.blockEntity == null) {
            return false;
        }

        if (id == CANCEL_BUTTON_ID) {
            this.blockEntity.cancelJob();
        } else if (id == CLEAR_LINK_BUTTON_ID) {
            this.blockEntity.setLinkedCore(null);
        } else {
            return false;
        }

        this.syncTicks = SYNC_INTERVAL;
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(player.level(), this.pos), player, ModBlocks.RITUAL_ASSEMBLER.get());
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public AssemblerStatus getStatus() {
        return this.status;
    }

    public void setStatus(AssemblerStatus status) {
        this.status = status;
    }
}
