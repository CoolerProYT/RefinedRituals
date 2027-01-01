package com.coolerpromc.refinedrituals.block.custom;

import com.coolerpromc.refinedrituals.block.entity.ModBlockEntities;
import com.coolerpromc.refinedrituals.block.entity.custom.RitualAssemblerBlockEntity;
import com.coolerpromc.refinedrituals.core.AssemblerStatus;
import com.coolerpromc.refinedrituals.screen.custom.RitualAssemblerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class RitualAssemblerBlock extends Block implements EntityBlock {
    public static final BooleanProperty WORKING = BooleanProperty.create("working");

    public RitualAssemblerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(WORKING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WORKING);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level instanceof ServerLevel serverLevel && level.getBlockEntity(pos) instanceof RitualAssemblerBlockEntity blockEntity) {
            AssemblerStatus status = blockEntity.getStatus(serverLevel);
            player.openMenu(new SimpleMenuProvider((containerId, playerInventory, menuPlayer) -> new RitualAssemblerMenu(containerId, playerInventory, pos, blockEntity, status), this.getName()), byteBuf -> {
                byteBuf.writeBlockPos(pos);
                AssemblerStatus.STREAM_CODEC.encode(byteBuf, status);
            });
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof RitualAssemblerBlockEntity blockEntity) {
            blockEntity.onBroken();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (level.getBlockEntity(pos) instanceof RitualAssemblerBlockEntity blockEntity && blockEntity.isEmitting()) {
            return 15;
        }
        return 0;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RitualAssemblerBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        if (level.isClientSide() || blockEntityType != ModBlockEntities.RITUAL_ASSEMBLER_BE.get()) {
            return null;
        }

        return (tickLevel, pos, tickState, blockEntity) -> ((RitualAssemblerBlockEntity) blockEntity).tick(tickLevel, pos, tickState);
    }
}
