package com.gunmu.northeast_china_delight.common.villager;

import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.BasicItemListing;

/** 买卖方向以村民为准。 */
final class TradeHelpers {
    static final float DEFAULT_PRICE_MULTIPLIER = 0.05F;

    private TradeHelpers() {
    }

    static VillagerTrades.ItemListing sell(int emeralds, Item item, int count, int maxUses, int xp) {
        // 四参数 BasicItemListing 的默认价格倍率为 1.0，容易使折扣价降到一颗绿宝石。
        return new BasicItemListing(emeralds, new ItemStack(item, count), maxUses, xp, DEFAULT_PRICE_MULTIPLIER);
    }

    static VillagerTrades.ItemListing sellBlock(int emeralds, Block block, int count, int maxUses, int xp) {
        return new BasicItemListing(emeralds, new ItemStack(block, count), maxUses, xp, DEFAULT_PRICE_MULTIPLIER);
    }

    static VillagerTrades.ItemListing buy(Item item, int count, int maxUses, int xp) {
        return new BasicItemListing(new ItemStack(item, count),
                new ItemStack(Items.EMERALD), maxUses, xp, DEFAULT_PRICE_MULTIPLIER);
    }

    static VillagerTrades.ItemListing buyBlock(Block block, int count, int maxUses, int xp) {
        return new BasicItemListing(new ItemStack(block, count),
                new ItemStack(Items.EMERALD), maxUses, xp, DEFAULT_PRICE_MULTIPLIER);
    }
}
