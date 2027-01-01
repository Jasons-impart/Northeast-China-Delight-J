package com.gunmu.northeast_china_delight.common.villager;

import net.minecraftforge.eventbus.api.IEventBus;

/** 统一挂载模组所有村民与流浪商人交易监听器。 */
public final class ModVillagerTrades {
    private ModVillagerTrades() {
    }

    public static void register(IEventBus forgeBus) {
        forgeBus.addListener(SideDishMerchantTrades::addTrades);
        forgeBus.addListener(ModFarmerTrades::addTrades);
        forgeBus.addListener(ModButcherTrades::addTrades);
        forgeBus.addListener(ModFishermanTrades::addTrades);
        forgeBus.addListener(ModToolsmithTrades::addTrades);
        forgeBus.addListener(ModCartographerTrades::addTrades);
        forgeBus.addListener(ModWandererTrades::addTrades);
    }
}
