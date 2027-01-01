package com.gunmu.northeast_china_delight.common.block.bed;

import com.gunmu.northeast_china_delight.common.block.decor.FacingDecorBlock;
import net.minecraft.world.level.block.Block;

public final class SleepingPillowBlock extends FacingDecorBlock {
    public SleepingPillowBlock(Properties properties) {
        super(properties, Block.box(2, 0, 2, 14, 4.5, 14), false);
    }
}
