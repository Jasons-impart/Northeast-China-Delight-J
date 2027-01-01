package com.gunmu.northeast_china_delight.api.event;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;

import java.util.ArrayList;
import java.util.List;

/** Posted once before any removal, cooldown or addition. Edit the mutable list or cancel the whole dish. */
@Cancelable
public final class DishEffectApplyEvent extends Event {
    private final Player player;
    private final Item dish;
    private final List<MobEffectInstance> effects;

    public DishEffectApplyEvent(Player player, Item dish, List<MobEffectInstance> effects) {
        this.player = player;
        this.dish = dish;
        this.effects = new ArrayList<>(effects);
    }

    public DishEffectApplyEvent(Player player, Item dish, MobEffectInstance effect) {
        this(player, dish, List.of(effect));
    }

    /** Compatibility for listeners that only edit the first effect. */
    @Deprecated
    public MobEffectInstance getEffect() {
        return effects.isEmpty() ? null : new MobEffectInstance(effects.get(0));
    }

    @Deprecated
    public void setEffect(MobEffectInstance effect) {
        var copy = new MobEffectInstance(effect);
        if (effects.isEmpty()) {
            effects.add(copy);
        } else {
            effects.set(0, copy);
        }
    }

    public Player getPlayer() {
        return player;
    }

    public Item getDish() {
        return dish;
    }

    public List<MobEffectInstance> getEffects() {
        return effects;
    }
}
