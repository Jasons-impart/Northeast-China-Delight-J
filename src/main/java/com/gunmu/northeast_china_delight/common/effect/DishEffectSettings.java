package com.gunmu.northeast_china_delight.common.effect;

import com.gunmu.northeast_china_delight.api.NcdTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.stream.IntStream;

/** Durations and cooldowns are ticks. Amplifiers are zero-based. Zero cooldown allows refreshing. */
public record DishEffectSettings(String id, String zh, String en, int duration, int amplifier, int cooldown) {
    public static final DishEffectSettings GREASY = new DishEffectSettings("greasy", "油腻", "Greasy", 600, 1, 0);
    public static final DishEffectSettings REFRESHING =
            new DishEffectSettings("refreshing", "爽口", "Refreshing", 600, 0, 0);
    public static final DishEffectSettings WARMTH = new DishEffectSettings("warmth", "暖身", "Warmth", 600, 0, 0);
    public static final DishEffectSettings NOURISHING =
            new DishEffectSettings("nourishing", "养生", "Nourishing", 200, 0, 0);
    public static final List<DishEffectSettings> ALL = List.of(GREASY, REFRESHING, WARMTH, NOURISHING);
    public static final int BALANCED_DURATION = 600;
    public static final int FEAST_DURATION = 1800;
    public static final int BRIEF_WARMTH = 200;
    public static final int FEAST_BOOST = 1;
    public static final float REGEN_BONUS = 0.20F, SATURATION_BONUS = 0.01F, HEAL_COST = 6;
    public static final double WARMTH_SPEED = 0.05;
    public static final float COLD_TEMPERATURE = 0.15F;
    public static final float HEAL_AMOUNT = 1;
    private static final List<TagKey<Item>> DURATIONS = IntStream.rangeClosed(1, 8)
            .mapToObj(i -> NcdTags.Items.dish("duration_" + i * 10)).toList();

    public static int healingInterval(float ratio) {
        return ratio > 0.70F ? 25 : ratio > 0.50F ? 10 : ratio > 0.25F ? 6 : 3;
    }

    static float greasyExhaustionMultiplier(int amplifier) {
        float reduction = 0.50F + 0.10F * (amplifier + 1);
        return Math.max(0.1F, 1 - reduction);
    }

    static double warmthSpeed(int amplifier) {
        return WARMTH_SPEED * (amplifier + 1);
    }

    public int durationFor(Item item) {
        return durationFor(item, duration);
    }

    public static int durationFor(Item item, int fallback) {
        if (item.builtInRegistryHolder().is(NcdTags.Items.FEAST)) {
            return FEAST_DURATION;
        }
        for (int i = 0; i < DURATIONS.size(); i++) {
            if (item.builtInRegistryHolder().is(DURATIONS.get(i))) {
                return (i + 1) * 200;
            }
        }
        return fallback;
    }
}
