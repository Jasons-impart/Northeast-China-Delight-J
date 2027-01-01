package com.gunmu.northeast_china_delight.common.worldgen;

import com.gunmu.northeast_china_delight.common.block.crop.WildWoodEarBlock;
import com.gunmu.northeast_china_delight.common.block.crop.WoodEarRules;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** 原木上方须有树叶，避免木耳长在木屋框架上。 */
public class WildWoodEarFeature extends Feature<NoneFeatureConfiguration> {
    private static final int MAX_DEPTH = 40;
    private static final int LEAF_RADIUS = 3;
    private static final int LEAF_HEIGHT = 14;

    public WildWoodEarFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    public static boolean grow(WorldGenLevel level, BlockPos logPos, RandomSource random) {
        if (!isTreeLog(level, logPos)) {
            return false;
        }
        int start = random.nextInt(4);
        for (int i = 0; i < 4; i++) {
            Direction side = Direction.from2DDataValue((start + i) & 3);
            BlockPos target = logPos.relative(side);
            if (!level.isEmptyBlock(target)) {
                continue;
            }
            BlockState ear = ModBlocks.WILD_WOOD_EAR.get().defaultBlockState()
                    .setValue(WildWoodEarBlock.FACING, side.getOpposite());
            if (ear.canSurvive(level, target)) {
                level.setBlock(target, ear, 2);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        int baseX = context.origin().getX() & ~15;
        int baseZ = context.origin().getZ() & ~15;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int placed = 0;
        for (int dx = 0; dx < 16; dx++) {
            for (int dz = 0; dz < 16; dz++) {
                int x = baseX + dx;
                int z = baseZ + dz;
                int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
                for (int y = top; y > top - MAX_DEPTH && y >= level.getMinBuildHeight(); y--) {
                    pos.set(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir() || state.is(BlockTags.LEAVES)) {
                        continue;
                    }
                    if (!state.is(BlockTags.LOGS)) {
                        break;
                    }
                    float chance = WoodEarRules.wildChance(level, pos, state);
                    if (chance > 0.0F && random.nextFloat() < chance && grow(level, pos.immutable(), random)) {
                        placed++;
                    }
                }
            }
        }
        return placed > 0;
    }

    private static boolean isTreeLog(WorldGenLevel level, BlockPos logPos) {
        for (BlockPos around : BlockPos.betweenClosed(
                logPos.offset(-LEAF_RADIUS, 1, -LEAF_RADIUS),
                logPos.offset(LEAF_RADIUS, LEAF_HEIGHT, LEAF_RADIUS))) {
            if (level.getBlockState(around).is(BlockTags.LEAVES)) {
                return true;
            }
        }
        return false;
    }
}
