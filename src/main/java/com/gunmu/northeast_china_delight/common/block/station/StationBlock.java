package com.gunmu.northeast_china_delight.common.block.station;

import com.gunmu.northeast_china_delight.common.blockentity.base.AbstractStationBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

abstract class StationBlock extends BaseEntityBlock {
    StationBlock(Properties properties) {
        super(properties);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!level.isClientSide && !next.is(this)
                && level.getBlockEntity(pos) instanceof AbstractStationBlockEntity be) {
            be.dropContents();
        }
        super.onRemove(state, level, pos, next, moving);
    }
}
