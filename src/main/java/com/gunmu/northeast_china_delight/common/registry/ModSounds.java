package com.gunmu.northeast_china_delight.common.registry;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, NortheastChinaDelight.MODID);
    public static final RegistryObject<SoundEvent> MUSIC_DISC_NORTHEAST = SOUNDS.register("music_disc.northeast",
            () -> SoundEvent.createVariableRangeEvent(DdIds.of(
                    NortheastChinaDelight.MODID, "music_disc.northeast")));

    public static void register(IEventBus eventBus) {
        SOUNDS.register(eventBus);
    }
}
