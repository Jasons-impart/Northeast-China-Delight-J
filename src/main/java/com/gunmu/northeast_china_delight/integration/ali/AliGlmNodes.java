package com.gunmu.northeast_china_delight.integration.ali;

import com.gunmu.northeast_china_delight.api.loot.IModLootInfoProvider;
import com.yanny.aci.api.NumberExpr;
import com.yanny.aci.tooltip.TooltipBuilder;
import com.yanny.ali.api.IDataNode;
import com.yanny.ali.api.IOperation;
import com.yanny.ali.api.IServerUtils;
import com.yanny.ali.plugin.common.NodeUtils;
import com.yanny.ali.plugin.common.nodes.ItemNode;
import com.yanny.ali.plugin.server.LootCount;
import com.yanny.ali.plugin.server.TooltipUtils;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** 使用 ALI 内置的 ItemNode 复用物品控件和网络传输。 */
final class AliGlmNodes {
    private AliGlmNodes() {
    }

    static NumberExpr count(int min, int max) {
        return min == max ? NumberExpr.constant(min) : NumberExpr.range(min, max);
    }

    static IOperation add(IServerUtils utils, List<LootItemCondition> conditions,
            Item item, float chance, NumberExpr count) {
        return new IOperation.AddOperation(stack -> true, node(utils, conditions, new ItemStack(item), chance, count));
    }

    /** 互斥掉落表中的同一物品取最大占比，避免重复展示。 */
    static List<IOperation> union(IServerUtils utils, List<LootItemCondition> conditions,
            List<IModLootInfoProvider.Table> tables, NumberExpr count) {
        Map<Item, Float> best = new LinkedHashMap<>();

        for (IModLootInfoProvider.Table table : tables) {
            int total = table.total();

            if (total <= 0) {
                continue;
            }

            for (IModLootInfoProvider.Entry entry : table.entries()) {
                best.merge(entry.item(), (float) entry.weight() / total, Math::max);
            }
        }

        List<IOperation> operations = new ArrayList<>();
        best.forEach((item, chance) -> operations.add(add(utils, conditions, item, chance, count)));
        return operations;
    }

    static IOperation replace(IServerUtils utils, List<LootItemCondition> conditions, Item from, Item to,
            float chance, NumberExpr count) {
        return new IOperation.ReplaceOperation(stack -> stack.is(from),
                source -> List.of(node(utils, conditions, new ItemStack(to), chance, count)));
    }

    static IOperation remove(Predicate<ItemStack> predicate) {
        return new IOperation.RemoveOperation(predicate, source -> null);
    }

    static IDataNode node(IServerUtils utils, List<LootItemCondition> conditions,
            ItemStack stack, float chance, NumberExpr count) {
        LootCount chanceCount = NodeUtils.getChance(utils, conditions, chance);
        TooltipBuilder tooltip = TooltipUtils.getTooltip(utils, LootPoolSingletonContainer.DEFAULT_QUALITY,
                chanceCount, LootCount.of(count), NodeUtils.getCountLimit(stack), List.of(), conditions);

        return new ItemNode(chance, count, stack, tooltip.build(), List.of(), conditions);
    }
}
