package com.gunmu.northeast_china_delight.api.mechanic;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 含流体物品容器的线程安全解析扩展点。
 * 按 priority 升序（其次按 id 字典序）查询，支持 Forge 流体能力、内置容器、Create 倾倒/注液配方及第三方扩展。
 */
public final class FluidItemResolverRegistry {
    public static final int DEFAULT_PRIORITY = 500;

    public record ContainedFluid(FluidStack fluid, ItemStack emptyContainer) {
        public ContainedFluid {
            fluid = Objects.requireNonNull(fluid).copy();
            emptyContainer = Objects.requireNonNull(emptyContainer).copy();
        }

        @Override
        public FluidStack fluid() {
            return fluid.copy();
        }

        @Override
        public ItemStack emptyContainer() {
            return emptyContainer.copy();
        }
    }

    public record FillResult(int drainAmount, ItemStack filledContainer) {
        public FillResult {
            if (drainAmount <= 0) {
                throw new IllegalArgumentException("drainAmount must be positive: " + drainAmount);
            }
            filledContainer = Objects.requireNonNull(filledContainer).copy();
        }

        @Override
        public ItemStack filledContainer() {
            return filledContainer.copy();
        }
    }

    @FunctionalInterface
    public interface Resolver {
        Optional<ContainedFluid> resolveContained(Level level, ItemStack stack);

        default Optional<FillResult> resolveFill(Level level, ItemStack emptyStack, FluidStack availableFluid) {
            return Optional.empty();
        }
    }

    private record Entry(ResourceLocation id, int priority, Resolver resolver) {
    }

    private static final Comparator<Entry> ENTRY_ORDER =
            Comparator.comparingInt(Entry::priority).thenComparing(Entry::id);

    private static final ConcurrentHashMap<ResourceLocation, Entry> RESOLVERS = new ConcurrentHashMap<>();

    private FluidItemResolverRegistry() {
    }

    public static boolean register(ResourceLocation id, Resolver resolver) {
        return register(id, DEFAULT_PRIORITY, resolver);
    }

    public static boolean register(ResourceLocation id, int priority, Resolver resolver) {
        RESOLVERS.put(Objects.requireNonNull(id),
                new Entry(id, priority, Objects.requireNonNull(resolver)));
        return true;
    }

    public static boolean unregister(ResourceLocation id) {
        return id != null && RESOLVERS.remove(id) != null;
    }

    private static List<Entry> orderedEntries() {
        return RESOLVERS.values().stream().sorted(ENTRY_ORDER).toList();
    }

    /** 解析单个物品盛有的流体与倒空后的容器。 */
    public static Optional<ContainedFluid> resolveContained(@Nullable Level level, ItemStack stack) {
        if (level == null || stack.isEmpty()) {
            return Optional.empty();
        }
        ItemStack single = stack.copyWithCount(1);
        for (Entry entry : orderedEntries()) {
            Optional<ContainedFluid> result = entry.resolver().resolveContained(level, single);
            if (result.isPresent() && !result.get().fluid().isEmpty()) {
                return result;
            }
        }
        return Optional.empty();
    }

    /** 尝试用 {@code availableFluid} 灌满单个空容器。 */
    public static Optional<FillResult> resolveFill(@Nullable Level level, ItemStack emptyStack,
            FluidStack availableFluid) {
        if (level == null || emptyStack.isEmpty() || availableFluid.isEmpty()) {
            return Optional.empty();
        }
        ItemStack single = emptyStack.copyWithCount(1);
        FluidStack fluidCopy = availableFluid.copy();
        for (Entry entry : orderedEntries()) {
            Optional<FillResult> result = entry.resolver().resolveFill(level, single, fluidCopy);
            if (result.isPresent() && result.get().drainAmount() > 0
                    && result.get().drainAmount() <= availableFluid.getAmount()
                    && !result.get().filledContainer().isEmpty()) {
                return result;
            }
        }
        return Optional.empty();
    }

    /**
     * 解析原料中全部候选项的流体映射（{@code Fluid -> 最小用量}）。
     * 若存在任何非空候选项不含流体（混合 Tag），则返回空映射，避免误伤纯固体物品。
     */
    public static Map<Fluid, Integer> resolveIngredientFluids(@Nullable Level level, @Nullable Ingredient ingredient) {
        if (level == null || ingredient == null || ingredient.isEmpty()) {
            return Map.of();
        }
        ItemStack[] candidates = ingredient.getItems();
        if (candidates.length == 0) {
            return Map.of();
        }
        Map<Fluid, Integer> result = new LinkedHashMap<>();
        boolean sawNonEmpty = false;
        for (ItemStack candidate : candidates) {
            if (candidate.isEmpty()) {
                continue;
            }
            sawNonEmpty = true;
            Optional<ContainedFluid> contained = resolveContained(level, candidate);
            if (contained.isEmpty() || contained.get().fluid().isEmpty()) {
                return Map.of();
            }
            FluidStack fluid = contained.get().fluid();
            result.merge(fluid.getFluid(), fluid.getAmount(), Math::min);
        }
        return sawNonEmpty && !result.isEmpty() ? Map.copyOf(result) : Map.of();
    }

    /** 在全部纯流体候选项中查找与 {@code tankFluid} 匹配的最小流体量。 */
    public static FluidStack findMinMatchingFluid(@Nullable Level level, @Nullable Ingredient ingredient,
            FluidStack tankFluid) {
        if (tankFluid.isEmpty()) {
            return FluidStack.EMPTY;
        }
        Map<Fluid, Integer> options = resolveIngredientFluids(level, ingredient);
        for (Map.Entry<Fluid, Integer> entry : options.entrySet()) {
            if (entry.getKey().isSame(tankFluid.getFluid())) {
                return new FluidStack(tankFluid.getFluid(), entry.getValue());
            }
        }
        return FluidStack.EMPTY;
    }

    public static boolean isFluidIngredient(@Nullable Level level, @Nullable Ingredient ingredient) {
        return !resolveIngredientFluids(level, ingredient).isEmpty();
    }
}
