package com.gunmu.northeast_china_delight.common.loot;

import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;

import java.util.List;

public final class StructureSeedsLootModifier extends WeightedChestModifier {
    public static final Codec<StructureSeedsLootModifier> CODEC = RecordCodecBuilder.create(
            instance -> codecStart(instance).apply(instance, StructureSeedsLootModifier::new));

    public StructureSeedsLootModifier(LootItemCondition[] conditions) {
        super(conditions,
                new Table("SEEDS", List.of(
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
                        new Entry(ModItems.SWEET_POTATO.get(), 6, 1, 2),
                        new Entry(ModItems.GREEN_PEPPER_SEEDS.get(), 6, 1, 2),
                        new Entry(ModItems.EGGPLANT_SEEDS.get(), 6, 1, 2),
                        new Entry(ModItems.GREEN_BEANS_SEEDS.get(), 6, 1, 2),
                        new Entry(ModItems.RED_CHILI_SEEDS.get(), 5, 1, 2),
                        new Entry(ModItems.GINSENG_SEEDS.get(), 2, 1, 2),
                        new Entry(ModItems.BELLFLOWER_ROOT.get(), 4, 1, 2),
                        new Entry(ModItems.BELLFLOWER_SEEDS.get(), 4, 1, 2)), List.of(0.15F)));
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
