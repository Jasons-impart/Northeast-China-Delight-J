package com.gunmu.northeast_china_delight.common.crafting;

import com.gunmu.northeast_china_delight.api.mechanic.FluidItemResolverRegistry;
import com.gunmu.northeast_china_delight.api.recipe.FluidInput;
import com.gunmu.northeast_china_delight.api.recipe.StationInput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 大铁锅烹饪配方解析器：
 * - 优先匹配本模组 {@link BigPotRecipe}，未命中时兼容 Farmer's Delight {@link CookingPotRecipe}。
 * - 严格流体匹配：干烧配方要求左侧流体槽为空；含流体配方统一走左侧流体槽（不兼容直接把基底流体容器放进 3×2 输入槽）。
 * - 支持物品 Tag / 多流体 Tag / 混合 Tag 防误伤，多流体配方选取总用量最大的流体作为基底、其余小流体量容器归为固体物品槽。
 */
public final class BigPotCookingCompat {
    private BigPotCookingCompat() {
    }

    public record ResolvedRecipe(
            ResourceLocation id,
            int cookTime,
            ItemStack result,
            ItemStack servingContainer,
            FluidStack fluidToDrain,
            boolean fromFarmersDelight
    ) {
    }

    /** 配方拆解结果：solidIngredients 进入 3×2 槽，explicitFluid 或 baseFluidCandidates 走左侧流体槽。 */
    public record RecipeAnalysis(
            List<Ingredient> solidIngredients,
            @Nullable FluidInput explicitFluid,
            Map<Fluid, Integer> baseFluidCandidates
    ) {
        public boolean hasBaseFluid() {
            return explicitFluid != null || !baseFluidCandidates.isEmpty();
        }

        public boolean matchesFluidType(Fluid fluid) {
            if (fluid == Fluids.EMPTY) {
                return false;
            }
            if (explicitFluid != null) {
                return explicitFluid.test(new FluidStack(fluid, explicitFluid.amount()));
            }
            for (Fluid candidate : baseFluidCandidates.keySet()) {
                if (candidate.isSame(fluid)) {
                    return true;
                }
            }
            return false;
        }

        /** 返回指定流体作为基底时需要消耗的 mB 数；不匹配返回 -1。 */
        public int requiredAmountFor(FluidStack stack) {
            if (stack.isEmpty()) {
                return -1;
            }
            if (explicitFluid != null) {
                return explicitFluid.test(new FluidStack(stack.getFluid(), explicitFluid.amount()))
                        ? explicitFluid.amount() : -1;
            }
            for (Map.Entry<Fluid, Integer> entry : baseFluidCandidates.entrySet()) {
                if (entry.getKey().isSame(stack.getFluid())) {
                    return entry.getValue();
                }
            }
            return -1;
        }

        public int requiredAmountForFluid(Fluid fluid) {
            if (fluid == Fluids.EMPTY) {
                return -1;
            }
            return requiredAmountFor(new FluidStack(fluid, Math.max(1, explicitFluid != null ? explicitFluid.amount() : 1)));
        }
    }

    /** 将 {@link BigPotRecipe} 或 {@link CookingPotRecipe} 拆解为固体原料与基底流体需求。 */
    public static RecipeAnalysis analyzeRecipe(Level level, Recipe<?> recipe, FluidStack preferredTankFluid) {
        if (recipe instanceof BigPotRecipe bigPot) {
            return new RecipeAnalysis(List.copyOf(bigPot.getIngredients()), bigPot.getInputFluid(), Map.of());
        }
        if (recipe instanceof CookingPotRecipe cooking) {
            return analyzeCookingPot(level, cooking, preferredTankFluid);
        }
        return new RecipeAnalysis(List.copyOf(recipe.getIngredients()), null, Map.of());
    }

