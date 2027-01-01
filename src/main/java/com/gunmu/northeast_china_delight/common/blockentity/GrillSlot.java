package com.gunmu.northeast_china_delight.common.blockentity;

import com.gunmu.northeast_china_delight.api.recipe.IGrillRecipe;
import com.gunmu.northeast_china_delight.common.crafting.StationRecipes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/** The station stores the item. Recipe targets are resolved again after loading. */
final class GrillSlot {
    private final List<ItemStack> applied = new ArrayList<>();
    private Recipe<?> target;
    private int duration;
    private int elapsed;
    private boolean resolved;
    private boolean done;

    boolean isFinished() {
        return done;
    }

    List<ItemStack> getAppliedSeasonings() {
        return applied.stream().map(ItemStack::copy).toList();
    }

    static boolean canAcceptBase(Level level, ItemStack stack) {
        ItemStack base = stack.copyWithCount(1);
        var recipes = level.getRecipeManager();
        for (IGrillRecipe recipe : recipes.getAllRecipesFor(StationRecipes.GRILL.get())) {
            if (recipe.acceptsPrefix(base, List.of())) {
                return true;
            }
        }
        return recipes.getRecipeFor(RecipeType.CAMPFIRE_COOKING, new SimpleContainer(base), level).isPresent();
    }

    boolean resolve(Level level, ItemStack base) {
        target = null;
        resolved = true;
        boolean possible = false;
        for (IGrillRecipe recipe : level.getRecipeManager().getAllRecipesFor(StationRecipes.GRILL.get())) {
            if (!recipe.acceptsPrefix(base, applied)) {
                continue;
            }
            possible = true;
            if (recipe.getSteps().size() == applied.size()) {
                target = recipe;
                duration = recipe.getCookingTicks();
                return true;
            }
        }
        if (applied.isEmpty()) {
            var fallback = level.getRecipeManager().getRecipeFor(RecipeType.CAMPFIRE_COOKING,
                    new SimpleContainer(base), level).orElse(null);
            if (fallback != null) {
                target = fallback;
                duration = fallback.getCookingTime();
                return true;
            }
        }
        return possible;
    }

    boolean season(Level level, ItemStack base, ItemStack held) {
        applied.add(held.copyWithCount(1));
        if (resolve(level, base)) {
            return true;
        }
        applied.remove(applied.size() - 1);
        resolved = false;
        return false;
    }

    Recipe<?> tick(Level level, ItemStack base) {
        if (!resolved) {
            resolve(level, base);
        }
        if (elapsed < Integer.MAX_VALUE) {
            elapsed++;
        }
        if (target == null || elapsed < duration) {
            return null;
        }
        // Revalidate against the current datapack before completing a cached recipe.
        resolve(level, base);
        if (target == null || elapsed < duration) {
            return null;
        }
        elapsed = 0;
        return target;
    }

    void reset(boolean finished) {
        done = finished;
        applied.clear();
        resolved = false;
        target = null;
        elapsed = 0;
    }

    CompoundTag save(boolean update) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("Done", done);
        if (!update) {
            tag.putInt("Elapsed", elapsed);
        }
        if (!applied.isEmpty()) {
            ListTag steps = new ListTag();
            applied.forEach(stack -> steps.add(stack.save(new CompoundTag())));
            tag.put("Steps", steps);
        }
        return tag;
    }

    void load(CompoundTag tag) {
        reset(tag.getBoolean("Done"));
        elapsed = tag.getInt("Elapsed");
        for (Tag step : tag.getList("Steps", Tag.TAG_COMPOUND)) {
            applied.add(ItemStack.of((CompoundTag) step));
        }
    }
}
