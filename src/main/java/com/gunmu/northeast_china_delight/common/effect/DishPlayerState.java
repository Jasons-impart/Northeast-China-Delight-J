package com.gunmu.northeast_china_delight.common.effect;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.api.event.DishEffectApplyEvent;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/** 仅在当前服务端玩家实例上有效，不保存到存档或复制到重生后的玩家。 */
@AutoRegisterCapability
@Mod.EventBusSubscriber(modid = NortheastChinaDelight.MODID)
public final class DishPlayerState {
    private static final Capability<DishPlayerState> CAP = CapabilityManager.get(new CapabilityToken<>() {});

    float lastExhaustion = Float.NaN;
    float regenCredit;
    @Nullable DishEffectApplyEvent pending;
    final Map<DishEffectSettings, Long> cooldowns =
            new HashMap<>();

    @SubscribeEvent
    public static void attach(AttachCapabilitiesEvent<Entity> event) {
        if (!(event.getObject() instanceof Player player) || player.level().isClientSide) {
            return;
        }
        LazyOptional<DishPlayerState> state = LazyOptional.of(DishPlayerState::new);
        event.addCapability(DdIds.of(NortheastChinaDelight.MODID, "dish_state"), new ICapabilityProvider() {
            @Override
            public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
                return CAP.orEmpty(cap, state);
            }
        });
        event.addListener(state::invalidate);
    }

    public static LazyOptional<DishPlayerState> get(Player player) {
        return player.getCapability(CAP);
    }

}
