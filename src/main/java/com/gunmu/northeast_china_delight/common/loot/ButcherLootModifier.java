package com.gunmu.northeast_china_delight.common.loot;

import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;

import java.util.List;

public final class ButcherLootModifier extends WeightedChestModifier {
    public static final Codec<ButcherLootModifier> CODEC = RecordCodecBuilder.create(
            instance -> codecStart(instance).apply(instance, ButcherLootModifier::new));

    public ButcherLootModifier(LootItemCondition[] conditions) {
        super(conditions,
                new Table("RAW", List.of(
                        new Entry(ModItems.PORK_RIBS.get(), 8, 1, 2),
                        new Entry(ModItems.OIL_EDGE.get(), 7, 1, 2),
                        new Entry(ModItems.PORK_HOCK.get(), 7, 1, 2),
                        new Entry(ModItems.PORK_INTESTINE.get(), 6, 1, 2),
                        new Entry(ModItems.PIG_LIVER.get(), 6, 1, 2),
                        new Entry(ModItems.PIG_BLOOD.get(), 5, 1, 2),
                        new Entry(ModItems.CHICKEN_FRAME.get(), 5, 1, 2)), List.of(0.18F)),
                new Table("DISH", List.of(
                        new Entry(ModItems.RED_SAUSAGE.get(), 8, 1, 1),
                        new Entry(ModItems.BLOOD_SAUSAGE.get(), 7, 1, 1),
                        new Entry(ModItems.RICE_SAUSAGE.get(), 7, 1, 1),
                        new Entry(ModItems.GRILLED_CHICKEN_FRAME.get(), 6, 1, 1),
                        new Entry(ModItems.GRILLED_OIL_EDGE.get(), 6, 1, 1),
                        new Entry(ModItems.LIU_ROU_DUAN.get(), 4, 1, 1),
                        new Entry(ModItems.HONG_SHAO_PAI_GU.get(), 4, 1, 1),
                        new Entry(ModItems.XUN_JIANG_PIN_PAN.get(), 4, 1, 1),
                        new Entry(ModItems.ZHU_ROU_DUN_FEN_TIAO_BOWL.get(), 3, 1, 1),
                        new Entry(ModItems.OLD_STYLE_GUO_BAO_ROU.get(), 3, 1, 1)), List.of(0.10F)));
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
