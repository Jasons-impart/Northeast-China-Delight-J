package com.gunmu.northeast_china_delight.common.villager;

import com.gunmu.northeast_china_delight.common.registry.ModItems;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraftforge.event.village.VillagerTradesEvent;

import java.util.List;

import static com.gunmu.northeast_china_delight.common.villager.TradeHelpers.sell;

/** 未安装 Create 时，工具匠仍能提供黄铜碗和大脸盆。 */
public final class ModToolsmithTrades {
    private ModToolsmithTrades() {
    }

    public static void addTrades(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.TOOLSMITH) {
            return;
        }
        Int2ObjectMap<List<VillagerTrades.ItemListing>> trades = event.getTrades();

        trades.get(4).add(sell(12, ModItems.BRASS_BOWL.get(), 1, 8, 15));

        trades.get(5).add(sell(18, ModItems.LARGE_BASIN.get(), 1, 4, 30));
    }
}
