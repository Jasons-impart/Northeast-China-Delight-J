package com.gunmu.northeast_china_delight.common.block.station;

import com.gunmu.northeast_china_delight.common.blockentity.WoodenMortarBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class WoodenMortarBlock extends StationBlock {
    public WoodenMortarBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state,
            BlockGetter level, BlockPos pos, CollisionContext context) {
        return box(2, 0, 2, 14, 10, 14);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WoodenMortarBlockEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        return level.getBlockEntity(pos) instanceof WoodenMortarBlockEntity be && be.use(player, hand)
                ? InteractionResult.CONSUME : InteractionResult.PASS;
    }
}
