package com.gunmu.northeast_china_delight.common.util;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

import java.util.Optional;
import java.util.function.Supplier;

public final class DdEffects {
    private DdEffects() {
    }

    public static Holder<MobEffect> hold(MobEffect effect) {
        return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect);
    }

    @SuppressWarnings("unchecked")
    public static Holder<MobEffect> hold(Supplier<MobEffect> effect) {
        return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect.get());
    }

    public static Optional<Holder<MobEffect>> holder(ResourceLocation id) {
        return BuiltInRegistries.MOB_EFFECT.getHolder(ResourceKey.create(Registries.MOB_EFFECT, id))
                .map(holder -> (Holder<MobEffect>) holder);
    }

    public static MobEffectInstance instance(Holder<MobEffect> effect, int durationTicks, int amplifier) {
        return new MobEffectInstance(effect.value(), durationTicks, amplifier, false, true, true);
    }

    public static MobEffectInstance ambientInstance(Holder<MobEffect> effect, int durationTicks, int amplifier) {
        return new MobEffectInstance(effect.value(), durationTicks, amplifier, true, true, true);
    }

    public static MobEffectCategory category(MobEffectInstance instance) {
        return instance.getEffect().getCategory();
    }

    public static boolean hasEffect(LivingEntity entity, Holder<MobEffect> effect) {
        return entity.hasEffect(effect.value());
    }

    public static boolean hasEffect(LivingEntity entity, Supplier<MobEffect> effect) {
        return entity.hasEffect(effect.get());
    }

    public static MobEffectInstance getEffect(LivingEntity entity, Holder<MobEffect> effect) {
        return entity.getEffect(effect.value());
    }

    public static MobEffectInstance getEffect(LivingEntity entity, Supplier<MobEffect> effect) {
        return entity.getEffect(effect.get());
    }

    public static void removeEffect(LivingEntity entity, Holder<MobEffect> effect) {
        entity.removeEffect(effect.value());
    }

    public static void removeEffect(LivingEntity entity, Supplier<MobEffect> effect) {
        entity.removeEffect(effect.get());
    }
}
