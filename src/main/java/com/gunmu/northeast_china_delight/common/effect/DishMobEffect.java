package com.gunmu.northeast_china_delight.common.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static com.gunmu.northeast_china_delight.common.effect.DishEffectSettings.COLD_TEMPERATURE;
import static com.gunmu.northeast_china_delight.common.effect.DishEffectSettings.GREASY;
import static com.gunmu.northeast_china_delight.common.effect.DishEffectSettings.HEAL_AMOUNT;
import static com.gunmu.northeast_china_delight.common.effect.DishEffectSettings.HEAL_COST;
import static com.gunmu.northeast_china_delight.common.effect.DishEffectSettings.NOURISHING;
import static com.gunmu.northeast_china_delight.common.effect.DishEffectSettings.REFRESHING;
import static com.gunmu.northeast_china_delight.common.effect.DishEffectSettings.REGEN_BONUS;
import static com.gunmu.northeast_china_delight.common.effect.DishEffectSettings.SATURATION_BONUS;
import static com.gunmu.northeast_china_delight.common.effect.DishEffectSettings.WARMTH;
import static com.gunmu.northeast_china_delight.common.effect.DishEffectSettings.greasyExhaustionMultiplier;
import static com.gunmu.northeast_china_delight.common.effect.DishEffectSettings.healingInterval;
import static com.gunmu.northeast_china_delight.common.effect.DishEffectSettings.warmthSpeed;

public final class DishMobEffect extends MobEffect {
    private static final UUID SPEED = UUID.nameUUIDFromBytes("northeast_china_delight:warmth_speed"
            .getBytes(StandardCharsets.UTF_8));

    private final DishEffectSettings settings;

    public DishMobEffect(DishEffectSettings settings, MobEffectCategory category, int color) {
        super(category, color);
        this.settings = settings;
    }

    boolean ready(Player player) {
        return settings.cooldown() == 0 || DishPlayerState.get(player)
                .map(state -> state.cooldowns.getOrDefault(settings, 0L) <= player.level().getGameTime()).orElse(true);
    }

    void startCooldown(Player player) {
        if (settings.cooldown() > 0) {
            DishPlayerState.get(player).ifPresent(state ->
                state.cooldowns.put(settings, player.level().getGameTime() + settings.cooldown()));
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return settings != WARMTH || duration % 10 == 0;
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide || !entity.isAlive()) {
            return;
        }
        if (settings == NOURISHING) {
            if (entity.getHealth() < entity.getMaxHealth()
                    && entity.tickCount % healingInterval(entity.getHealth() / entity.getMaxHealth()) == 0) {
                entity.heal(HEAL_AMOUNT);
            }
        } else if (entity instanceof Player player) {
            if (settings == WARMTH) {
                updateWarmth(player, amplifier);
            } else {
                DishPlayerState.get(player).ifPresent(state -> updateFood(player, state, amplifier));
            }
        }
    }

    @Override
    public void removeAttributeModifiers(LivingEntity entity, AttributeMap attributes, int amplifier) {
        super.removeAttributeModifiers(entity, attributes, amplifier);
        if (settings == WARMTH) {
            var speed = attributes.getInstance(Attributes.MOVEMENT_SPEED);
            if (speed != null) {
                speed.removeModifier(SPEED);
            }
        } else if (settings == REFRESHING && entity instanceof Player player) {
            DishPlayerState.get(player).ifPresent(state -> state.regenCredit = 0);
        }
    }

    private void updateFood(Player player, DishPlayerState state, int amplifier) {
        var food = player.getFoodData();
        if (settings == GREASY) {
            float delta = food.getExhaustionLevel() - state.lastExhaustion;
            if (delta > 0) {
                food.setExhaustion(state.lastExhaustion + delta * greasyExhaustionMultiplier(amplifier));
            }
            state.lastExhaustion = food.getExhaustionLevel();
            return;
        }
        if (!player.level().getGameRules().getBoolean(GameRules.RULE_NATURAL_REGENERATION)
                || player.getHealth() >= player.getMaxHealth() || food.getFoodLevel() < 18) {
            state.regenCredit = 0;
            return;
        }
        float saturation = food.getSaturationLevel();
        float base = food.getFoodLevel() == 20 && saturation > 0 ? 0.1F : 1.0F / 80;
        state.regenCredit += base * (REGEN_BONUS + saturation * (amplifier + 1) * SATURATION_BONUS);
        if (state.regenCredit >= 1) {
            player.heal(HEAL_AMOUNT);
            food.addExhaustion(HEAL_COST);
            state.regenCredit--;
        }
    }

    private void updateWarmth(Player player, int amplifier) {
        var speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        boolean cold = player.level().getBiome(player.blockPosition()).value().getBaseTemperature() <= COLD_TEMPERATURE;
        var existing = speed.getModifier(SPEED);
        double amount = warmthSpeed(amplifier);
        if (existing != null) {
            if (cold && existing.getAmount() == amount) {
                return;
            }
            speed.removeModifier(SPEED);
        }
        if (cold) {
            speed.addTransientModifier(new AttributeModifier(SPEED, "northeast_china_delight:warmth_speed",
                amount, AttributeModifier.Operation.MULTIPLY_BASE));
        }
    }
}
