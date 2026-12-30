package com.gunmu.northeast_china_delight.item;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.resources.ResourceLocation;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, NortheastChinaDelight.MODID);
    public static final DeferredHolder<SoundEvent, SoundEvent> MUSIC_DISC_NORTHEAST = SOUNDS.register("music_disc.northeast",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(NortheastChinaDelight.MODID, "music_disc.northeast")));

    public static void register(IEventBus eventBus) {
        SOUNDS.register(eventBus);
    }
}