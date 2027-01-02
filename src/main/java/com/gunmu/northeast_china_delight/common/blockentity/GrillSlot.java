package com.gunmu.northeast_china_delight.common.blockentity;

import com.gunmu.northeast_china_delight.api.recipe.IGrillRecipe;
import com.gunmu.northeast_china_delight.api.recipe.IGrillRecipe.MountType;
import com.gunmu.northeast_china_delight.common.crafting.GrillSeasoningNbt;
import com.gunmu.northeast_china_delight.common.crafting.StationRecipes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 单个烤位状态机：
 * <ul>
 *   <li>支持直架烤串（占 1 位）与烤网夹（主槽 + 从槽占相邻 2 位）；</li>
 *   <li>支持正反两面独立计时（{@code sideATicks} / {@code sideBTicks}），允许随时提前翻面不丢进度、无惩罚；</li>
 *   <li>支持特色菜必选原料步骤与数据驱动自由调料（最多 3 种，字典序去重）。</li>
 * </ul>
 */
public final class GrillSlot {
    public enum SlotRole {
        EMPTY,
        SINGLE,
        CLAMP_PRIMARY,
        CLAMP_SECONDARY
    }

    private SlotRole role = SlotRole.EMPTY;
    private final List<ItemStack> applied = new ArrayList<>();
    private final List<ResourceLocation> bonusSeasonings = new ArrayList<>();
    @Nullable
    private Recipe<?> target;
    private int duration;
    private int sideATicks;
    private int sideBTicks;
    private boolean flipped;
    private boolean waitingFlip;
    private boolean resolved;
    private boolean done;
    private boolean allowSeasoning = true;

    // 仅在状态跃迁时更新的同步锚点，用于客户端零高频发包推算实时熟度进度。
    private int syncSideA;
    private int syncSideB;
    private int syncDuration;
    private long syncGameTime;

    public SlotRole getRole() {
        return role;
    }

    void setRole(SlotRole role) {
        this.role = role;
    }

    public boolean isFinished() {
        return done;
    }

    public boolean isFlipped() {
        return flipped;
    }

    public boolean isWaitingFlip() {
        return waitingFlip;
    }

    public int getSideATicks() {
        return sideATicks;
    }

    public int getSideBTicks() {
        return sideBTicks;
    }

    public int getHalfDuration() {
        return duration <= 0 ? 0 : Math.max(1, (duration + 1) / 2);
    }

    public int getDuration() {
        return duration;
    }

    public boolean allowsSeasoning() {
        return allowSeasoning;
    }

    public List<ItemStack> getAppliedSeasonings() {
        return applied.stream().map(ItemStack::copy).toList();
    }

    public List<ResourceLocation> getBonusSeasonings() {
        return List.copyOf(bonusSeasonings);
    }

    boolean isClampPrimary() {
        return role == SlotRole.CLAMP_PRIMARY;
    }

    boolean isClampSecondary() {
        return role == SlotRole.CLAMP_SECONDARY;
    }

    boolean isPrimary() {
        return role == SlotRole.SINGLE || role == SlotRole.CLAMP_PRIMARY;
    }

    void markSyncAnchor(long gameTime) {
        syncSideA = sideATicks;
        syncSideB = sideBTicks;
        syncDuration = duration;
        syncGameTime = gameTime;
    }

    float getVisualCookProgress(long gameTime, float partialTick) {
        if (done) {
            return 1.0F;
        }
        int effectiveDuration = syncDuration > 0 ? syncDuration : duration;
        if (effectiveDuration <= 0) {
            return 0.0F;
        }
        int half = Math.max(1, (effectiveDuration + 1) / 2);
        float dt = waitingFlip ? 0.0F : Math.max(0.0F, (gameTime - syncGameTime) + partialTick);
        float effA = Math.min(half, syncSideA + (!flipped ? dt : 0.0F));
        float effB = Math.min(half, syncSideB + (flipped ? dt : 0.0F));
        float p = Mth.clamp((effA + effB) / (2.0F * half), 0.0F, 1.0F);
        // A 面烤满待翻面呈现明显半熟态（0.55），B 面烤满过渡至 0.95。
        return p <= 0.5F ? p * 1.1F : 0.55F + (p - 0.5F) * 0.8F;
    }

