package com.gunmu.northeast_china_delight.common.registry;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.loot.ButcherLootModifier;
import com.gunmu.northeast_china_delight.common.loot.ChestLootConfigModifier;
import com.gunmu.northeast_china_delight.common.loot.FishermanLootModifier;
import com.gunmu.northeast_china_delight.common.loot.NortheastFishingLootModifier;
import com.gunmu.northeast_china_delight.common.loot.PigOffalLootModifier;
import com.gunmu.northeast_china_delight.common.loot.StructureSeedsLootModifier;
import com.gunmu.northeast_china_delight.common.loot.VillageSeedsLootModifier;
import com.mojang.serialization.Codec;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public class ModLootModifiers {
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, NortheastChinaDelight.MODID);

    public static void register(IEventBus eventBus) {
        add("pig_offal", PigOffalLootModifier.CODEC);
        add("fishing", NortheastFishingLootModifier.CODEC);
        add("structure_seeds", StructureSeedsLootModifier.CODEC);
        add("butcher_loot", ButcherLootModifier.CODEC);
        add("fisherman_loot", FishermanLootModifier.CODEC);
        add("village_seeds", VillageSeedsLootModifier.CODEC);
        add("chest_loot_config", ChestLootConfigModifier.CODEC);

        LOOT_MODIFIERS.register(eventBus);
    }

    private static void add(String name, Codec<? extends IGlobalLootModifier> codec) {
        LOOT_MODIFIERS.register(name, () -> codec);
    }
}
