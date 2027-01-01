package com.gunmu.northeast_china_delight.integration.jei;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record DryingJeiRecipe(ResourceLocation id, List<ItemStack> ingredient, List<ItemStack> results) {
}
