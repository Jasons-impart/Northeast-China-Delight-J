package com.gunmu.northeast_china_delight.common.blockentity;

import com.gunmu.northeast_china_delight.api.event.GrillCookEvent;
import com.gunmu.northeast_china_delight.api.recipe.IGrillRecipe;
import com.gunmu.northeast_china_delight.api.recipe.IGrillRecipe.CookVisual;
import com.gunmu.northeast_china_delight.common.advancement.ModAdvancements;
import com.gunmu.northeast_china_delight.common.block.station.GrillStoveBlock;
import com.gunmu.northeast_china_delight.common.blockentity.GrillSlot.SlotRole;
import com.gunmu.northeast_china_delight.common.blockentity.base.AbstractStationBlockEntity;
import com.gunmu.northeast_china_delight.common.crafting.GrillSeasoning;
import com.gunmu.northeast_china_delight.common.crafting.GrillSeasoningManager;
import com.gunmu.northeast_china_delight.common.crafting.StationRecipes;
import com.gunmu.northeast_china_delight.common.registry.ModBlockEntities;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.items.IItemHandler;
import org.joml.Vector3f;
import vectorwing.farmersdelight.common.registry.ModSounds;

import java.util.ArrayList;
import java.util.List;

public final class GrillStoveBlockEntity extends AbstractStationBlockEntity {
    public static final int SLOT_COUNT = 4;
    public static final float FLIP_ANIM_TICKS = 8.0F;
    public static final float CLAMP_ANIM_TICKS = 5.5F;
    public static final float CLAMP_OPEN_DEGREES = 70.0F;

    private int displayRevision;
    private boolean hasAnyVisual;
    private int flipCooldown;
    private float storedExperience;
    private final GrillSlot[] slots = {new GrillSlot(), new GrillSlot(), new GrillSlot(), new GrillSlot()};
    private final GrillClientVisualState clientVisual = new GrillClientVisualState();

