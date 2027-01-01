package com.gunmu.northeast_china_delight.common.loot;

import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;

import java.util.List;

public final class VillageSeedsLootModifier extends WeightedChestModifier {
    public static final Codec<VillageSeedsLootModifier> CODEC = RecordCodecBuilder.create(
            instance -> codecStart(instance).apply(instance, VillageSeedsLootModifier::new));

    public VillageSeedsLootModifier(LootItemCondition[] conditions) {
        super(conditions,
                new Table("TEMPERATE", List.of(
                        new Entry(ModItems.CORN_SEEDS.get(), 8, 1, 2),
                        new Entry(ModItems.SOYBEAN.get(), 8, 1, 2),
                        new Entry(ModItems.NAPA_CABBAGE_SEEDS.get(), 7, 1, 2),
                        new Entry(ModItems.SNOW_MUSTARD_SEEDS.get(), 5, 1, 2),
                        new Entry(ModItems.SNOW_MUSTARD.get(), 4, 1, 2),
                        new Entry(ModItems.CUCUMBER_SEEDS.get(), 7, 1, 2),
                        new Entry(ModItems.GREEN_RADISH_SEEDS.get(), 7, 1, 2),
                        new Entry(ModItems.GREEN_ONION_SEEDS.get(), 7, 1, 2),
                        new Entry(ModItems.BUCKWHEAT.get(), 6, 1, 2),
                        new Entry(ModItems.RED_BEAN.get(), 6, 1, 2),
                        new Entry(ModItems.PEANUT.get(), 6, 1, 2),
                        new Entry(ModItems.SWEET_POTATO.get(), 5, 1, 2),
                        new Entry(ModItems.GREEN_PEPPER_SEEDS.get(), 6, 1, 2),
                        new Entry(ModItems.EGGPLANT_SEEDS.get(), 6, 1, 2),
                        new Entry(ModItems.GREEN_BEANS_SEEDS.get(), 6, 1, 2),
                        new Entry(ModItems.RED_CHILI_SEEDS.get(), 5, 1, 2),
                        new Entry(ModItems.GINSENG_SEEDS.get(), 2, 1, 2),
                        new Entry(ModItems.BELLFLOWER_ROOT.get(), 4, 1, 2),
                        new Entry(ModItems.BELLFLOWER_SEEDS.get(), 4, 1, 2)), List.of(0.40F, 0.15F)),
                new Table("PROCESSED", List.of(
                        new Entry(ModItems.CORN_FLOUR.get(), 5, 1, 3),
                        new Entry(ModItems.WATER_DOUGH.get(), 4, 1, 3),
                        new Entry(ModItems.PEANUT_BUTTER.get(), 3),
                        new Entry(ModItems.PICKLED_SNOW_MUSTARD.get(), 2, 1, 2)), List.of(0.15F)));
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