    float getCurrentSideRemainingSeconds(long gameTime, float partialTick) {
        int effectiveDuration = syncDuration > 0 ? syncDuration : duration;
        if (done || waitingFlip || effectiveDuration <= 0) {
            return 0.0F;
        }
        int half = Math.max(1, (effectiveDuration + 1) / 2);
        float dt = Math.max(0.0F, (gameTime - syncGameTime) + partialTick);
        float current = (!flipped ? syncSideA : syncSideB) + dt;
        return Math.max(0.0F, (half - current) / 20.0F);
    }

    boolean isOtherSideCooked() {
        int effectiveDuration = syncDuration > 0 ? syncDuration : duration;
        if (effectiveDuration <= 0) {
            return false;
        }
        int half = Math.max(1, (effectiveDuration + 1) / 2);
        int other = !flipped ? syncSideB : syncSideA;
        return other >= half;
    }

    float getCurrentSideProgress(long gameTime, float partialTick) {
        if (done) {
            return 1.0F;
        }
        int effectiveDuration = syncDuration > 0 ? syncDuration : duration;
        if (effectiveDuration <= 0) {
            return 0.0F;
        }
        if (waitingFlip) {
            return 1.0F;
        }
        int half = Math.max(1, (effectiveDuration + 1) / 2);
        float dt = Math.max(0.0F, (gameTime - syncGameTime) + partialTick);
        float current = (!flipped ? syncSideA : syncSideB) + dt;
        return Mth.clamp(current / half, 0.0F, 1.0F);
    }

    static boolean canAcceptBase(Level level, ItemStack stack, boolean onClamp) {
        ItemStack base = stack.copyWithCount(1);
        var recipes = level.getRecipeManager();
        for (IGrillRecipe recipe : recipes.getAllRecipesFor(StationRecipes.GRILL.get())) {
            if (!matchesMount(recipe.getMount(), onClamp)) {
                continue;
            }
            if (recipe.acceptsPrefix(base, List.of())) {
                return true;
            }
        }
        if (onClamp) {
            return recipes.getRecipeFor(RecipeType.CAMPFIRE_COOKING, new SimpleContainer(base), level).isPresent();
        }
        return false;
    }

    private static boolean matchesMount(MountType mount, boolean onClamp) {
        return onClamp ? mount.supportsClamp() : mount.supportsSkewer();
    }

    boolean resolve(Level level, ItemStack base, boolean onClamp) {
        target = null;
        duration = 0;
        allowSeasoning = true;
        resolved = true;
        boolean possible = false;
        int bestSteps = Integer.MAX_VALUE;
        IGrillRecipe bestComplete = null;
        IGrillRecipe fallbackPossible = null;

        for (IGrillRecipe recipe : level.getRecipeManager().getAllRecipesFor(StationRecipes.GRILL.get())) {
            if (!matchesMount(recipe.getMount(), onClamp)) {
                continue;
            }
            if (!recipe.acceptsPrefix(base, applied)) {
                continue;
            }
            possible = true;
            if (fallbackPossible == null) {
                fallbackPossible = recipe;
            }
            if (recipe.getSteps().size() == applied.size() && recipe.getSteps().size() < bestSteps) {
                bestSteps = recipe.getSteps().size();
                bestComplete = recipe;
            }
        }
        if (bestComplete != null) {
            target = bestComplete;
            duration = bestComplete.getCookingTicks();
            allowSeasoning = bestComplete.allowsSeasoning();
            updateWaitingFlip();
            return true;
        }
        if (fallbackPossible != null) {
            duration = fallbackPossible.getCookingTicks();
            allowSeasoning = fallbackPossible.allowsSeasoning();
        }
        if (onClamp && applied.isEmpty()) {
            var fallback = level.getRecipeManager().getRecipeFor(RecipeType.CAMPFIRE_COOKING,
                    new SimpleContainer(base), level).orElse(null);
            if (fallback != null) {
                target = fallback;
                duration = campfireCookTicks(fallback.getCookingTime());
                allowSeasoning = true;
                updateWaitingFlip();
                return true;
            }
        }
        updateWaitingFlip();
        return possible;
    }

