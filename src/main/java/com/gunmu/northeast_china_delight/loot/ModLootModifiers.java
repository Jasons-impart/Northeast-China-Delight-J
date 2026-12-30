package com.gunmu.northeast_china_delight.loot;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 本模组的全局掉落修改器。
 *
 * <p>1.20.1 的序列化注册表要的是 {@code Codec}，1.21.1 起改成 {@code MapCodec}，
 * 所以注册类型按版本分流；顺手把没人引用的 DeferredHolder 常量收成 private 注册调用。</p>
 */
public class ModLootModifiers {

    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, NortheastChinaDelight.MODID);

    private static void add(String name, Codec<? extends IGlobalLootModifier> codec) {
        LOOT_MODIFIERS.register(name, () -> codec);
    }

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
}
