package com.gunmu.northeast_china_delight.common.block.crop;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraftforge.common.ForgeHooks;

/** 复用作物生长事件包装与积雪覆雪/融雪逻辑。 */
public final class CropSupport {
    private static final int SNOW_BLOCK_LIGHT_LIMIT = 10;
    private static final int MELT_BLOCK_LIGHT_MIN = 11;

    private CropSupport() {
    }

    public static boolean isSnow(BlockState state) {
        return state.is(Blocks.SNOW) || state.is(Blocks.SNOW_BLOCK);
    }

    public static boolean isSnowyAt(LevelReader level, BlockPos pos) {
        return isSnow(level.getBlockState(pos)) || isSnow(level.getBlockState(pos.below()));
    }

    public static boolean isSnowyGround(BlockState state) {
        return isSnow(state);
    }

    public static BlockState applySnowyNeighbor(BlockState updated, Direction direction,
            BlockState neighborState, BooleanProperty snowyProperty) {
        if ((direction == Direction.UP || direction == Direction.DOWN) && isSnow(neighborState)) {
            return updated.setValue(snowyProperty, true);
        }
        return updated;
    }

    public static void handleSnowPrecipitation(BlockState state, Level level, BlockPos pos,
            Biome.Precipitation precipitation, BooleanProperty snowyProperty) {
        if (level.isClientSide) {
            return;
        }
        if (precipitation == Biome.Precipitation.SNOW
                && !state.getValue(snowyProperty)
                && level.getGameRules().getInt(GameRules.RULE_SNOW_ACCUMULATION_HEIGHT) > 0
                && level.getBrightness(LightLayer.BLOCK, pos) < SNOW_BLOCK_LIGHT_LIMIT) {
            level.setBlock(pos, state.setValue(snowyProperty, true), 2);
        } else if (precipitation == Biome.Precipitation.RAIN
                && state.getValue(snowyProperty)
                && !isSnow(level.getBlockState(pos.below()))
                && !isSnow(level.getBlockState(pos.above()))) {
            level.setBlock(pos, state.setValue(snowyProperty, false), 2);
        }
    }

    public static BlockState meltSnowIfWarm(BlockState state, ServerLevel level, BlockPos pos,
            BooleanProperty snowyProperty) {
        if (state.getValue(snowyProperty)
                && level.getBrightness(LightLayer.BLOCK, pos) > MELT_BLOCK_LIGHT_MIN
                && !isSnow(level.getBlockState(pos.below()))
                && !isSnow(level.getBlockState(pos.above()))) {
            BlockState melted = state.setValue(snowyProperty, false);
            level.setBlock(pos, melted, 2);
            return melted;
        }
        return state;
    }

    public static boolean cropGrowPre(ServerLevel level, BlockPos pos, BlockState state, boolean def) {
        return ForgeHooks.onCropsGrowPre(level, pos, state, def);
    }

    public static void cropGrowPost(ServerLevel level, BlockPos pos, BlockState state) {
        ForgeHooks.onCropsGrowPost(level, pos, state);
    }
}
