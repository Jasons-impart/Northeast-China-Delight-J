package com.gunmu.northeast_china_delight.common.loot;

import com.gunmu.northeast_china_delight.api.loot.IModLootInfoProvider;
import com.gunmu.northeast_china_delight.common.config.NortheastChinaConfig;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.LootModifier;

import java.util.List;

abstract class WeightedChestModifier extends LootModifier implements IModLootInfoProvider {
    private final List<Table> pools;

    protected WeightedChestModifier(LootItemCondition[] conditions, Table... pools) {
        super(conditions);
        this.pools = List.of(pools);
    }

    @Override
    public final List<LootItemCondition> conditions() {
        return List.of(conditions);
    }

    @Override
    public final List<Table> tables() {
        return pools;
    }

    @Override
    protected final ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (!NortheastChinaConfig.isChestLootEnabled()) {
            return loot;
        }
        var random = context.getRandom();
        for (Table pool : pools) {
            for (float chance : pool.rolls()) {
                if (random.nextFloat() >= chance) {
                    continue;
                }
                int roll = random.nextInt(pool.total());
                for (Entry entry : pool.entries()) {
                    roll -= entry.weight();
                    if (roll >= 0) {
                        continue;
                    }
                    int count = random.nextIntBetweenInclusive(entry.min(), entry.max());
                    ChestLootConfigModifier.addIfAllowed(loot, new ItemStack(entry.item(), count));
                    break;
                }
            }
        }
        return loot;
    }
}
