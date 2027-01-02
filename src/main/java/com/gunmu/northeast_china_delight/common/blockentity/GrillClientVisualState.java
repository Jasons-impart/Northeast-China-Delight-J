package com.gunmu.northeast_china_delight.common.blockentity;

import com.gunmu.northeast_china_delight.api.recipe.IGrillRecipe;
import com.gunmu.northeast_china_delight.api.recipe.IGrillRecipe.CookVisual;
import com.gunmu.northeast_china_delight.common.crafting.GrillSeasoningManager;
import com.gunmu.northeast_china_delight.common.crafting.StationRecipes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * 烧烤炉客户端渲染缓存与动画状态（绝不在 render() 每帧查询 RecipeManager 或 Ingredient.getItems()）。
 */
final class GrillClientVisualState {
    private static int clientRecipeEpoch = 0;

    private int cachedRecipeEpoch = -1;
    private boolean clientInitialized;
    private final ItemStack[] cachedPreview = {ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};
    private final CookVisual[] cachedVisual = {CookVisual.TINT, CookVisual.TINT, CookVisual.TINT, CookVisual.TINT};
    @SuppressWarnings("unchecked")
    private final List<ItemStack>[] cachedNextStepIcons = new List[]{List.of(), List.of(), List.of(), List.of()};
    @SuppressWarnings("unchecked")
    private final List<List<ItemStack>>[] cachedBonusIconGroups = new List[]{List.of(), List.of(), List.of(), List.of()};
    private final int[] cachedStepDone = new int[GrillStoveBlockEntity.SLOT_COUNT];
    private final int[] cachedStepTotal = new int[GrillStoveBlockEntity.SLOT_COUNT];
    private final boolean[] prevFlipped = new boolean[GrillStoveBlockEntity.SLOT_COUNT];
    private final long[] flipAnimStart = {-100L, -100L, -100L, -100L};
    private final boolean[] prevClampOpen = new boolean[GrillStoveBlockEntity.SLOT_COUNT];
    private final long[] clampAnimStart = {-100L, -100L, -100L, -100L};

    static void invalidateRecipeCache() {
        clientRecipeEpoch++;
    }

    void onSyncRead(@Nullable Level level, GrillSlot[] slots, ItemStackHandler inventory, boolean update) {
        long now = level != null ? level.getGameTime() : 0L;
        for (int i = 0; i < GrillStoveBlockEntity.SLOT_COUNT; i++) {
            boolean flipped = slots[i].isFlipped();
            boolean clampOpen = slots[i].isClampPrimary() && inventory.getStackInSlot(i).isEmpty();
            if (update && level != null && level.isClientSide && clientInitialized) {
                if (flipped != prevFlipped[i] && !inventory.getStackInSlot(i).isEmpty()) {
                    flipAnimStart[i] = now;
                }
                if (clampOpen != prevClampOpen[i] && slots[i].isClampPrimary()) {
                    clampAnimStart[i] = now;
                }
            }
            prevFlipped[i] = flipped;
            prevClampOpen[i] = clampOpen;
        }
        if (level != null && level.isClientSide) {
            clientInitialized = true;
            cachedRecipeEpoch = -1;
            refreshPreviewCache(level, slots, inventory);
        }
    }

    ItemStack getPreviewOutput(@Nullable Level level, GrillSlot[] slots, ItemStackHandler inventory, int index) {
        ensurePreviewCache(level, slots, inventory);
        return cachedPreview[index];
    }

    CookVisual getCookVisual(@Nullable Level level, GrillSlot[] slots, ItemStackHandler inventory, int index) {
        ensurePreviewCache(level, slots, inventory);
        return cachedVisual[index];
    }

    List<ItemStack> getNextStepIcons(@Nullable Level level, GrillSlot[] slots, ItemStackHandler inventory, int index) {
        ensurePreviewCache(level, slots, inventory);
        return cachedNextStepIcons[index];
    }

    List<List<ItemStack>> getBonusIconGroups(@Nullable Level level, GrillSlot[] slots, ItemStackHandler inventory,
            int index) {
        ensurePreviewCache(level, slots, inventory);
        return cachedBonusIconGroups[index];
    }

    int getStepDone(@Nullable Level level, GrillSlot[] slots, ItemStackHandler inventory, int index) {
        ensurePreviewCache(level, slots, inventory);
        return cachedStepDone[index];
    }

    int getStepTotal(@Nullable Level level, GrillSlot[] slots, ItemStackHandler inventory, int index) {
        ensurePreviewCache(level, slots, inventory);
        return cachedStepTotal[index];
    }

    float getFlipRotationDegrees(GrillSlot slot, int index, long gameTime, float partialTick) {
        float target = slot.isFlipped() ? 180.0F : 0.0F;
        float elapsed = (gameTime - flipAnimStart[index]) + partialTick;
        if (elapsed < 0.0F || elapsed >= GrillStoveBlockEntity.FLIP_ANIM_TICKS) {
            return target;
        }
        float t = smoothstep(elapsed / GrillStoveBlockEntity.FLIP_ANIM_TICKS);
        float start = slot.isFlipped() ? 0.0F : 180.0F;
        return Mth.lerp(t, start, target);
    }

