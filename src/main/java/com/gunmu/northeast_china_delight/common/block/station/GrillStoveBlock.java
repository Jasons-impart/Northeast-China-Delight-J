package com.gunmu.northeast_china_delight.common.block.station;

import com.gunmu.northeast_china_delight.common.blockentity.GrillStoveBlockEntity;
import com.gunmu.northeast_china_delight.common.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class GrillStoveBlock extends StationBlock {
    public GrillStoveBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GrillStoveBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,
            BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.GRILL_STOVE.get(),
                (world, pos, block, entity) -> entity.tick());
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        var local = hit.getLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
        int index = (local.x >= 0.5 ? 1 : 0) + (local.z >= 0.5 ? 2 : 0);
        return level.getBlockEntity(pos) instanceof GrillStoveBlockEntity be
                && be.use(player, hand, index)
                ? InteractionResult.CONSUME : InteractionResult.FAIL;
    }
}
