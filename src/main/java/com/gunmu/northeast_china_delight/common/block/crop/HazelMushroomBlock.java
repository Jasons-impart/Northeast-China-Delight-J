package com.gunmu.northeast_china_delight.common.block.crop;

import com.gunmu.northeast_china_delight.common.registry.ModBlockTags;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.IPlantable;

/** 单株榛蘑在合适的基质上通过随机刻长成菌落，骨粉无效。 */
public class HazelMushroomBlock extends BushBlock implements BonemealableBlock {
    public static final int MAX_LIGHT = 13;

    protected static final VoxelShape SHAPE = Block.box(5.0, 0.0, 5.0, 11.0, 6.0, 11.0);

    public HazelMushroomBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return new ItemStack(ModItems.HAZEL_MUSHROOM.get());
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockState(pos.below()).is(ModBlockTags.RICH_SOIL_CONVERTS_TO_COLONY)
                && random.nextInt(4) == 0) {
            if (ModBlocks.HAZEL_MUSHROOM_COLONY.get().defaultBlockState().canSurvive(level, pos)) {
                level.setBlock(pos, ModBlocks.HAZEL_MUSHROOM_COLONY.get().defaultBlockState(), 2);
            }
            return;
        }
        if (level.getRawBrightness(pos, 0) >= MAX_LIGHT) {
            return;
        }
        if (random.nextInt(25) != 0) {
            return;
        }

        int nearbyQuota = 5;
        for (BlockPos around : BlockPos.betweenClosed(pos.offset(-4, -1, -4), pos.offset(4, 1, 4))) {
            if (level.getBlockState(around).is(this) && --nearbyQuota <= 0) {
                return;
            }
        }

        BlockPos target = pos.offset(random.nextInt(3) - 1,
                random.nextInt(2) - random.nextInt(2), random.nextInt(3) - 1);
        for (int attempt = 0; attempt < 4; attempt++) {
            if (level.isEmptyBlock(target) && state.canSurvive(level, target)) {
                pos = target;
            }
            target = pos.offset(random.nextInt(3) - 1, random.nextInt(2) - random.nextInt(2), random.nextInt(3) - 1);
        }

        if (level.isEmptyBlock(target) && state.canSurvive(level, target)) {
            level.setBlock(target, state, 2);
        }
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.isSolidRender(level, pos);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        if (belowState.is(BlockTags.MUSHROOM_GROW_BLOCK)) {
            return true;
        }
        return belowState.canSustainPlant(level, below, Direction.UP, (IPlantable) state.getBlock())
                || this.mayPlaceOn(belowState, level, below);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, boolean isClient) {
        return false;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return false;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
    }
}