    float getFlipHeightOffset(int index, long gameTime, float partialTick) {
        float elapsed = (gameTime - flipAnimStart[index]) + partialTick;
        if (elapsed < 0.0F || elapsed >= GrillStoveBlockEntity.FLIP_ANIM_TICKS) {
            return 0.0F;
        }
        float t = elapsed / GrillStoveBlockEntity.FLIP_ANIM_TICKS;
        return Mth.sin(t * Mth.PI) * 0.28F;
    }

    float getClampOpenAngle(GrillSlot slot, ItemStack stack, int index, long gameTime, float partialTick) {
        boolean open = slot.isClampPrimary() && stack.isEmpty();
        float target = open ? GrillStoveBlockEntity.CLAMP_OPEN_DEGREES : 0.0F;
        float elapsed = (gameTime - clampAnimStart[index]) + partialTick;
        if (elapsed < 0.0F || elapsed >= GrillStoveBlockEntity.CLAMP_ANIM_TICKS) {
            return target;
        }
        float t = smoothstep(elapsed / GrillStoveBlockEntity.CLAMP_ANIM_TICKS);
        float start = open ? 0.0F : GrillStoveBlockEntity.CLAMP_OPEN_DEGREES;
        return Mth.lerp(t, start, target);
    }

    private void ensurePreviewCache(@Nullable Level level, GrillSlot[] slots, ItemStackHandler inventory) {
        if (cachedRecipeEpoch != clientRecipeEpoch && level != null && level.isClientSide) {
            refreshPreviewCache(level, slots, inventory);
        }
    }

    private void refreshPreviewCache(Level level, GrillSlot[] slots, ItemStackHandler inventory) {
        cachedRecipeEpoch = clientRecipeEpoch;
        if (!level.isClientSide) {
            return;
        }
        var recipes = level.getRecipeManager();
        for (int i = 0; i < GrillStoveBlockEntity.SLOT_COUNT; i++) {
            cachedPreview[i] = ItemStack.EMPTY;
            cachedVisual[i] = CookVisual.TINT;
            cachedNextStepIcons[i] = List.of();
            cachedBonusIconGroups[i] = List.of();
            cachedStepDone[i] = 0;
            cachedStepTotal[i] = 0;

            GrillSlot slot = slots[i];
            if (!slot.isPrimary()) {
                continue;
            }
            ItemStack base = inventory.getStackInSlot(i);
            if (base.isEmpty()) {
                continue;
            }

            List<ResourceLocation> bonus = slot.getBonusSeasonings();
            if (!bonus.isEmpty()) {
                List<List<ItemStack>> groups = new ArrayList<>(bonus.size());
                for (ResourceLocation id : bonus) {
                    List<ItemStack> display = GrillSeasoningManager.getDisplayItems(id);
                    if (!display.isEmpty()) {
                        groups.add(display);
                    }
                }
                cachedBonusIconGroups[i] = List.copyOf(groups);
            }

            if (slot.isFinished()) {
                continue;
            }
            boolean onClamp = slot.isClampPrimary();
            List<ItemStack> applied = slot.getAppliedSeasonings();
            IGrillRecipe matched = null;
            for (IGrillRecipe recipe : recipes.getAllRecipesFor(StationRecipes.GRILL.get())) {
                boolean mountOk = onClamp ? recipe.getMount().supportsClamp() : recipe.getMount().supportsSkewer();
                if (mountOk && recipe.acceptsPrefix(base, applied)) {
                    matched = recipe;
                    break;
                }
            }
            if (matched != null) {
                cachedPreview[i] = matched.getResultItem(level.registryAccess()).copy();
                cachedVisual[i] = matched.getCookVisual();
                int totalSteps = matched.getSteps().size();
                if (totalSteps > 0) {
                    cachedStepDone[i] = applied.size();
                    cachedStepTotal[i] = totalSteps;
                    if (applied.size() < totalSteps) {
                        List<ItemStack> icons = new ArrayList<>();
                        var trial = new ArrayList<>(applied);
                        trial.add(ItemStack.EMPTY);
                        var steps = matched.isOrdered()
                                ? List.of(matched.getSteps().get(applied.size()))
                                : matched.getSteps();
                        for (var step : steps) {
                            for (var candidate : step.getItems()) {
                                trial.set(applied.size(), candidate);
                                if (matched.isOrdered() || applied.isEmpty() || matched.acceptsPrefix(base, trial)) {
                                    icons.add(candidate.copyWithCount(1));
                                    break;
                                }
                            }
                        }
                        if (!icons.isEmpty()) {
                            cachedNextStepIcons[i] = List.copyOf(icons);
                        }
                    }
                }
            } else if (onClamp && applied.isEmpty()) {
                var fallback = recipes.getRecipeFor(RecipeType.CAMPFIRE_COOKING,
                        new SimpleContainer(base), level).orElse(null);
                if (fallback != null) {
                    cachedPreview[i] = fallback.getResultItem(level.registryAccess()).copy();
                    cachedVisual[i] = CookVisual.TINT;
                }
            }
        }
    }

    private static float smoothstep(float t) {
        float c = Mth.clamp(t, 0.0F, 1.0F);
        return c * c * (3.0F - 2.0F * c);
    }
}