    private static RecipeAnalysis analyzeCookingPot(Level level, CookingPotRecipe recipe, FluidStack preferredTankFluid) {
        List<Ingredient> solid = new ArrayList<>();
        List<FluidIngredientEntry> fluidEntries = new ArrayList<>();
        List<Ingredient> all = recipe.getIngredients();
        for (int i = 0; i < all.size(); i++) {
            Ingredient ing = all.get(i);
            Map<Fluid, Integer> options = FluidItemResolverRegistry.resolveIngredientFluids(level, ing);
            if (options.isEmpty()) {
                solid.add(ing);
            } else {
                fluidEntries.add(new FluidIngredientEntry(ing, options, i));
            }
        }
        if (fluidEntries.isEmpty()) {
            return new RecipeAnalysis(List.copyOf(solid), null, Map.of());
        }
        if (fluidEntries.size() == 1) {
            return new RecipeAnalysis(List.copyOf(solid), null, fluidEntries.get(0).options());
        }

        // 多流体容器原料：按每种流体累加可覆盖的总最小用量，选总量最多者作为基底流体
        Map<Fluid, FluidAggregate> aggregates = new LinkedHashMap<>();
        for (int eIdx = 0; eIdx < fluidEntries.size(); eIdx++) {
            FluidIngredientEntry entry = fluidEntries.get(eIdx);
            for (Map.Entry<Fluid, Integer> opt : entry.options().entrySet()) {
                Fluid fluid = opt.getKey();
                int amount = opt.getValue();
                FluidAggregate agg = aggregates.computeIfAbsent(fluid, f -> new FluidAggregate(entry.orderIndex()));
                agg.totalAmount += amount;
                agg.coveredIndices.add(eIdx);
                agg.firstOrder = Math.min(agg.firstOrder, entry.orderIndex());
            }
        }

        Fluid bestFluid = null;
        FluidAggregate bestAgg = null;
        for (Map.Entry<Fluid, FluidAggregate> e : aggregates.entrySet()) {
            Fluid fluid = e.getKey();
            FluidAggregate agg = e.getValue();
            if (bestAgg == null || isBetterBaseFluid(fluid, agg, bestFluid, bestAgg, preferredTankFluid)) {
                bestFluid = fluid;
                bestAgg = agg;
            }
        }

        List<Integer> covered = bestAgg.coveredIndices;
        // 基底流体候选集：包含覆盖同一组原料的所有流体（保留多流体 Tag 兼容性）
        Map<Fluid, Integer> baseCandidates = new LinkedHashMap<>();
        for (Map.Entry<Fluid, FluidAggregate> e : aggregates.entrySet()) {
            if (e.getValue().coveredIndices.equals(covered)) {
                baseCandidates.put(e.getKey(), e.getValue().totalAmount);
            }
        }
        if (baseCandidates.isEmpty()) {
            baseCandidates.put(bestFluid, bestAgg.totalAmount);
        }

        // 未被基底流体覆盖的其余较小流体量容器划回固体物品槽
        for (int i = 0; i < fluidEntries.size(); i++) {
            if (!covered.contains(i)) {
                solid.add(fluidEntries.get(i).ingredient());
            }
        }
        return new RecipeAnalysis(List.copyOf(solid), null, Map.copyOf(baseCandidates));
    }

    private static boolean isBetterBaseFluid(Fluid candidate, FluidAggregate agg,
            Fluid current, FluidAggregate currentAgg, FluidStack preferredTankFluid) {
        if (agg.totalAmount != currentAgg.totalAmount) {
            return agg.totalAmount > currentAgg.totalAmount;
        }
        boolean candPref = !preferredTankFluid.isEmpty() && candidate.isSame(preferredTankFluid.getFluid());
        boolean currPref = !preferredTankFluid.isEmpty() && current.isSame(preferredTankFluid.getFluid());
        if (candPref != currPref) {
            return candPref;
        }
        boolean candWater = candidate.isSame(Fluids.WATER);
        boolean currWater = current.isSame(Fluids.WATER);
        if (candWater != currWater) {
            return candWater;
        }
        return agg.firstOrder < currentAgg.firstOrder;
    }