    /** 营火回退配方在烧烤炉上的烤制时长：缩短为原时长的 2/3（如 600t -> 400t）。 */
    public static int campfireCookTicks(int campfireTicks) {
        return Math.max(2, Math.round(campfireTicks * 2.0F / 3.0F));
    }

    boolean season(Level level, ItemStack base, ItemStack held) {
        boolean onClamp = isClampPrimary();
        applied.add(held.copyWithCount(1));
        if (resolve(level, base, onClamp)) {
            return true;
        }
        applied.remove(applied.size() - 1);
        resolved = false;
        return false;
    }

    boolean addBonusSeasoning(Level level, ItemStack base, ResourceLocation id) {
        if (!resolved && level != null && !base.isEmpty()) {
            resolve(level, base, isClampPrimary());
        }
        if (!allowSeasoning || done || id == null) {
            return false;
        }
        if (bonusSeasonings.contains(id) || bonusSeasonings.size() >= GrillSeasoningNbt.MAX_SEASONINGS) {
            return false;
        }
        bonusSeasonings.add(id);
        bonusSeasonings.sort(Comparator.naturalOrder());
        return true;
    }

    boolean flip() {
        if (done) {
            return false;
        }
        flipped = !flipped;
        updateWaitingFlip();
        return true;
    }

    /**
     * 推进 1 tick。若状态跃迁（例如进入待翻面），通过 {@code stateChanged[0]} 通知外层同步客户端。
     */
    @Nullable
    Recipe<?> tick(Level level, ItemStack base, boolean[] stateChanged) {
        boolean onClamp = isClampPrimary();
        if (!resolved) {
            resolve(level, base, onClamp);
        }
        if (duration <= 0) {
            return null;
        }
        int half = getHalfDuration();
        boolean prevWaiting = waitingFlip;
        if (!flipped) {
            if (sideATicks < half) {
                sideATicks++;
            }
        } else {
            if (sideBTicks < half) {
                sideBTicks++;
            }
        }
        updateWaitingFlip();
        if (waitingFlip != prevWaiting) {
            stateChanged[0] = true;
        }
        if (target == null || sideATicks < half || sideBTicks < half) {
            return null;
        }
        // 结算前重新校验数据包，防止 reload 后使用过期配方引用。
        resolve(level, base, onClamp);
        half = getHalfDuration();
        if (target == null || sideATicks < half || sideBTicks < half) {
            return null;
        }
        return target;
    }

    private void updateWaitingFlip() {
        if (done || duration <= 0) {
            waitingFlip = false;
            return;
        }
        int half = getHalfDuration();
        waitingFlip = !flipped
                ? (sideATicks >= half && sideBTicks < half)
                : (sideBTicks >= half && sideATicks < half);
    }

    /**
     * 清空食材状态。若 {@code keepClamp} 为 true 且本槽是烤网夹主槽，则保留烤网夹占位。
     */
    void resetFood(boolean finished, boolean keepClamp) {
        done = finished;
        applied.clear();
        if (!finished) {
            bonusSeasonings.clear();
        }
        resolved = false;
        target = null;
        duration = 0;
        sideATicks = 0;
        sideBTicks = 0;
        syncSideA = 0;
        syncSideB = 0;
        syncDuration = 0;
        waitingFlip = false;
        allowSeasoning = true;
        if (!finished) {
            flipped = false;
            if (!keepClamp || role != SlotRole.CLAMP_PRIMARY) {
                role = SlotRole.EMPTY;
            }
        }
    }

