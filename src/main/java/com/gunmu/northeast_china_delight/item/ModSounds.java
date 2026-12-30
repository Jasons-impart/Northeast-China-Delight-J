package com.gunmu.northeast_china_delight.item;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraft.resources.ResourceLocation;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.SOUND_EVENTS, NortheastChinaDelight.MODID);
    public static final RegistryObject<SoundEvent> MUSIC_DISC_NORTHEAST = SOUNDS.register("music_disc.northeast",
            () -> SoundEvent.createVariableRangeEvent(com.gunmu.northeast_china_delight.util.DdIds.of(
                    NortheastChinaDelight.MODID, "music_disc.northeast")));

    public static void register(IEventBus eventBus) {
        SOUNDS.register(eventBus);
    }
}