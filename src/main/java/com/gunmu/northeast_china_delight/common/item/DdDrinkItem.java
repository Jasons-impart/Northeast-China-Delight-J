package com.gunmu.northeast_china_delight.common.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import vectorwing.farmersdelight.common.item.DrinkableItem;

public class DdDrinkItem extends DrinkableItem {
    public DdDrinkItem(Properties properties) {
        super(properties, false);
    }

    @Override
    public ICapabilityProvider initCapabilities(
            ItemStack stack, CompoundTag nbt) {
        return new SeasoningContainerItem.Handler(stack);
    }
}
