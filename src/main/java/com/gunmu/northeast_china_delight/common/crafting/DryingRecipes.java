package com.gunmu.northeast_china_delight.common.crafting;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

public final class DryingRecipes {
    public static final int MAX_RESULTS = 2;
    private static final Map<RecipeManager, CachedList> CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());

    private record CachedList(List<DryingDataRecipe> source, List<Recipe> sorted) {
    }

    private DryingRecipes() {
    }

    public static void clearCache() {
        CACHE.clear();
    }

    /** 按最大堆叠数拆分产物，避免在通用配方代码中依赖可选的 Create。 */
    static List<ItemStack> multipliedOutput(ItemStack in, ItemStack out) {
        List<ItemStack> stacks = new ArrayList<>();
        int total = in.getCount() * out.getCount();
        int max = Math.max(1, out.getMaxStackSize());
        while (total > 0) {
            int n = Math.min(max, total);
            stacks.add(out.copyWithCount(n));
            total -= n;
        }
        return stacks;
    }

    public static List<Recipe> all(RecipeManager manager) {
        List<DryingDataRecipe> current = manager.getAllRecipesFor(ModDryingRecipes.TYPE.get());
        CachedList cached = CACHE.get(manager);
        if (cached != null && cached.source().equals(current)) {
            return cached.sorted();
        }
        List<Recipe> recipes = new ArrayList<>();
        for (DryingDataRecipe entry : current) {
            Recipe recipe = entry.rule(entry.getId());
            if (recipe != null) {
                recipes.add(recipe);
            }
        }
        recipes.sort(Comparator.comparingInt(Recipe::priority).reversed()
                .thenComparing(recipe -> recipe.id().toString()));
        List<Recipe> sorted = List.copyOf(recipes);
        CACHE.put(manager, new CachedList(List.copyOf(current), sorted));
        return sorted;
    }

    @Nullable
    public static Recipe byInput(RecipeManager manager, ItemStack stack) {
        if (!stack.isEmpty()) {
            for (Recipe recipe : all(manager)) {
                if (recipe.input().test(stack)) {
                    return recipe;
                }
            }
        }
        return null;
    }

    public record Recipe(ResourceLocation id, int priority, Ingredient input, List<ItemStack> results) {
        public Recipe {
            results = results.stream().map(ItemStack::copy).toList();
        }

        public Recipe withId(ResourceLocation id) {
            return new Recipe(id, this.priority, this.input, this.results);
        }

        public List<ItemStack> process(ItemStack stack) {
            List<ItemStack> outputs = new ArrayList<>();
            if (!stack.isEmpty() && this.input.test(stack)) {
                for (ItemStack result : this.results) {
                    outputs.addAll(multipliedOutput(stack, result));
                }
            }
            return outputs;
        }
    }
}
