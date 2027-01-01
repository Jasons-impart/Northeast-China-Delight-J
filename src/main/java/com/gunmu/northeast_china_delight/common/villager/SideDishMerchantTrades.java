package com.gunmu.northeast_china_delight.common.villager;

import com.gunmu.northeast_china_delight.common.registry.ModFluids;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.world.entity.npc.VillagerTrades.ItemListing;
import net.minecraftforge.event.village.VillagerTradesEvent;

import java.util.List;

import static com.gunmu.northeast_china_delight.common.villager.TradeHelpers.buy;
import static com.gunmu.northeast_china_delight.common.villager.TradeHelpers.sell;

/** One source for Forge and trade viewers. Resolve suppliers only after registry binding. */
public final class SideDishMerchantTrades {
    private SideDishMerchantTrades() {
    }

    public static void addTrades(VillagerTradesEvent event) {
        if (event.getType() != ModVillagerProfessions.SIDE_DISH_MERCHANT.get()) {
            return;
        }
        tradeListingArrays().int2ObjectEntrySet().forEach(entry ->
                event.getTrades().get(entry.getIntKey()).addAll(List.of(entry.getValue())));
    }

    /** Vanilla chooses at most two listings per profession level. */
    public static int offersAt(int level) {
        return Math.min(2, tradeListingArrays().getOrDefault(level, new ItemListing[0]).length);
    }

    public static Int2ObjectMap<ItemListing[]> tradeListingArrays() {
        var levels = new Int2ObjectOpenHashMap<ItemListing[]>();
        levels.put(1, new ItemListing[] {
                buy(ModItems.SOYBEAN.get(), 24, 16, 2),
                buy(ModItems.NAPA_CABBAGE.get(), 18, 16, 2),
                sell(1, ModItems.SALT.get(), 3, 16, 2),
                sell(2, ModItems.CUMIN.get(), 2, 16, 2),
                sell(2, ModFluids.SOY_SAUCE.jar().get(), 1, 16, 2)
        });
        levels.put(2, new ItemListing[] {
                sell(2, ModItems.CHILI_POWDER.get(), 2, 16, 5),
                sell(2, ModItems.PEPPER_POWDER.get(), 2, 16, 5),
                sell(3, ModItems.PEPPER_SALT.get(), 2, 16, 5),
                sell(2, ModFluids.VINEGAR.jar().get(), 1, 16, 5),
                sell(2, ModFluids.VEGETABLE_OIL.jar().get(), 1, 16, 5),
                sell(5, ModItems.WOODEN_MORTAR.get(), 1, 6, 5)
        });
        levels.put(3, new ItemListing[] {
                sell(3, ModItems.SOUR_CABBAGE.get(), 2, 12, 10),
                sell(4, ModItems.SPICY_CABBAGE.get(), 2, 12, 10),
                sell(3, ModItems.PICKLED_CUCUMBER.get(), 2, 12, 10),
                sell(4, ModItems.SOY_PASTE.get(), 1, 12, 10),
                sell(7, ModItems.VAT.get(), 1, 6, 10)
        });
        levels.put(4, new ItemListing[] {
                sell(8, ModFluids.SOY_SAUCE.bottle().get(), 1, 12, 15),
                sell(8, ModFluids.VINEGAR.bottle().get(), 1, 12, 15),
                sell(9, ModFluids.CHILI_OIL.bottle().get(), 1, 12, 15),
                sell(10, ModFluids.FISH_SAUCE.bottle().get(), 1, 12, 15),
                sell(12, ModItems.GRILL_STOVE.get(), 1, 6, 15)
        });
        // Vanilla samples up to two listings. A single master listing is always selected.
        levels.put(5, new ItemListing[] { sell(10, ModItems.CANNED_YELLOW_PEACH.get(), 1, 12, 30) });
        return levels;
    }
}
