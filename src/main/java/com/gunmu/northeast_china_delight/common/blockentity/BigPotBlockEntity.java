package com.gunmu.northeast_china_delight.common.blockentity;

import com.gunmu.northeast_china_delight.api.event.BigPotCookEvent;
import com.gunmu.northeast_china_delight.common.advancement.ModAdvancements;
import com.gunmu.northeast_china_delight.common.block.base.AbstractQuadBlock;
import com.gunmu.northeast_china_delight.common.block.station.BigStoveBlock;
import com.gunmu.northeast_china_delight.common.crafting.BigPotCookingCompat;
import com.gunmu.northeast_china_delight.common.crafting.BigPotRecipe;
import com.gunmu.northeast_china_delight.common.menu.BigPotMenu;
import com.gunmu.northeast_china_delight.common.registry.ModBlockEntities;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;

import java.util.ArrayList;
import java.util.List;

import static net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;

public final class BigPotBlockEntity extends BatchStation implements MenuProvider {
    public static final int INPUT_START = 0;
    public static final int INPUT_COUNT = 6;
    public static final int MEAL_DISPLAY_SLOT = 6;
    public static final int CONTAINER_SLOT = 7;
    public static final int OUTPUT_SLOT = 8;
    public static final int TOTAL_SLOTS = 9;
    public static final int TANK_CAPACITY = 4000;

    private boolean covered;
    private ItemStack container = ItemStack.EMPTY;
    private boolean installed;
    private boolean check = true;
    private boolean serving;
    private ResourceLocation recipeId;
    private int cookTime;
    private int cookTimeTotal;
    private boolean clientCooking;
    private final Object2IntOpenHashMap<ResourceLocation> usedRecipeTracker = new Object2IntOpenHashMap<>();

