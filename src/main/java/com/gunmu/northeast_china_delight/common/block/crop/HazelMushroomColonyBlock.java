package com.gunmu.northeast_china_delight.common.block.crop;

import com.gunmu.northeast_china_delight.common.registry.ModBlockTags;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import vectorwing.farmersdelight.common.block.MushroomColonyBlock;

/** Retain the local substrate tag and crop growth hooks. Harvesting and bonemeal are FD's. */
public final class HazelMushroomColonyBlock extends MushroomColonyBlock {
    public HazelMushroomColonyBlock(Properties properties) {
        super(properties, () -> ModItems.HAZEL_MUSHROOM.get());
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int age = state.getValue(COLONY_AGE);
        if (age < getMaxAge() && level.getBlockState(pos.below()).is(ModBlockTags.HAZEL_MUSHROOM_COLONY_GROWABLE_ON)
                && ForgeHooks.onCropsGrowPre(level, pos, state, random.nextInt(4) == 0)) {
            level.setBlock(pos, state.setValue(COLONY_AGE, age + 1), UPDATE_CLIENTS);
            ForgeHooks.onCropsGrowPost(level, pos, state);
        }
    }
}
