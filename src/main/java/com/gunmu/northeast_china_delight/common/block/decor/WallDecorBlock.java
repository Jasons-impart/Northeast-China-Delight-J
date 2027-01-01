package com.gunmu.northeast_china_delight.common.block.decor;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** 模型背面贴墙，朝北时墙面位于 z = 16。 */
public class WallDecorBlock extends FacingDecorBlock {
    public WallDecorBlock(BlockBehaviour.Properties properties,
            double x0, double y0, double z0, double x1, double y1, double z1) {
        super(properties, rotatedShapes(x0, y0, z0, x1, y1, z1), true);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        return face.getAxis().isHorizontal()
                ? defaultBlockState().setValue(FACING, face)
                : super.getStateForPlacement(context);
    }
}
