package com.gunmu.northeast_china_delight.gametest;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.loot.NortheastFishingLootModifier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(NortheastChinaDelight.MODID)
@PrefixGameTestTemplate(false)
public final class CompatibilityGameTests {
    @GameTest(template = "empty")
    public static void fishingChecksFarEdgesAndLoadedChunks(GameTestHelper helper) {
        var surface = new BlockPos(-1, 64, 15);
        class Sea implements BlockGetter {
            BlockPos obstacle = surface.east(151);
            BlockState material = Blocks.STONE.defaultBlockState();

            @Override
            public BlockState getBlockState(BlockPos pos) {
                return pos.equals(obstacle) ? material : Blocks.WATER.defaultBlockState();
            }

            @Override
            public FluidState getFluidState(BlockPos pos) {
                return getBlockState(pos).getFluidState();
            }

            @Override
            public BlockEntity getBlockEntity(BlockPos pos) {
                return null;
            }

            @Override
            public int getMinBuildHeight() {
                return 0;
            }

            @Override
            public int getHeight() {
                return 256;
            }
        }
        var sea = new Sea();
        NortheastFishingLootModifier.LoadedChunks loaded = (x, z) -> sea;
        helper.assertTrue(NortheastFishingLootModifier.isOpenWater(surface, loaded), "第 151 格不影响水域");
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            sea.obstacle = surface.relative(direction, 150);
            helper.assertTrue(!NortheastFishingLootModifier.isOpenWater(surface, loaded), "四向均需连续 150 格");
        }
        sea.material = Blocks.ICE.defaultBlockState();
        helper.assertTrue(NortheastFishingLootModifier.isOpenWater(surface, loaded), "水面允许结冰");
        sea.obstacle = surface.below(20);
        helper.assertTrue(!NortheastFishingLootModifier.isOpenWater(surface, loaded), "第 20 格深度必须是水");
        sea.obstacle = surface.below(21);
        helper.assertTrue(NortheastFishingLootModifier.isOpenWater(surface, loaded), "第 21 格不影响深度");
        helper.assertTrue(!NortheastFishingLootModifier.isOpenWater(surface, (x, z) -> x == -10 ? null : sea),
                "跨入未加载的负坐标区块时应停止");
        helper.succeed();
    }
}
