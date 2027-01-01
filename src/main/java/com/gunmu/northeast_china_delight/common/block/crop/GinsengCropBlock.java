package com.gunmu.northeast_china_delight.common.block.crop;

import com.gunmu.northeast_china_delight.common.registry.ModBlockTags;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 直接破坏植株只掉参籽，收获人参需空手刨土。 */
public class GinsengCropBlock extends BushBlock implements BonemealableBlock {
    public static final int MAX_AGE = 7;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_7;
    public static final BooleanProperty SNOWY = BlockStateProperties.SNOWY;

    private static final int GROWTH_DENOMINATOR = 30;

    private static final int SNOW_RANGE = 3;

    private static final VoxelShape[] SHAPE_BY_AGE = new VoxelShape[]{
            Block.box(5.0, 0.0, 5.0, 11.0, 3.0, 11.0),
            Block.box(5.0, 0.0, 5.0, 11.0, 5.0, 11.0),
            Block.box(5.0, 0.0, 5.0, 11.0, 7.0, 11.0),
            Block.box(4.0, 0.0, 4.0, 11.0, 9.0, 11.0),
            Block.box(3.0, 0.0, 3.0, 12.0, 11.0, 12.0),
            Block.box(3.0, 0.0, 3.0, 12.0, 13.0, 12.0),
            Block.box(3.0, 0.0, 3.0, 12.0, 15.0, 12.0),
            Block.box(3.0, 0.0, 3.0, 12.0, 15.0, 12.0)
    };

    public GinsengCropBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0).setValue(SNOWY, false));
    }

    /** 覆雪外观取决于实际积雪，寒冷群系也可能没有雪。 */
    public static boolean isSnowyAt(LevelReader level, BlockPos pos) {
        return CropSupport.isSnowyAt(level, pos);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_AGE[state.getValue(AGE)];
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return new ItemStack(ModItems.GINSENG_SEEDS.get());
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        if (!this.canSurvive(this.defaultBlockState(), context.getLevel(), pos)
                || !hasSnowNearby(context.getLevel(), pos)) {
            return null;
        }
        return this.defaultBlockState().setValue(SNOWY, isSnowyAt(context.getLevel(), pos));
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        if (state.is(ModBlockTags.GINSENG_PLANTABLE_ON)) {
            return true;
        }
        return CropSupport.isSnow(state)
                && level.getBlockState(pos.below()).is(ModBlockTags.GINSENG_PLANTABLE_ON);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (!this.mayPlaceOn(level.getBlockState(pos.below()), level, pos.below())) {
            return false;
        }
        // 世界生成先放植被再落雪，因此只在玩家播种时检查附近的雪。
        return hasColdBiome(level, pos);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        // 给本次刨土的收获判定留出时间。其它失去支撑的情况由计划刻照常掉落参籽。
        if (level instanceof ServerLevel server && !state.canSurvive(level, pos)) {
            server.scheduleTick(pos, this, 1);
            return state;
        }
        BlockState updated = super.updateShape(state, direction, neighborState, level, pos, neighborPos);
        if (!updated.is(this)) {
            return updated;
        }
        return CropSupport.applySnowyNeighbor(updated, direction, neighborState, SNOWY);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    public void handlePrecipitation(BlockState state, Level level, BlockPos pos, Biome.Precipitation precipitation) {
        CropSupport.handleSnowPrecipitation(state, level, pos, precipitation, SNOWY);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isAreaLoaded(pos, 1)) {
            return;
        }
        state = CropSupport.meltSnowIfWarm(state, level, pos, SNOWY);
        if (state.getValue(AGE) >= MAX_AGE) {
            return;
        }
        if (!this.canSurvive(state, level, pos)) {
            return;
        }
        if (CropSupport.cropGrowPre(level, pos, state, random.nextInt(GROWTH_DENOMINATOR) == 0)) {
            int age = Math.min(MAX_AGE, state.getValue(AGE) + 1);
            level.setBlock(pos, state.setValue(AGE, age), 2);
            CropSupport.cropGrowPost(level, pos, state);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE, SNOWY);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, boolean isClient) {
        return state.getValue(AGE) < MAX_AGE;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(AGE, Math.min(MAX_AGE, state.getValue(AGE) + 1)), 2);
    }

    private static boolean hasColdBiome(LevelReader level, BlockPos pos) {
        // 生成时用噪声群系，避免 getBiome 加载尚未生成的邻区块。
        // ServerLevel 也实现了 WorldGenLevel，须用 WorldGenRegion 区分生成阶段。
        var biome = level instanceof WorldGenRegion
                ? level.getUncachedNoiseBiome(pos.getX() >> 2, pos.getY() >> 2, pos.getZ() >> 2)
                : level.getBiome(pos);
        return biome.value().getBaseTemperature() < 0.15F;
    }

    private static boolean hasSnowNearby(LevelReader level, BlockPos pos) {
        for (BlockPos around : BlockPos.betweenClosed(
                pos.offset(-SNOW_RANGE, -2, -SNOW_RANGE), pos.offset(SNOW_RANGE, 2, SNOW_RANGE))) {
            if (level.getBlockState(around).is(ModBlockTags.GINSENG_SNOW_NEARBY)) {
                return true;
            }
        }
        return false;
    }
}
