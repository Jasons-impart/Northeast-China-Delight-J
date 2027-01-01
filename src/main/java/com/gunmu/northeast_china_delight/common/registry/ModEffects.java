package com.gunmu.northeast_china_delight.common.registry;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.effect.DishEffectSettings;
import com.gunmu.northeast_china_delight.common.effect.DishMobEffect;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, NortheastChinaDelight.MODID);

    public static final Supplier<MobEffect> GREASY =
            register(DishEffectSettings.GREASY, MobEffectCategory.NEUTRAL, 0x8A5A2B);

    public static final Supplier<MobEffect> REFRESHING =
            register(DishEffectSettings.REFRESHING, MobEffectCategory.BENEFICIAL, 0x7AC74F);

    public static final Supplier<MobEffect> WARMTH =
            register(DishEffectSettings.WARMTH, MobEffectCategory.BENEFICIAL, 0xFF8A3D);

    public static final Supplier<MobEffect> NOURISHING =
            register(DishEffectSettings.NOURISHING, MobEffectCategory.BENEFICIAL, 0xE8B93B);

    public static void register(IEventBus eventBus) {
        EFFECTS.register(eventBus);
    }

    private static Supplier<MobEffect> register(DishEffectSettings settings, MobEffectCategory category, int color) {
        return EFFECTS.register(settings.id(), () -> new DishMobEffect(settings, category, color));
    }
}
