package com.gunmu.northeast_china_delight.common.block.crop;

import com.gunmu.northeast_china_delight.common.config.NortheastChinaConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class WoodEarRules {
    private WoodEarRules() {
    }

    /** 野生木耳生成概率；配置未加载时回退到默认值。 */
    public static float wildChance(LevelReader level, BlockPos pos, BlockState logState) {
        float forestChance = NortheastChinaConfig.wildWoodEarForestChance();
        float oakChance = NortheastChinaConfig.wildWoodEarOakChance();
        if (logState.is(Blocks.DARK_OAK_LOG) || logState.is(Blocks.DARK_OAK_WOOD)) {
            Holder<Biome> biome = level.getBiome(pos);
            return biome.is(Biomes.DARK_FOREST) ? forestChance : 0.0F;
        }
        if (logState.is(Blocks.BIRCH_LOG) || logState.is(Blocks.BIRCH_WOOD)) {
            Holder<Biome> biome = level.getBiome(pos);
            return biome.is(Biomes.BIRCH_FOREST) || biome.is(Biomes.OLD_GROWTH_BIRCH_FOREST)
                    ? forestChance : 0.0F;
        }
        if (logState.is(Blocks.OAK_LOG) || logState.is(Blocks.OAK_WOOD)) {
            return oakChance;
        }
        return 0.0F;
    }
}