    public GrillStoveBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GRILL_STOVE.get(), pos, state, SLOT_COUNT, 0);
    }

    public static void invalidateClientRecipeCache() {
        GrillClientVisualState.invalidateRecipeCache();
    }

    public boolean hasAnyVisual() {
        return hasAnyVisual;
    }

    /** Local invalidation token for tooltip caches. Never saved or sent. */
    public int getDisplayRevision() {
        return displayRevision;
    }

    public SlotRole getSlotRole(int index) {
        return slots[index].getRole();
    }

    public boolean isFinished(int index) {
        return slots[index].isFinished();
    }

    public boolean isFlipped(int index) {
        return slots[index].isFlipped();
    }

    public boolean isWaitingFlip(int index) {
        return slots[index].isWaitingFlip();
    }

    public int getSideATicks(int index) {
        return slots[index].getSideATicks();
    }

    public int getSideBTicks(int index) {
        return slots[index].getSideBTicks();
    }

    public int getHalfDuration(int index) {
        return slots[index].getHalfDuration();
    }

    public List<ItemStack> getAppliedSeasonings(int index) {
        return slots[index].getAppliedSeasonings();
    }

    public List<ResourceLocation> getBonusSeasonings(int index) {
        return slots[index].getBonusSeasonings();
    }

    public float getVisualCookProgress(int index, long gameTime, float partialTick) {
        return slots[index].getVisualCookProgress(gameTime, partialTick);
    }

    public float getCurrentSideRemainingSeconds(int index, long gameTime, float partialTick) {
        return slots[index].getCurrentSideRemainingSeconds(gameTime, partialTick);
    }

    public boolean isOtherSideCooked(int index) {
        return slots[index].isOtherSideCooked();
    }

    public float getCurrentSideProgress(int index, long gameTime, float partialTick) {
        return slots[index].getCurrentSideProgress(gameTime, partialTick);
    }

    public int resolvePrimaryIndexPublic(int hitIndex) {
        return resolvePrimaryIndex(hitIndex);
    }

    public List<ItemStack> getNextStepIcons(int index) {
        return clientVisual.getNextStepIcons(level, slots, inventory, index);
    }

    public List<List<ItemStack>> getBonusIconGroups(int index) {
        return clientVisual.getBonusIconGroups(level, slots, inventory, index);
    }

    public int getCachedStepDone(int index) {
        return clientVisual.getStepDone(level, slots, inventory, index);
    }

    public int getCachedStepTotal(int index) {
        return clientVisual.getStepTotal(level, slots, inventory, index);
    }

    public ItemStack getPreviewOutput(int index) {
        return clientVisual.getPreviewOutput(level, slots, inventory, index);
    }

    public CookVisual getCookVisual(int index) {
        return clientVisual.getCookVisual(level, slots, inventory, index);
    }

    /** 返回渲染用的 Z 轴翻转角（度），在 8 tick 内以 smoothstep 干净旋转 180°。 */
    public float getFlipRotationDegrees(int index, long gameTime, float partialTick) {
        return clientVisual.getFlipRotationDegrees(slots[index], index, gameTime, partialTick);
    }

    /** 返回翻面抛起高度偏移（方块单位），持续 8 tick。 */
    public float getFlipHeightOffset(int index, long gameTime, float partialTick) {
        return clientVisual.getFlipHeightOffset(index, gameTime, partialTick);
    }

    /** 返回烤网夹上盖张开角度（度）：空夹后翻 70°，有食材闭合 0°。 */
    public float getClampOpenAngle(int index, long gameTime, float partialTick) {
        return clientVisual.getClampOpenAngle(slots[index], inventory.getStackInSlot(index), index, gameTime, partialTick);
    }

    public boolean use(Player player, InteractionHand hand, int hitIndex) {
        if (level == null || hitIndex < 0 || hitIndex >= SLOT_COUNT) {
            return false;
        }
        int index = resolvePrimaryIndex(hitIndex);
        GrillSlot slot = slots[index];
        ItemStack held = player.getItemInHand(hand);
        ItemStack base = inventory.getStackInSlot(index);

        // 1. 空手潜行：有食材强行取回（烤夹留炉）；空烤夹收回 grill_clamp。
        if (held.isEmpty() && player.isShiftKeyDown()) {
            if (!base.isEmpty()) {
                boolean wasFinished = slot.isFinished();
                boolean keepClamp = slot.isClampPrimary();
                slot.resetFood(false, keepClamp);
                StationUse.give(player, inventory.extractItem(index, 64, false));
                slot.markSyncAnchor(level.getGameTime());
                if (wasFinished && level instanceof ServerLevel serverLevel) {
                    popExperience(serverLevel, player.position());
                }
                refreshHasAnyVisual();
                markDirtyAndSync();
                return true;
            }
            if (slot.isClampPrimary()) {
                removeClamp(index);
                StationUse.give(player, new ItemStack(ModItems.GRILL_CLAMP.get()));
                refreshHasAnyVisual();
                markDirtyAndSync();
                return true;
            }
            return false;
        }

        // 2. 空手普通右键：优先一次性取出整格所有已烤熟成品（烤夹留炉）；无熟食时才整格翻面。
        if (held.isEmpty()) {
            if (collectAllFinished(player)) {
                return true;
            }
            return flipAll();
        }

        // 3. 手持烤网夹：就近分配连续 2 个空位放置。
        if (held.is(ModItems.GRILL_CLAMP.get())) {
            if (placeClamp(hitIndex)) {
                StationUse.consume(player, hand);
                markDirtyAndSync();
                return true;
            }
            return false;
        }

        // 4. 手持其他物品：优先放食材（空烤夹 / 空槽），否则加必选原料或整格自由撒料。
        if (base.isEmpty()) {
            if (slot.isClampPrimary()) {
                if (!slot.resolve(level, held.copyWithCount(1), true)) {
                    return false;
                }
                inventory.setStackInSlot(index, StationUse.take(player, hand));
                slot.markSyncAnchor(level.getGameTime());
                refreshHasAnyVisual();
                markDirtyAndSync();
                playPlaceFeedback(index);
                return true;
            }
            if (slot.getRole() == SlotRole.EMPTY) {
                if (!slot.resolve(level, held.copyWithCount(1), false)) {
                    if (GrillSlot.canAcceptBase(level, held, true)) {
                        player.displayClientMessage(Component.translatable(
                                "message.northeast_china_delight.grill.need_clamp"), true);
                    }
                    return false;
                }
                slot.setRole(SlotRole.SINGLE);
                inventory.setStackInSlot(index, StationUse.take(player, hand));
                slot.markSyncAnchor(level.getGameTime());
                refreshHasAnyVisual();
                markDirtyAndSync();
                playPlaceFeedback(index);
                return true;
            }
            return false;
        }

        // 5. 已有未完成食材：先尝试匹配特色菜必选原料（优先点击槽，其次整格其他主槽）。
        int stepTarget = findRecipeStepTarget(index, held);
        if (stepTarget >= 0) {
            GrillSlot targetSlot = slots[stepTarget];
            ItemStack targetBase = inventory.getStackInSlot(stepTarget);
            if (targetSlot.season(level, targetBase, held)) {
                targetSlot.markSyncAnchor(level.getGameTime());
                StationUse.consume(player, hand);
                StationUse.award(player, ModAdvancements.BRUSH, "brush");
                markDirtyAndSync();
                spawnPoof(stepTarget);
                level.playSound(null, worldPosition, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.35F, 1.6F);
                return true;
            }
        }

        // 6. 尝试数据驱动自由调料（整格生效，消耗 1 份）。
        GrillSeasoning seasoning = GrillSeasoningManager.findMatching(held);
        if (seasoning != null && applyBonusToAll(seasoning)) {
            StationUse.consume(player, hand);
            StationUse.award(player, ModAdvancements.BRUSH, "brush");
            markDirtyAndSync();
            level.playSound(null, worldPosition, SoundEvents.SAND_PLACE, SoundSource.BLOCKS, 0.5F, 1.4F);
            return true;
        }

        player.displayClientMessage(Component.translatable(
                "message.northeast_china_delight.grill.rejected"), true);
        return false;
    }

    /** 一次性取出整格所有已烤熟成品（烤网夹自动留炉复用，未熟食材继续留在炉上）。 */
    public boolean collectAllFinished(Player player) {
        if (level == null || level.isClientSide) {
            return false;
        }
        boolean any = false;
        long gameTime = level.getGameTime();
        for (int i = 0; i < SLOT_COUNT; i++) {
            GrillSlot slot = slots[i];
            if (!slot.isPrimary() || !slot.isFinished()) {
                continue;
            }
            ItemStack food = inventory.getStackInSlot(i);
            if (food.isEmpty()) {
                continue;
            }
            boolean keepClamp = slot.isClampPrimary();
            slot.resetFood(false, keepClamp);
            slot.markSyncAnchor(gameTime);
            StationUse.give(player, inventory.extractItem(i, 64, false));
            any = true;
        }
        if (any) {
            if (level instanceof ServerLevel serverLevel) {
                popExperience(serverLevel, player.position());
            }
            refreshHasAnyVisual();
            markDirtyAndSync();
            level.playSound(null, worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.4F, 1.1F);
        }
        return any;
    }

    /** 整格一键翻面（供玩家空手右键与红石上升沿调用）。动画冷却期内拒绝重复触发。 */
    public boolean flipAll() {
        if (level == null || level.isClientSide || flipCooldown > 0) {
            return false;
        }
        boolean any = false;
        long gameTime = level.getGameTime();
        for (int i = 0; i < SLOT_COUNT; i++) {
            GrillSlot slot = slots[i];
            if (!slot.isPrimary() || slot.isFinished() || inventory.getStackInSlot(i).isEmpty()) {
                continue;
            }
            if (slot.flip()) {
                slot.markSyncAnchor(gameTime);
                any = true;
                spawnSmoke(i, 3);
                spawnFlame(i, 1);
            }
        }
        if (any) {
            flipCooldown = (int) FLIP_ANIM_TICKS;
            level.playSound(null, worldPosition, ModSounds.BLOCK_SKILLET_ADD_FOOD.get(),
                    SoundSource.BLOCKS, 0.4F, 1.25F);
            markDirtyAndSync();
        }
        return any;
    }

    public boolean placeClamp(int hitIndex) {
        int pairStart = findClampPair(hitIndex);
        if (pairStart < 0) {
            return false;
        }
        slots[pairStart].resetAll();
        slots[pairStart].setRole(SlotRole.CLAMP_PRIMARY);
        slots[pairStart + 1].resetAll();
        slots[pairStart + 1].setRole(SlotRole.CLAMP_SECONDARY);
        refreshHasAnyVisual();
        markDirtyAndSync();
        return true;
    }

    public void tick() {
        if (level == null) {
            return;
        }
        if (flipCooldown > 0) {
            flipCooldown--;
        }
        boolean active = false;
        boolean cookingNotWaiting = false;
        boolean changed = false;
        boolean sync = false;
        boolean[] stateChanged = {false};
        long gameTime = level.getGameTime();

        for (int i = 0; i < SLOT_COUNT; i++) {
            GrillSlot slot = slots[i];
            if (!slot.isPrimary() || slot.isFinished()) {
                continue;
            }
            ItemStack base = inventory.getStackInSlot(i);
            if (base.isEmpty()) {
                continue;
            }
            active = true;
            stateChanged[0] = false;
            var recipe = slot.tick(level, base, stateChanged);
            if (stateChanged[0]) {
                slot.markSyncAnchor(gameTime);
                sync = true;
            }
            if (slot.isWaitingFlip()) {
                if (gameTime % 14 == 0) {
                    spawnSmoke(i, 2);
                    if (level.random.nextInt(3) == 0) {
                        spawnCosySmoke(i, 1);
                    }
                }
            } else {
                cookingNotWaiting = true;
                if (gameTime % 28 == 0 && level.random.nextBoolean()) {
                    spawnSmoke(i, 1);
                }
            }
            if (recipe == null) {
                continue;
            }
            ItemStack result = recipe.getResultItem(level.registryAccess()).copy();
            var event = new GrillCookEvent(level, worldPosition, recipe.getId(), i, result);
            if (MinecraftForge.EVENT_BUS.post(event)) {
                continue;
            }
            ItemStack output = event.getOutput();
            slot.applyBonusToOutput(output);
            float xp = 0.0F;
            if (recipe instanceof IGrillRecipe grillRecipe) {
                xp = grillRecipe.getExperience();
            } else if (recipe instanceof AbstractCookingRecipe cookingRecipe) {
                xp = cookingRecipe.getExperience();
            }
            if (xp > 0.0F) {
                storedExperience += xp;
            }
            boolean keepClamp = slot.isClampPrimary();
            slot.resetFood(true, keepClamp);
            slot.markSyncAnchor(gameTime);
            inventory.setStackInSlot(i, output);
            changed = true;
            sync = true;
            spawnCosySmoke(i, 2);
            spawnAroma(i, 2);
            level.playSound(null, worldPosition, SoundEvents.EXPERIENCE_ORB_PICKUP,
                    SoundSource.BLOCKS, 0.25F, 1.35F);
        }

        if (cookingNotWaiting && gameTime % 35 == 0 && level.random.nextInt(3) != 0) {
            level.playSound(null, worldPosition, ModSounds.BLOCK_SKILLET_SIZZLE.get(),
                    SoundSource.BLOCKS, 0.25F, 0.95F + level.random.nextFloat() * 0.1F);
        }

        if (changed || sync) {
            refreshHasAnyVisual();
            markDirtyAndSync();
        } else if (active && gameTime % 20 == 0) {
            markChunkDirtyOnly();
        }
    }

    @Override
    public void dropContents() {
        super.dropContents();
        if (level == null || level.isClientSide) {
            return;
        }
        if (level instanceof ServerLevel serverLevel) {
            popExperience(serverLevel, Vec3.atCenterOf(worldPosition));
        }
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (slots[i].isClampPrimary()) {
                Block.popResource(level, worldPosition, new ItemStack(ModItems.GRILL_CLAMP.get()));
            }
        }
    }

    private void popExperience(ServerLevel serverLevel, Vec3 pos) {
        if (storedExperience <= 0.0F) {
            return;
        }
        int whole = Mth.floor(storedExperience);
        float frac = storedExperience - whole;
        if (frac > 0.0F && serverLevel.random.nextFloat() < frac) {
            whole++;
        }
        storedExperience = 0.0F;
        if (whole > 0) {
            ExperienceOrb.award(serverLevel, pos, whole);
        }
        setChanged();
    }

    @Override
    protected IItemHandler getItemHandler(Direction side) {
        return new GrillItemHandler();
    }

    @Override
    protected void writeStation(CompoundTag tag, boolean update) {
        for (int i = 0; i < SLOT_COUNT; i++) {
            tag.put("Grill" + i, slots[i].save(update));
        }
        if (!update && storedExperience > 0.0F) {
            tag.putFloat("StoredExperience", storedExperience);
        }
    }

    @Override
    protected void readStation(CompoundTag tag, boolean update) {
        displayRevision++;
        for (int i = 0; i < SLOT_COUNT; i++) {
            slots[i].load(tag.getCompound("Grill" + i), update);
        }
        if (!update) {
            storedExperience = Math.max(0.0F, tag.getFloat("StoredExperience"));
        }
        clientVisual.onSyncRead(level, slots, inventory, update);
        refreshHasAnyVisual();
    }

    private void refreshHasAnyVisual() {
        boolean any = false;
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (slots[i].getRole() != SlotRole.EMPTY || !inventory.getStackInSlot(i).isEmpty()) {
                any = true;
                break;
            }
        }
        hasAnyVisual = any;
    }

    private int resolvePrimaryIndex(int hitIndex) {
        if (slots[hitIndex].isClampSecondary() && hitIndex > 0) {
            return hitIndex - 1;
        }
        return hitIndex;
    }

    private int findClampPair(int hitIndex) {
        int preferred = hitIndex <= 1 ? 0 : 2;
        if (isPairFree(preferred)) {
            return preferred;
        }
        int alt = preferred == 0 ? 2 : 0;
        if (isPairFree(alt)) {
            return alt;
        }
        if (isPairFree(1)) {
            return 1;
        }
        return -1;
    }

    private boolean isPairFree(int start) {
        return start >= 0 && start + 1 < SLOT_COUNT
                && slots[start].getRole() == SlotRole.EMPTY
                && slots[start + 1].getRole() == SlotRole.EMPTY
                && inventory.getStackInSlot(start).isEmpty()
                && inventory.getStackInSlot(start + 1).isEmpty();
    }

    private void removeClamp(int primaryIndex) {
        slots[primaryIndex].resetAll();
        if (primaryIndex + 1 < SLOT_COUNT && slots[primaryIndex + 1].isClampSecondary()) {
            slots[primaryIndex + 1].resetAll();
        }
    }

    private int findRecipeStepTarget(int preferredIndex, ItemStack held) {
        if (canAcceptRecipeStep(preferredIndex, held)) {
            return preferredIndex;
        }
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (i != preferredIndex && canAcceptRecipeStep(i, held)) {
                return i;
            }
        }
        return -1;
    }

    private boolean canAcceptRecipeStep(int index, ItemStack held) {
        GrillSlot slot = slots[index];
        if (!slot.isPrimary() || slot.isFinished()) {
            return false;
        }
        ItemStack base = inventory.getStackInSlot(index);
        if (base.isEmpty()) {
            return false;
        }
        boolean onClamp = slot.isClampPrimary();
        var trial = new ArrayList<>(slot.getAppliedSeasonings());
        trial.add(held.copyWithCount(1));
        for (var recipe : level.getRecipeManager().getAllRecipesFor(StationRecipes.GRILL.get())) {
            boolean mountOk = onClamp ? recipe.getMount().supportsClamp() : recipe.getMount().supportsSkewer();
            if (mountOk && recipe.acceptsPrefix(base, trial)) {
                return true;
            }
        }
        return false;
    }

    private boolean applyBonusToAll(GrillSeasoning seasoning) {
        boolean any = false;
        for (int i = 0; i < SLOT_COUNT; i++) {
            GrillSlot slot = slots[i];
            ItemStack base = inventory.getStackInSlot(i);
            if (!slot.isPrimary() || slot.isFinished() || base.isEmpty()) {
                continue;
            }
            if (slot.addBonusSeasoning(level, base, seasoning.id())) {
                any = true;
                spawnSeasoningDust(i, seasoning.color());
            }
        }
        return any;
    }

    private void playPlaceFeedback(int index) {
        if (level == null) {
            return;
        }
        level.playSound(null, worldPosition, ModSounds.BLOCK_SKILLET_ADD_FOOD.get(),
                SoundSource.BLOCKS, 0.45F, 1.0F);
        spawnSmoke(index, 3);
    }

    private Vec3 slotWorldPos(int index) {
        GrillSlot slot = slots[index];
        double u = slot.isClampPrimary() ? (index + 1.0) / 4.0 : (index + 0.5) / 4.0;
        Direction facing = getBlockState().hasProperty(GrillStoveBlock.FACING)
                ? getBlockState().getValue(GrillStoveBlock.FACING) : Direction.NORTH;
        double dx;
        double dz;
        switch (facing) {
            case SOUTH -> {
                dx = 1.0 - u;
                dz = 0.5;
            }
            case WEST -> {
                dx = 0.5;
                dz = 1.0 - u;
            }
            case EAST -> {
                dx = 0.5;
                dz = u;
            }
            default -> {
                dx = u;
                dz = 0.5;
            }
        }
        return new Vec3(worldPosition.getX() + dx, worldPosition.getY() + 0.96, worldPosition.getZ() + dz);
    }

    private void spawnPoof(int index) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        Vec3 pos = slotWorldPos(index);
        server.sendParticles(ParticleTypes.POOF, pos.x, pos.y, pos.z, 5, 0.06, 0.04, 0.06, 0.01);
    }

    private void spawnSmoke(int index, int count) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        Vec3 pos = slotWorldPos(index);
        server.sendParticles(ParticleTypes.SMOKE, pos.x, pos.y, pos.z, count, 0.05, 0.03, 0.05, 0.01);
    }

    private void spawnCosySmoke(int index, int count) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        Vec3 pos = slotWorldPos(index);
        server.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.x, pos.y + 0.04, pos.z,
                count, 0.04, 0.02, 0.04, 0.02);
    }

    private void spawnFlame(int index, int count) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        Vec3 pos = slotWorldPos(index);
        server.sendParticles(ParticleTypes.FLAME, pos.x, pos.y - 0.12, pos.z,
                count, 0.04, 0.02, 0.04, 0.01);
    }

    private void spawnAroma(int index, int count) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        Vec3 pos = slotWorldPos(index);
        server.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.x, pos.y + 0.1, pos.z,
                count, 0.08, 0.05, 0.08, 0.0);
    }

    private void spawnSeasoningDust(int index, int rgb) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        Vec3 pos = slotWorldPos(index);
        float r = ((rgb >> 16) & 0xFF) / 255.0F;
        float g = ((rgb >> 8) & 0xFF) / 255.0F;
        float b = (rgb & 0xFF) / 255.0F;
        DustParticleOptions dust = new DustParticleOptions(new Vector3f(r, g, b), 0.75F);
        server.sendParticles(dust, pos.x, pos.y + 0.06, pos.z, 6, 0.07, 0.04, 0.07, 0.01);
    }

    private final class GrillItemHandler implements IItemHandler {
        @Override
        public int getSlots() {
            return SLOT_COUNT;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inventory.getStackInSlot(slot);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (level == null || stack.isEmpty()) {
                return false;
            }
            SlotRole role = slots[slot].getRole();
            if (role == SlotRole.CLAMP_SECONDARY) {
                return false;
            }
            boolean onClamp = role == SlotRole.CLAMP_PRIMARY;
            return GrillSlot.canAcceptBase(level, stack, onClamp);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            SlotRole role = slots[slot].getRole();
            if (role == SlotRole.CLAMP_SECONDARY || !getStackInSlot(slot).isEmpty() || !isItemValid(slot, stack)) {
                return stack;
            }
            if (!simulate) {
                boolean onClamp = role == SlotRole.CLAMP_PRIMARY;
                slots[slot].resetFood(false, onClamp);
                if (!onClamp) {
                    slots[slot].setRole(SlotRole.SINGLE);
                }
                inventory.setStackInSlot(slot, stack.copyWithCount(1));
                if (level != null) {
                    slots[slot].markSyncAnchor(level.getGameTime());
                }
                refreshHasAnyVisual();
                markDirtyAndSync();
            }
            return stack.copyWithCount(stack.getCount() - 1);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            GrillSlot s = slots[slot];
            if (amount <= 0 || !s.isPrimary() || !s.isFinished()) {
                return ItemStack.EMPTY;
            }
            ItemStack stack = getStackInSlot(slot);
            if (!simulate && Math.min(amount, stack.getMaxStackSize()) >= stack.getCount()) {
                s.resetFood(false, s.isClampPrimary());
                if (level != null) {
                    s.markSyncAnchor(level.getGameTime());
                }
            }
            ItemStack extracted = inventory.extractItem(slot, amount, simulate);
            if (!simulate && !extracted.isEmpty()) {
                refreshHasAnyVisual();
                markDirtyAndSync();
            }
            return extracted;
        }
    }
}
