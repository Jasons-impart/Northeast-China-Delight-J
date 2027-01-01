package com.gunmu.northeast_china_delight.common.block.bed;

import com.gunmu.northeast_china_delight.common.block.decor.FacingDecorBlock;
import net.minecraft.world.level.block.Block;

public final class FoldedQuiltBlock extends FacingDecorBlock {
    public FoldedQuiltBlock(Properties properties) {
        super(properties, Block.box(1, 0, 1, 15, 7, 15), false);
    }
}
