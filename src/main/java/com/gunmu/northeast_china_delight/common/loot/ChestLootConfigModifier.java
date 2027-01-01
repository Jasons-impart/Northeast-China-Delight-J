package com.gunmu.northeast_china_delight.common.loot;

import com.gunmu.northeast_china_delight.api.loot.IModLootInfoProvider;
import com.gunmu.northeast_china_delight.common.config.NortheastChinaConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public final class ChestLootConfigModifier extends LootModifier
        implements IModLootInfoProvider {
    public static final Codec<ChestLootConfigModifier> CODEC = RecordCodecBuilder.create(
            instance -> codecStart(instance).apply(instance, ChestLootConfigModifier::new));

    public ChestLootConfigModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    public static void addIfAllowed(ObjectArrayList<ItemStack> generatedLoot, ItemStack stack) {
        if (!stack.isEmpty() && !blocked(stack)) {
            generatedLoot.add(stack);
        }
    }

    @Override
    public List<LootItemCondition> conditions() {
        return List.of(conditions);
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        // 只有存在被配置禁止的物品时才反查表。其他模组物品始终通过白名单检查。
        for (int i = 0; i < generatedLoot.size(); i++) {
            if (!blocked(generatedLoot.get(i))) {
                continue;
            }
            LootTable table = context.getLevel().getServer().getLootData()
                    .getLootTable(context.getQueriedLootTableId());
            if (table.getParamSet() == LootContextParamSets.CHEST) {
                generatedLoot.removeIf(ChestLootConfigModifier::blocked);
            }
            break;
        }
        return generatedLoot;
    }

    @Override
    public Optional<Predicate<ItemStack>> chestRemoval() {
        return Optional.of(ChestLootConfigModifier::blocked);
    }

    private static boolean blocked(ItemStack stack) {
        return !NortheastChinaConfig.isChestLootItemAllowed(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }
}
