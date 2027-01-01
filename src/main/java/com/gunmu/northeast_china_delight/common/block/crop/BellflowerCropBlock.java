package com.gunmu.northeast_china_delight.common.block.crop;

import com.gunmu.northeast_china_delight.common.registry.ModBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import vectorwing.farmersdelight.common.registry.ModBlocks;

import java.util.function.Supplier;

public class BellflowerCropBlock extends DdCropBlock {
    public BellflowerCropBlock(BlockBehaviour.Properties properties, Supplier<? extends ItemLike> seed) {
        super(properties, seed);
    }

    /** 种子只能点在普通耕地或沃土耕地上；野生生成直接写方块，不经过这个判断。 */
    public static boolean isPlayerPlantableGround(BlockState state) {
        return state.is(Blocks.FARMLAND) || state.is(ModBlocks.RICH_SOIL_FARMLAND.get());
    }

    /** 生成时区块光照尚未就绪，野生桔梗只校验扎根方块。 */
    public static boolean canWildSurvive(BlockGetter level, BlockPos plantPos) {
        return level.getBlockState(plantPos.below()).is(ModBlockTags.BELLFLOWER_PLANTABLE_ON);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(ModBlockTags.BELLFLOWER_PLANTABLE_ON);
    }
}
