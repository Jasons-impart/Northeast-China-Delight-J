package com.gunmu.northeast_china_delight.common.loot;

import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;

import java.util.List;

public final class FishermanLootModifier extends WeightedChestModifier {
    public static final Codec<FishermanLootModifier> CODEC = RecordCodecBuilder.create(
            instance -> codecStart(instance).apply(instance, FishermanLootModifier::new));

    public FishermanLootModifier(LootItemCondition[] conditions) {
        super(conditions,
                new Table("RAW", List.of(
                        new Entry(ModItems.SHRIMP.get(), 9, 1, 2),
                        new Entry(ModItems.OYSTER.get(), 8, 1, 2),
                        new Entry(ModItems.HAIRTAIL.get(), 6, 1, 2),
                        new Entry(ModItems.SEA_CUCUMBER.get(), 5, 1, 2)), List.of(0.18F)),
                new Table("DISH", List.of(
                        new Entry(ModItems.SALTED_FISH.get(), 8, 1, 1),
                        new Entry(ModItems.XIAN_YU_BING_ZI.get(), 6, 1, 1),
                        new Entry(ModItems.CONG_SHAO_HAI_SHEN.get(), 4, 1, 1),
                        new Entry(ModItems.SUAN_CAI_HAI_XIAN_GUO.get(), 4, 1, 1)), List.of(0.10F)));
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
