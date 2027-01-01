package com.gunmu.northeast_china_delight.common.effect;

import com.gunmu.northeast_china_delight.api.NcdTags.Items;
import com.gunmu.northeast_china_delight.common.registry.ModEffects;
import com.gunmu.northeast_china_delight.common.util.DdEffects;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.List;

/** 食物提示和服务端共用数据包默认效果，监听器可调整单次进食效果。 */
public final class DishEffects {
    private static final ResourceLocation NOURISHMENT =
            DdIds.of("farmersdelight", "nourishment");

    private DishEffects() {
    }

    public static List<Item> tagged(TagKey<Item> tag) {
        return BuiltInRegistries.ITEM.getTag(tag)
                .map(set -> set.stream().map(Holder::value).toList()).orElse(List.of());
    }

    public static List<Applied> forItem(Item item) {
        var tags = item.builtInRegistryHolder();
        List<Applied> effects = new ArrayList<>();
        boolean feast = tags.is(Items.FEAST);
        if (tags.is(Items.GREASY) || tags.is(Items.BALANCED)) {
            boolean greasy = tags.is(Items.GREASY);
            int duration = greasy ? DishEffectSettings.GREASY.durationFor(item)
                    : DishEffectSettings.durationFor(item, DishEffectSettings.BALANCED_DURATION);
            if (greasy && tags.is(Items.SLOWING)) {
                effects.add(new Applied(DdEffects.hold(MobEffects.MOVEMENT_SLOWDOWN), duration, 0));
            }
            if (greasy || feast) {
                effects.add(new Applied(DdEffects.hold(MobEffects.HEALTH_BOOST), duration,
                        feast ? DishEffectSettings.FEAST_BOOST : 0));
                effects.add(new Applied(DdEffects.hold(MobEffects.DIG_SPEED), duration, 0));
            }
            if (greasy) {
                effects.add(new Applied(DdEffects.hold(ModEffects.GREASY),
                        duration, DishEffectSettings.GREASY.amplifier()));
            } else {
                DdEffects.holder(NOURISHMENT).ifPresent(effect -> effects.add(new Applied(effect, duration, 0)));
            }
        } else if (tags.is(Items.REFRESHING)) {
            var settings = DishEffectSettings.REFRESHING;
            int duration = settings.durationFor(item);
            effects.add(new Applied(DdEffects.hold(MobEffects.MOVEMENT_SPEED), duration, 0));
            effects.add(new Applied(DdEffects.hold(ModEffects.REFRESHING), duration, settings.amplifier()));
        }
        if (tags.is(Items.WARMTH)) {
            var warmth = DishEffectSettings.WARMTH;
            int duration = tags.is(Items.BRIEF_WARMTH) ? DishEffectSettings.BRIEF_WARMTH : warmth.durationFor(item);
            effects.add(new Applied(DdEffects.hold(ModEffects.WARMTH), duration, warmth.amplifier()));
        }
        if (tags.is(Items.NOURISHING)) {
            var nourishing = DishEffectSettings.NOURISHING;
            effects.add(new Applied(DdEffects.hold(ModEffects.NOURISHING),
                    nourishing.duration(), nourishing.amplifier()));
        }
        if (tags.is(Items.REGENERATION) || tags.is(Items.LONG_REGENERATION)) {
            effects.add(new Applied(DdEffects.hold(MobEffects.REGENERATION),
                    tags.is(Items.LONG_REGENERATION) ? 200 : 100, 0));
        }
        return effects;
    }

    public record Applied(Holder<MobEffect> effect, int durationTicks, int amplifier) {
        public MobEffectInstance instance() {
            return DdEffects.instance(this.effect, this.durationTicks, this.amplifier);
        }
    }
}
