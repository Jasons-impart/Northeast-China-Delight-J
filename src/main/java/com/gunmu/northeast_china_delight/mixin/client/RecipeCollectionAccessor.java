package com.gunmu.northeast_china_delight.mixin.client;

import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;

/** 暴露 RecipeCollection 的可合成集合，供大铁锅配方书按流体槽与背包流体容器精修过滤结果。 */
@Mixin(RecipeCollection.class)
public interface RecipeCollectionAccessor {
    @Accessor("craftable")
    Set<Recipe<?>> ncd$getCraftable();
}