    /** 查找当前输入匹配的配方（本模组大铁锅配方优先，其次兼容 FD 厨锅配方）。 */
    public static Optional<ResolvedRecipe> find(Level level, StationInput input) {
        if (level == null) {
            return Optional.empty();
        }
        Optional<BigPotRecipe> bigPot = level.getRecipeManager()
                .getRecipeFor(StationRecipes.BIG_POT.get(), input, level);
        if (bigPot.isPresent()) {
            return Optional.of(fromBigPot(level, bigPot.get(), input));
        }
        for (CookingPotRecipe cooking : level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.COOKING.get())) {
            Optional<ResolvedRecipe> resolved = tryResolveCookingPot(level, cooking, input);
            if (resolved.isPresent()) {
                return resolved;
            }
        }
        return Optional.empty();
    }

    /** 按配方 ID 精确重验当前输入是否仍可完成该配方。 */
    public static Optional<ResolvedRecipe> byId(Level level, ResourceLocation id, StationInput input) {
        if (level == null || id == null) {
            return Optional.empty();
        }
        var opt = level.getRecipeManager().byKey(id);
        if (opt.isEmpty()) {
            return Optional.empty();
        }
        var recipe = opt.get();
        if (recipe instanceof BigPotRecipe bigPot) {
            if (!bigPot.matches(input, level)) {
                return Optional.empty();
            }
            return Optional.of(fromBigPot(level, bigPot, input));
        }
        if (recipe instanceof CookingPotRecipe cooking) {
            return tryResolveCookingPot(level, cooking, input);
        }
        return Optional.empty();
    }

    /** 供菜单 recipeMatches() 调用，判断指定 FD 厨锅配方是否匹配当前输入（严格流体槽校验）。 */
    public static boolean matches(CookingPotRecipe recipe, StationInput input, Level level) {
        return tryResolveCookingPot(level, recipe, input).isPresent();
    }

    private static ResolvedRecipe fromBigPot(Level level, BigPotRecipe recipe, StationInput input) {
        FluidInput fluidInput = recipe.getInputFluid();
        FluidStack toDrain = FluidStack.EMPTY;
        if (fluidInput != null && !input.getFluid().isEmpty()) {
            toDrain = new FluidStack(input.getFluid().getFluid(), fluidInput.amount());
        }
        return new ResolvedRecipe(
                recipe.getId(),
                recipe.getCookingTicks(),
                recipe.getResultItem(level.registryAccess()),
                recipe.getServingContainer(),
                toDrain,
                false
        );
    }

    private static Optional<ResolvedRecipe> tryResolveCookingPot(Level level, CookingPotRecipe recipe,
            StationInput input) {
        FluidStack tankFluid = input.getFluid();
        RecipeAnalysis analysis = analyzeCookingPot(level, recipe, tankFluid);

        List<ItemStack> slotItems = new ArrayList<>();
        for (int i = 0; i < input.getContainerSize(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty()) {
                slotItems.add(stack);
            }
        }
        if (slotItems.size() != analysis.solidIngredients().size()
                || !StationRecipe.subset(slotItems, analysis.solidIngredients())) {
            return Optional.empty();
        }

        FluidStack toDrain = FluidStack.EMPTY;
        if (!analysis.hasBaseFluid()) {
            // 干烧配方要求左侧流体槽必须为空
            if (!tankFluid.isEmpty()) {
                return Optional.empty();
            }
        } else {
            if (tankFluid.isEmpty()) {
                return Optional.empty();
            }
            int drainAmount = analysis.requiredAmountFor(tankFluid);
            if (drainAmount <= 0 || tankFluid.getAmount() < drainAmount) {
                return Optional.empty();
            }
            toDrain = new FluidStack(tankFluid.getFluid(), drainAmount);
        }

        return Optional.of(new ResolvedRecipe(
                recipe.getId(),
                scaleCookingPotTime(recipe.getCookTime()),
                recipe.getResultItem(level.registryAccess()),
                recipe.getOutputContainer(),
                toDrain,
                true
        ));
    }

    /** 大灶火力更旺，继承自 Farmer's Delight 厨锅的配方在大铁锅中按 0.75 倍耗时（加快 25%，最低 20 tick）烹饪。 */
    public static int scaleCookingPotTime(int fdCookTicks) {
        return Math.max(20, Math.round(fdCookTicks * 0.75F));
    }

    private record FluidIngredientEntry(Ingredient ingredient, Map<Fluid, Integer> options, int orderIndex) {
    }

    private static final class FluidAggregate {
        int totalAmount;
        int firstOrder;
        final List<Integer> coveredIndices = new ArrayList<>();

        FluidAggregate(int firstOrder) {
            this.firstOrder = firstOrder;
        }
    }
}
