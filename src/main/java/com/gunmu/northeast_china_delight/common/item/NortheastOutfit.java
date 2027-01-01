package com.gunmu.northeast_china_delight.common.item;

import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

public final class NortheastOutfit {
    public static final float LID_BLOCKED_FRACTION = 1.0F;
    private static final int DAZE_TICKS = 40;
    private static final int DAZE_AMPLIFIER = 1;
    private static final float EXTRA_KNOCKBACK = 0.5F;

    /** 只增强同一刻的原版击退，避免无敌帧内受击也被推开。 */
    private static final Map<LivingEntity, Long> PENDING_KNOCKBACK =
            Collections.synchronizedMap(new WeakHashMap<>());

    /** Strength I's flat attack bonus, scoped to equipment changes and independent of potion timers. */
    private static final UUID STRENGTH_ID = UUID.fromString("543b5f92-9f95-4ad1-8bee-31575e817792");

    private NortheastOutfit() {
    }

    public static void clearPending() {
        PENDING_KNOCKBACK.clear();
    }

    public static boolean isComplete(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.LARGE_BASIN.get())
                && entity.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.FLORAL_JACKET.get())
                && entity.getMainHandItem().is(ModItems.WOODEN_MALLET.get())
                && entity.getOffhandItem().is(ModItems.BIG_POT_LID.get());
    }

    public static void equipmentChanged(LivingEquipmentChangeEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide) {
            return;
        }
        var attack = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attack == null) {
            return;
        }
        if (!isComplete(player)) {
            attack.removeModifier(STRENGTH_ID);
        } else if (attack.getModifier(STRENGTH_ID) == null) {
            attack.addTransientModifier(new AttributeModifier(
                    STRENGTH_ID, "Northeast outfit strength", 3.0,
                    AttributeModifier.Operation.ADDITION));
        }
    }

    public static void onLivingDamage(LivingDamageEvent event) {
        malletHit(event.getEntity(), event.getSource());
    }

    public static void onKnockBack(LivingKnockBackEvent event) {
        LivingEntity target = event.getEntity();
        Long tick = PENDING_KNOCKBACK.remove(target);
        if (tick != null && tick == target.level().getGameTime()) {
            event.setStrength(event.getStrength() + EXTRA_KNOCKBACK);
        }
    }

    private static void malletHit(LivingEntity target, DamageSource source) {
        if (target.level().isClientSide() || !source.is(DamageTypes.PLAYER_ATTACK)
                || !(source.getEntity() instanceof Player player) || source.getDirectEntity() != player
                || !isComplete(player)) {
            return;
        }
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, DAZE_TICKS, DAZE_AMPLIFIER), player);
        PENDING_KNOCKBACK.put(target, target.level().getGameTime());
    }

}