    private final ContainerData menuData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> cookTime;
                case 1 -> cookTimeTotal;
                case 2 -> covered ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> cookTime = value;
                case 1 -> cookTimeTotal = value;
                case 2 -> covered = value != 0;
                default -> {
                }
            }
        }

        @Override
        public int getCount() {
            return 3;
        }
    };

    public BigPotBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BIG_POT.get(), pos, state, INPUT_COUNT, TOTAL_SLOTS, TANK_CAPACITY);
        BigStoveBlock.Pot potState = state.getValue(BigStoveBlock.POT);
        installed = potState != BigStoveBlock.Pot.NONE;
        covered = potState == BigStoveBlock.Pot.LID;
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public ContainerData getMenuData() {
        return menuData;
    }

    public int getTankCapacity() {
        return TANK_CAPACITY;
    }

    public int fillFluid(FluidStack resource, IFluidHandler.FluidAction action) {
        if (!installed || resource.isEmpty()) {
            return 0;
        }
        return tank.fill(resource, action);
    }

    public FluidStack drainFluid(int maxDrain, IFluidHandler.FluidAction action) {
        if (!installed || maxDrain <= 0) {
            return FluidStack.EMPTY;
        }
        return tank.drain(maxDrain, action);
    }

    public void clearFluid() {
        if (!installed || tank.isEmpty()) {
            return;
        }
        tank.setFluid(FluidStack.EMPTY);
        check = true;
        markDirtyAndSync();
    }

    @Override
    public AABB getRenderBoundingBox() {
        BlockState state = getBlockState();
        if (!state.hasProperty(AbstractQuadBlock.FACING)) {
            return super.getRenderBoundingBox();
        }
        BlockPos other = worldPosition.offset(AbstractQuadBlock.Part.SE.getOffset(state.getValue(AbstractQuadBlock.FACING)));
        int minX = Math.min(worldPosition.getX(), other.getX());
        int minZ = Math.min(worldPosition.getZ(), other.getZ());
        int maxX = Math.max(worldPosition.getX(), other.getX());
        int maxZ = Math.max(worldPosition.getZ(), other.getZ());
        return new AABB(minX, worldPosition.getY(), minZ, maxX + 1.0, worldPosition.getY() + 2.0, maxZ + 1.0);
    }

    public boolean isInstalled() {
        return installed && (level == null || getBlockState().getValue(BigStoveBlock.POT) != BigStoveBlock.Pot.NONE);
    }

    public boolean isCovered() {
        return covered;
    }

    public boolean isCooking() {
        return level != null && level.isClientSide ? clientCooking : covered && recipeId != null;
    }

    private ItemStack getEffectiveServingContainer(ItemStack meal) {
        if (!container.isEmpty()) {
            return container;
        }
        if (!meal.isEmpty() && meal.hasCraftingRemainingItem()) {
            return meal.getCraftingRemainingItem();
        }
        return ItemStack.EMPTY;
    }

    private boolean doesMealHaveContainer(ItemStack meal) {
        return !getEffectiveServingContainer(meal).isEmpty();
    }

    public ItemStack getServingContainer() {
        return getEffectiveServingContainer(inventory.getStackInSlot(MEAL_DISPLAY_SLOT)).copy();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.northeast_china_delight.big_pot");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new BigPotMenu(containerId, playerInventory, this, menuData);
    }

    /**
     * 处理世界右键交互（装铁锅、空手蹲下切换开关盖、开盖时流体容器快捷倒/取液）。
     * 返回 true 表示已消费本次右键；返回 false 且已安装大铁锅时，由方块打开 GUI。
     */
    public boolean interactInWorld(Player player, InteractionHand hand) {
        boolean stateHasPot = getBlockState().getValue(BigStoveBlock.POT) != BigStoveBlock.Pot.NONE;
        if (!stateHasPot && installed) {
            installed = false;
            covered = false;
        }
        ItemStack held = player.getItemInHand(hand);
        if (!installed) {
            if (!held.is(ModItems.BIG_IRON_POT.get())) {
                return false;
            }
            StationUse.take(player, hand);
            installed = true;
            covered = false;
            if (level != null) {
                level.playSound(null, worldPosition, SoundEvents.LANTERN_PLACE, SoundSource.BLOCKS, 0.9F, 0.95F);
            }
            StationUse.award(player, ModAdvancements.STOKE_STOVE, "stoke");
            updateBlocks();
            return true;
        }
        if (held.isEmpty() && player.isShiftKeyDown()) {
            covered = !covered;
            if (covered) {
                check = true;
            } else {
                recipeId = null;
                cookTime = 0;
                cookTimeTotal = 0;
            }
            if (level != null) {
                level.playSound(null, worldPosition,
                        covered ? SoundEvents.WOOD_PLACE : SoundEvents.WOOD_BREAK,
                        SoundSource.BLOCKS, 0.8F, covered ? 0.9F : 1.1F);
            }
            updateBlocks();
            return true;
        }
        return !covered && interactFluidOnly(player, hand);
    }

    public void tick() {
        if (!installed) {
            return;
        }
        serveIntoOutputSlot();
        if (!covered) {
            return;
        }
        if (isCooking() && level != null && level.getGameTime() % 20 == 0) {
            markChunkDirtyOnly();
        }
        cook();
    }

    @Override
    protected boolean isOpen() {
        return installed;
    }

    @Override
    protected boolean canServe() {
        return installed && !doesMealHaveContainer(inventory.getStackInSlot(MEAL_DISPLAY_SLOT));
    }

    @Override
    protected void onContentsChanged() {
        super.onContentsChanged();
        check = true;
        if (inventory.getStackInSlot(MEAL_DISPLAY_SLOT).isEmpty()) {
            container = ItemStack.EMPTY;
        }
        if (!serving && level != null && !level.isClientSide) {
            serveIntoOutputSlot();
        }
    }

    @Override
    protected IItemHandler getItemHandler(@Nullable Direction side) {
        return new BigPotItemHandler();
    }

    @Override
    protected IFluidHandler getFluidHandler(@Nullable Direction side) {
        return new BigPotFluidHandler();
    }

    @Override
    public void dropContents() {
        if (level != null && !level.isClientSide) {
            ItemStack meal = inventory.getStackInSlot(MEAL_DISPLAY_SLOT);
            if (!meal.isEmpty()) {
                int maxStack = Math.max(1, meal.getMaxStackSize());
                int remaining = meal.getCount();
                while (remaining > 0) {
                    int chunk = Math.min(remaining, maxStack);
                    Block.popResource(level, worldPosition, meal.copyWithCount(chunk));
                    remaining -= chunk;
                }
                batch(() -> inventory.setStackInSlot(MEAL_DISPLAY_SLOT, ItemStack.EMPTY));
            }
        }
        super.dropContents();
        if (level == null || level.isClientSide) {
            return;
        }
        awardUsedRecipesAndPopExperience(null);
        if (installed) {
            Block.popResource(level, worldPosition, new ItemStack(ModItems.BIG_IRON_POT.get()));
        }
    }

    /** 结算暂存的已用配方经验并解锁配方；传入 null 时在铁锅中心掉落经验球（例如破坏铁锅时）。 */
    public void awardUsedRecipesAndPopExperience(@Nullable Player player) {
        if (!(level instanceof ServerLevel serverLevel) || usedRecipeTracker.isEmpty()) {
            return;
        }
        Vec3 pos = player != null ? player.position() : Vec3.atCenterOf(worldPosition);
        List<Recipe<?>> unlocked = new ArrayList<>();
        for (Object2IntMap.Entry<ResourceLocation> entry : usedRecipeTracker.object2IntEntrySet()) {
            serverLevel.getRecipeManager().byKey(entry.getKey()).ifPresent(recipe -> {
                float xp = 0.0F;
                if (recipe instanceof BigPotRecipe bigPot) {
                    xp = bigPot.getExperience();
                    unlocked.add(recipe);
                } else if (recipe instanceof CookingPotRecipe cooking) {
                    xp = cooking.getExperience();
                    unlocked.add(recipe);
                }
                if (xp > 0.0F) {
                    float total = entry.getIntValue() * xp;
                    int whole = Mth.floor(total);
                    float frac = Mth.frac(total);
                    if (frac != 0.0F && Math.random() < (double) frac) {
                        ++whole;
                    }
                    if (whole > 0) {
                        ExperienceOrb.award(serverLevel, pos, whole);
                    }
                }
            });
        }
        if (player != null && !unlocked.isEmpty()) {
            player.awardRecipes(unlocked);
        }
        usedRecipeTracker.clear();
        markChunkDirtyOnly();
    }

    @Override
    protected void writeStation(CompoundTag tag, boolean update) {
        super.writeStation(tag, update);
        tag.putBoolean("Installed", installed);
        tag.putBoolean("Covered", covered);
        tag.put("Serving", container.save(new CompoundTag()));
        if (update) {
            tag.putBoolean("Cooking", isCooking());
            return;
        }
        tag.putInt("CookTime", cookTime);
        tag.putInt("CookTimeTotal", cookTimeTotal);
        if (recipeId != null) {
            tag.putString("Recipe", recipeId.toString());
        }
        CompoundTag recipesUsed = new CompoundTag();
        usedRecipeTracker.forEach((id, count) -> recipesUsed.putInt(id.toString(), count));
        tag.put("RecipesUsed", recipesUsed);
    }

    @Override
    protected void readStation(CompoundTag tag, boolean update) {
        super.readStation(tag, update);
        installed = tag.getBoolean("Installed");
        if (tag.contains("Covered")) {
            covered = tag.getBoolean("Covered");
        } else if (tag.contains("Lid")) {
            covered = !ItemStack.of(tag.getCompound("Lid")).isEmpty();
        } else {
            covered = false;
        }
        container = ItemStack.of(tag.getCompound("Serving"));
        if (update) {
            clientCooking = tag.getBoolean("Cooking");
            return;
        }
        if (tag.contains("CookTime")) {
            cookTime = tag.getInt("CookTime");
            cookTimeTotal = tag.getInt("CookTimeTotal");
        } else if (tag.contains("Remaining")) {
            cookTime = 0;
            cookTimeTotal = Math.max(0, tag.getInt("Remaining"));
        } else {
            cookTime = 0;
            cookTimeTotal = 0;
        }
        recipeId = ResourceLocation.tryParse(tag.getString("Recipe"));
        usedRecipeTracker.clear();
        CompoundTag recipesUsed = tag.getCompound("RecipesUsed");
        for (String key : recipesUsed.getAllKeys()) {
            ResourceLocation parsed = ResourceLocation.tryParse(key);
            if (parsed != null) {
                int count = recipesUsed.getInt(key);
                if (count > 0) {
                    usedRecipeTracker.put(parsed, count);
                }
            }
        }
        check = true;
    }

    private void updateBlocks() {
        BigStoveBlock.update(level, worldPosition, getBlockState(),
                !installed ? BigStoveBlock.Pot.NONE : covered ? BigStoveBlock.Pot.LID : BigStoveBlock.Pot.POT);
        markDirtyAndSync();
    }

    private boolean canAcceptResult(ItemStack result, ItemStack requiredContainer) {
        if (result.isEmpty()) {
            return false;
        }
        ItemStack meal = inventory.getStackInSlot(MEAL_DISPLAY_SLOT);
        if (meal.isEmpty()) {
            return true;
        }
        if (!ItemStack.isSameItemSameTags(meal, result)) {
            return false;
        }
        ItemStack effectiveRequired = !requiredContainer.isEmpty()
                ? requiredContainer : result.getCraftingRemainingItem();
        if (!meal.isEmpty()) {
            ItemStack currentRequired = getEffectiveServingContainer(meal);
            if (!currentRequired.isEmpty() && !ItemStack.isSameItemSameTags(currentRequired, effectiveRequired)) {
                return false;
            }
        }
        int maxInPot = effectiveRequired.isEmpty() ? result.getMaxStackSize() : 64;
        return meal.getCount() + result.getCount() <= maxInPot;
    }

    private void serveIntoOutputSlot() {
        ItemStack meal = inventory.getStackInSlot(MEAL_DISPLAY_SLOT);
        if (meal.isEmpty()) {
            return;
        }
        if (!doesMealHaveContainer(meal)) {
            moveMealToOutput(meal);
        } else {
            useStoredContainersOnMeal(meal);
        }
    }

    private void moveMealToOutput(ItemStack meal) {
        ItemStack out = inventory.getStackInSlot(OUTPUT_SLOT);
        if (!out.isEmpty() && !ItemStack.isSameItemSameTags(out, meal)) {
            return;
        }
        int space = meal.getMaxStackSize() - out.getCount();
        int count = Math.min(meal.getCount(), space);
        if (count <= 0) {
            return;
        }
        serving = true;
        try {
            batch(() -> {
                inventory.extractItem(MEAL_DISPLAY_SLOT, count, false);
                if (out.isEmpty()) {
                    inventory.setStackInSlot(OUTPUT_SLOT, meal.copyWithCount(count));
                } else {
                    ItemStack grown = out.copy();
                    grown.grow(count);
                    inventory.setStackInSlot(OUTPUT_SLOT, grown);
                }
                if (inventory.getStackInSlot(MEAL_DISPLAY_SLOT).isEmpty()) {
                    container = ItemStack.EMPTY;
                }
            });
        } finally {
            serving = false;
        }
    }

    private void useStoredContainersOnMeal(ItemStack meal) {
        ItemStack required = getEffectiveServingContainer(meal);
        if (required.isEmpty()) {
            return;
        }
        int perServing = Math.max(1, required.getCount());
        ItemStack heldContainer = inventory.getStackInSlot(CONTAINER_SLOT);
        if (heldContainer.isEmpty() || !ItemStack.isSameItemSameTags(heldContainer, required)
                || heldContainer.getCount() < perServing) {
            return;
        }
        ItemStack out = inventory.getStackInSlot(OUTPUT_SLOT);
        if (!out.isEmpty() && !ItemStack.isSameItemSameTags(out, meal)) {
            return;
        }
        int byContainers = heldContainer.getCount() / perServing;
        int space = meal.getMaxStackSize() - out.getCount();
        int servings = Math.min(meal.getCount(), Math.min(byContainers, space));
        if (servings <= 0) {
            return;
        }
        serving = true;
        try {
            batch(() -> {
                inventory.extractItem(CONTAINER_SLOT, servings * perServing, false);
                inventory.extractItem(MEAL_DISPLAY_SLOT, servings, false);
                if (out.isEmpty()) {
                    inventory.setStackInSlot(OUTPUT_SLOT, meal.copyWithCount(servings));
                } else {
                    ItemStack grown = out.copy();
                    grown.grow(servings);
                    inventory.setStackInSlot(OUTPUT_SLOT, grown);
                }
                if (inventory.getStackInSlot(MEAL_DISPLAY_SLOT).isEmpty()) {
                    container = ItemStack.EMPTY;
                }
            });
        } finally {
            serving = false;
        }
    }

    private void checkRecipe() {
        check = false;
        var resolved = BigPotCookingCompat.find(level, createRecipeInput()).orElse(null);
        if (resolved == null || !canAcceptResult(resolved.result(), resolved.servingContainer())) {
            recipeId = null;
            cookTime = 0;
            cookTimeTotal = 0;
            return;
        }
        if (!resolved.id().equals(recipeId)) {
            cookTime = 0;
            cookTimeTotal = resolved.cookTime();
        }
        recipeId = resolved.id();
    }

    private void cook() {
        if (check) {
            boolean wasCooking = isCooking();
            checkRecipe();
            if (wasCooking != isCooking()) {
                markDirtyAndSync();
            }
        }
        if (recipeId == null) {
            return;
        }
        if (++cookTime < cookTimeTotal) {
            return;
        }
        var id = recipeId;
        recipeId = null;
        cookTime = 0;
        cookTimeTotal = 0;
        check = true;
        var resolved = BigPotCookingCompat.byId(level, id, createRecipeInput()).orElse(null);
        if (resolved == null) {
            markDirtyAndSync();
            return;
        }
        ItemStack result = resolved.result();
        ItemStack requiredContainer = resolved.servingContainer();
        if (!canAcceptResult(result, requiredContainer)) {
            markDirtyAndSync();
            return;
        }
        var event = new BigPotCookEvent(level, worldPosition, id, result);
        if (MinecraftForge.EVENT_BUS.post(event)) {
            markDirtyAndSync();
            return;
        }
        ItemStack finalOut = event.getOutput();
        if (!canAcceptResult(finalOut, requiredContainer)) {
            markDirtyAndSync();
            return;
        }
        FluidStack fluidToDrain = resolved.fluidToDrain();
        batch(() -> {
            for (int i = 0; i < INPUT_COUNT; i++) {
                ItemStack stack = inventory.extractItem(i, 1, false);
                if (!stack.isEmpty()) {
                    ItemStack remainder = stack.getCraftingRemainingItem();
                    if (!remainder.isEmpty()) {
                        Block.popResource(level, worldPosition, remainder);
                    }
                }
            }
            if (!fluidToDrain.isEmpty()) {
                tank.drain(fluidToDrain.getAmount(), EXECUTE);
            }
            ItemStack meal = inventory.getStackInSlot(MEAL_DISPLAY_SLOT);
            if (meal.isEmpty()) {
                inventory.setStackInSlot(MEAL_DISPLAY_SLOT, finalOut.copy());
            } else {
                ItemStack grown = meal.copy();
                grown.grow(finalOut.getCount());
                inventory.setStackInSlot(MEAL_DISPLAY_SLOT, grown);
            }
            container = requiredContainer;
        });
        usedRecipeTracker.addTo(id, 1);
        serveIntoOutputSlot();
        markDirtyAndSync();
    }

    private final class BigPotItemHandler implements IItemHandler {
        @Override
        public int getSlots() {
            return inventory.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inventory.getStackInSlot(slot);
        }

        @Override
        public int getSlotLimit(int slot) {
            return inventory.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (!installed) {
                return false;
            }
            return slot < INPUT_COUNT || slot == CONTAINER_SLOT;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack.isEmpty() || !isItemValid(slot, stack)) {
                return stack;
            }
            return inventory.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot == OUTPUT_SLOT) {
                return inventory.extractItem(slot, amount, simulate);
            }
            return ItemStack.EMPTY;
        }
    }

    private final class BigPotFluidHandler implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int index) {
            return getFluid();
        }

        @Override
        public int getTankCapacity(int index) {
            return tank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int index, FluidStack fluid) {
            return isInstalled();
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return isFluidValid(0, resource) ? tank.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return isInstalled() ? tank.drain(resource, action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int amount, FluidAction action) {
            return isInstalled() ? tank.drain(amount, action) : FluidStack.EMPTY;
        }
    }
}
