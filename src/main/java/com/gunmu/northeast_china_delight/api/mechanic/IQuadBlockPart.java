package com.gunmu.northeast_china_delight.api.mechanic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** Local coordinates in a horizontal 2×2 footprint. The controller is at (0, 0). */
public interface IQuadBlockPart {
    int getColumn();

    int getRow();

    /** Offset from the controller after rotating the local north edge to face {@code facing}. */
    default BlockPos getOffset(Direction facing) {
        if (!facing.getAxis().isHorizontal()) {
            throw new IllegalArgumentException("Horizontal facing required");
        }
        return BlockPos.ZERO.relative(facing.getClockWise(), getColumn()).relative(facing.getOpposite(), getRow());
    }

    default BlockPos getControllerPos(BlockPos position, Direction facing) {
        return position.subtract(getOffset(facing));
    }
}