    void resetAll() {
        done = false;
        applied.clear();
        bonusSeasonings.clear();
        resolved = false;
        target = null;
        duration = 0;
        sideATicks = 0;
        sideBTicks = 0;
        syncSideA = 0;
        syncSideB = 0;
        syncDuration = 0;
        syncGameTime = 0;
        flipped = false;
        waitingFlip = false;
        allowSeasoning = true;
        role = SlotRole.EMPTY;
    }

    void applyBonusToOutput(ItemStack output) {
        if (!bonusSeasonings.isEmpty()) {
            GrillSeasoningNbt.apply(output, bonusSeasonings);
        }
        bonusSeasonings.clear();
    }

    CompoundTag save(boolean update) {
        CompoundTag tag = new CompoundTag();
        tag.putString("Role", role.name());
        tag.putBoolean("Done", done);
        tag.putBoolean("Flipped", flipped);
        tag.putBoolean("WaitingFlip", waitingFlip);
        if (update) {
            tag.putInt("SyncSideA", syncSideA);
            tag.putInt("SyncSideB", syncSideB);
            tag.putInt("SyncDuration", syncDuration);
            tag.putLong("SyncTime", syncGameTime);
        } else {
            tag.putInt("SideA", sideATicks);
            tag.putInt("SideB", sideBTicks);
            tag.putInt("Duration", duration);
        }
        if (!applied.isEmpty()) {
            ListTag steps = new ListTag();
            applied.forEach(stack -> steps.add(stack.save(new CompoundTag())));
            tag.put("Steps", steps);
        }
        if (!bonusSeasonings.isEmpty()) {
            ListTag bonus = new ListTag();
            for (ResourceLocation id : bonusSeasonings) {
                bonus.add(StringTag.valueOf(id.toString()));
            }
            tag.put("Bonus", bonus);
        }
        return tag;
    }

    void load(CompoundTag tag, boolean update) {
        resetAll();
        if (tag.contains("Role", Tag.TAG_STRING)) {
            try {
                role = SlotRole.valueOf(tag.getString("Role"));
            } catch (IllegalArgumentException ignored) {
                role = SlotRole.EMPTY;
            }
        }
        done = tag.getBoolean("Done");
        flipped = tag.getBoolean("Flipped");
        waitingFlip = tag.getBoolean("WaitingFlip");
        if (update) {
            syncSideA = tag.getInt("SyncSideA");
            syncSideB = tag.getInt("SyncSideB");
            syncDuration = tag.getInt("SyncDuration");
            syncGameTime = tag.getLong("SyncTime");
            sideATicks = syncSideA;
            sideBTicks = syncSideB;
            duration = syncDuration;
        } else {
            sideATicks = tag.getInt("SideA");
            sideBTicks = tag.getInt("SideB");
            duration = tag.getInt("Duration");
            // 兼容旧存档 Elapsed 字段
            if (sideATicks == 0 && sideBTicks == 0 && tag.contains("Elapsed", Tag.TAG_INT)) {
                sideATicks = tag.getInt("Elapsed");
            }
            syncSideA = sideATicks;
            syncSideB = sideBTicks;
            syncDuration = duration;
        }
        for (Tag step : tag.getList("Steps", Tag.TAG_COMPOUND)) {
            applied.add(ItemStack.of((CompoundTag) step));
        }
        for (Tag idTag : tag.getList("Bonus", Tag.TAG_STRING)) {
            ResourceLocation id = ResourceLocation.tryParse(idTag.getAsString());
            if (id != null && !bonusSeasonings.contains(id) && bonusSeasonings.size() < GrillSeasoningNbt.MAX_SEASONINGS) {
                bonusSeasonings.add(id);
            }
        }
        bonusSeasonings.sort(Comparator.naturalOrder());
    }
}
