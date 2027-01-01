package com.gunmu.northeast_china_delight.common.loot;

import com.gunmu.northeast_china_delight.api.loot.IModLootInfoProvider;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PigOffalLootModifier extends LootModifier implements IModLootInfoProvider {
    public static final float BASE_CHANCE = 0.2F;
    public static final float LOOTING_BONUS = 0.05F;
    public static final int MAX_KINDS = 2;

    public static final Codec<PigOffalLootModifier> CODEC = RecordCodecBuilder.create(
            instance -> codecStart(instance).apply(instance, PigOffalLootModifier::new));

    private final Table pool = new Table("OFFAL", List.of(
                ModItems.PORK_RIBS.get(),
                ModItems.PORK_INTESTINE.get(),
                ModItems.PORK_HOCK.get(),
                ModItems.PIG_BLOOD.get(),
                ModItems.PIG_LIVER.get(),
                ModItems.PORK_FAT.get(),
                ModItems.OIL_EDGE.get())
            .stream().map(item -> new Entry(item, 1)).toList(), List.of(BASE_CHANCE),
            Mode.SHUFFLED_PER_ITEM, LOOTING_BONUS, MAX_KINDS, Smoked.ITEMS);

    public PigOffalLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    public List<Table> tables() {
        return List.of(pool);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        List<Entry> candidates = new ArrayList<>(pool.entries());

        RandomSource random = context.getRandom();
        int lootingLevel = getLootingLevel(context);
        float chance = pool.rolls().get(0) + lootingLevel * pool.lootingBonus();

        var thisEntity = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        boolean onFire = thisEntity != null && thisEntity.isOnFire();

        // 先打乱候选顺序，避免掉落数量上限偏向排在前面的物品。
        for (int i = candidates.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Entry tmp = candidates.get(i);
            candidates.set(i, candidates.get(j));
            candidates.set(j, tmp);
        }

        int kinds = 0;
        for (Entry entry : candidates) {
            Item item = entry.item();
            if (kinds >= pool.maxKinds()) {
                break;
            }
            if (random.nextFloat() < chance) {
                Item drop = onFire ? pool.whenBurning().getOrDefault(item, item) : item;
                generatedLoot.add(new ItemStack(drop));
                kinds++;
            }
        }
        return generatedLoot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    @Override
    public List<LootItemCondition> conditions() {
        return List.of(conditions);
    }

    private static int getLootingLevel(LootContext context) {
        var attacker = context.getParamOrNull(LootContextParams.KILLER_ENTITY);
        if (!(attacker instanceof LivingEntity living)) {
            return 0;
        }
        return EnchantmentHelper.getMobLooting(living);
    }

    /** 延迟解析熏制替换表，避免在物品注册前读取实例。 */
    private static final class Smoked {
        static final Map<Item, Item> ITEMS = Map.of(
                ModItems.PIG_LIVER.get(), ModItems.SMOKED_PIG_LIVER.get(),
                ModItems.PORK_HOCK.get(), ModItems.SMOKED_PORK_HOCK.get());
    }
}
