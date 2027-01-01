package com.gunmu.northeast_china_delight.common.menu;

import com.gunmu.northeast_china_delight.api.mechanic.FluidItemResolverRegistry;
import com.gunmu.northeast_china_delight.api.mechanic.FluidItemResolverRegistry.ContainedFluid;
import com.gunmu.northeast_china_delight.api.mechanic.FluidItemResolverRegistry.FillResult;
import com.gunmu.northeast_china_delight.api.recipe.StationInput;
import com.gunmu.northeast_china_delight.common.blockentity.BigPotBlockEntity;
import com.gunmu.northeast_china_delight.common.crafting.BigPotCookingCompat;
import com.gunmu.northeast_china_delight.common.crafting.BigPotCookingCompat.RecipeAnalysis;
import com.gunmu.northeast_china_delight.common.crafting.BigPotRecipe;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import com.gunmu.northeast_china_delight.common.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundPlaceGhostRecipePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;
import net.minecraftforge.items.wrapper.RecipeWrapper;
import org.jetbrains.annotations.NotNull;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import vectorwing.farmersdelight.common.registry.ModRecipeTypes;
import vectorwing.farmersdelight.common.tag.ModTags;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** 大铁锅容器菜单，支持左侧流体槽容器交互、严格流体匹配、配方书自动倒空背包容器与配方书高亮。 */
public final class BigPotMenu extends RecipeBookMenu<RecipeWrapper> {
    public static final int BUTTON_FLUID_INTERACT = 0;
    public static final int BUTTON_FLUID_CLEAR = 1;

    private static final int POT_SLOTS = BigPotBlockEntity.TOTAL_SLOTS;
    private static final int INV_START = POT_SLOTS;
    private static final int INV_END = INV_START + 27;
    private static final int HOTBAR_END = INV_END + 9;

    private final BigPotBlockEntity blockEntity;
    private final ContainerData data;
    private final ContainerLevelAccess access;
    private final Level level;

    public BigPotMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, getBlockEntity(playerInventory, extraData), new SimpleContainerData(3));
    }

    public BigPotMenu(int containerId, Inventory playerInventory, BigPotBlockEntity blockEntity, ContainerData data) {
        super(ModMenus.BIG_POT.get(), containerId);
        checkContainerDataCount(data, 3);
        this.blockEntity = blockEntity;
        this.data = data;
        this.level = playerInventory.player.level();
        this.access = ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos());

        IItemHandler items = blockEntity.getInventory();
        // 3x2 食材输入槽 (0..5)，上方预留盖盖状态指示图标，中心 x=75
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 3; col++) {
                int index = row * 3 + col;
                addSlot(new SlotItemHandler(items, index, 49 + col * 18, 24 + row * 18));
            }
        }
        // 成品预览槽 (6)：对齐 FD，不可放入也不可直接取出
        addSlot(new SlotItemHandler(items, BigPotBlockEntity.MEAL_DISPLAY_SLOT, 141, 29) {
            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return false;
            }

            @Override
            public boolean mayPickup(Player player) {
                return false;
            }
        });
        // 盛装容器槽 (7)
        addSlot(new SlotItemHandler(items, BigPotBlockEntity.CONTAINER_SLOT, 108, 56));
        // 最终输出槽 (8)：对齐 FD CookingPotResultSlot，取出时触发经验球与配方解锁
        addSlot(new BigPotResultSlot(playerInventory.player, items, BigPotBlockEntity.OUTPUT_SLOT, 141, 56));

        // 玩家背包 (9..35)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        // 快捷栏 (36..44)
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }

        addDataSlots(data);
    }

    public BigPotBlockEntity getBlockEntity() {
        return blockEntity;
    }

    public int getCookTime() {
        return data.get(0);
    }

    public int getCookTimeTotal() {
        return data.get(1);
    }

    public boolean isCovered() {
        return data.get(2) != 0;
    }

    public int getCookProgressionScaled(int width) {
        int current = data.get(0);
        int total = data.get(1);
        return total > 0 && current > 0 ? Math.min(width, current * width / total) : 0;
    }

    @Override
    public boolean clickMenuButton(@NotNull Player player, int id) {
        if (id == BUTTON_FLUID_CLEAR) {
            if (!getCarried().isEmpty() || blockEntity.getFluid().isEmpty()) {
                return false;
            }
            if (!level.isClientSide) {
                blockEntity.clearFluid();
                level.playSound(null, blockEntity.getBlockPos(),
                        SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8F, 1.0F);
                broadcastChanges();
            }
            return true;
        }
        if (id == BUTTON_FLUID_INTERACT) {
            ItemStack carried = getCarried();
            if (carried.isEmpty()) {
                return false;
            }
            if (level.isClientSide) {
                return true;
            }
            if (tryPourCarriedIntoTank(player, carried)) {
                broadcastChanges();
                return true;
            }
            if (tryDrainTankIntoCarried(player, carried)) {
                broadcastChanges();
                return true;
            }
            return false;
        }
        return super.clickMenuButton(player, id);
    }

    private boolean tryPourCarriedIntoTank(Player player, ItemStack carried) {
        Optional<ContainedFluid> opt = FluidItemResolverRegistry.resolveContained(level, carried);
        if (opt.isEmpty()) {
            return false;
        }
        ContainedFluid contained = opt.get();
        FluidStack fluid = contained.fluid();
        if (blockEntity.fillFluid(fluid, FluidAction.SIMULATE) != fluid.getAmount()) {
            return false;
        }
        blockEntity.fillFluid(fluid, FluidAction.EXECUTE);
        if (!player.getAbilities().instabuild) {
            exchangeCarried(player, carried, contained.emptyContainer());
        }
        level.playSound(null, blockEntity.getBlockPos(),
                SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.9F, 1.0F);
        return true;
    }

    private boolean tryDrainTankIntoCarried(Player player, ItemStack carried) {
        FluidStack available = blockEntity.getFluid();
        if (available.isEmpty()) {
            return false;
        }
        Optional<FillResult> opt = FluidItemResolverRegistry.resolveFill(level, carried, available);
        if (opt.isEmpty()) {
            return false;
        }
        FillResult fill = opt.get();
        if (blockEntity.drainFluid(fill.drainAmount(), FluidAction.SIMULATE).getAmount() != fill.drainAmount()) {
            return false;
        }
        blockEntity.drainFluid(fill.drainAmount(), FluidAction.EXECUTE);
        if (!player.getAbilities().instabuild) {
            exchangeCarried(player, carried, fill.filledContainer());
        }
        level.playSound(null, blockEntity.getBlockPos(),
                SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.9F, 1.0F);
        return true;
    }

    private void exchangeCarried(Player player, ItemStack carried, ItemStack replacement) {
        carried.shrink(1);
        if (carried.isEmpty()) {
            setCarried(replacement.copy());
        } else {
            setCarried(carried);
            if (!replacement.isEmpty()) {
                giveOrDrop(player, replacement.copy());
            }
        }
    }

    private static void giveOrDrop(Player player, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    /** 判断当前左侧流体槽与玩家背包中可倒出的流体容器是否能满足指定配方的流体条件。 */
    public boolean canSatisfyFluidForRecipe(Player player, Recipe<?> recipe) {
        FluidStack tankFluid = blockEntity.getFluid();
        RecipeAnalysis analysis = BigPotCookingCompat.analyzeRecipe(level, recipe, tankFluid);
        if (!analysis.hasBaseFluid()) {
            return tankFluid.isEmpty();
        }
        if (!tankFluid.isEmpty()) {
            int required = analysis.requiredAmountFor(tankFluid);
            if (required <= 0) {
                return false;
            }
            if (tankFluid.getAmount() >= required) {
                return true;
            }
            return tankFluid.getAmount() + countInventoryFluid(player, tankFluid.getFluid()) >= required;
        }
        // 流体槽为空：检查背包中是否有任一匹配流体足够单份需求
        Map<Fluid, Integer> totals = collectInventoryFluids(player);
        for (Map.Entry<Fluid, Integer> entry : totals.entrySet()) {
            int required = analysis.requiredAmountForFluid(entry.getKey());
            if (required > 0 && entry.getValue() >= required) {
                return true;
            }
        }
        return false;
    }

    private int countInventoryFluid(Player player, Fluid target) {
        int sum = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.isEmpty()) {
                continue;
            }
            Optional<ContainedFluid> opt = FluidItemResolverRegistry.resolveContained(level, stack);
            if (opt.isPresent() && opt.get().fluid().getFluid().isSame(target)) {
                sum += opt.get().fluid().getAmount() * stack.getCount();
            }
        }
        return sum;
    }

    private Map<Fluid, Integer> collectInventoryFluids(Player player) {
        Map<Fluid, Integer> totals = new HashMap<>();
        for (ItemStack stack : player.getInventory().items) {
            if (stack.isEmpty()) {
                continue;
            }
            Optional<ContainedFluid> opt = FluidItemResolverRegistry.resolveContained(level, stack);
            if (opt.isPresent()) {
                FluidStack fluid = opt.get().fluid();
                totals.merge(fluid.getFluid(), fluid.getAmount() * stack.getCount(), Integer::sum);
            }
        }
        return totals;
    }

    @Override
    public void handlePlacement(boolean placeAll, @NotNull Recipe<?> recipe, @NotNull ServerPlayer player) {
        FluidStack currentFluid = blockEntity.getFluid();
        RecipeAnalysis analysis = BigPotCookingCompat.analyzeRecipe(level, recipe, currentFluid);

        // 1. 若配方需要基底流体，先尝试自动从背包倒空对应容器排入左侧流体槽
        if (analysis.hasBaseFluid()) {
            autoFillFluidFromInventory(player, analysis, placeAll);
        }

        // 2. 校验流体与固体原料是否均已满足（任一缺失则发送 ClientboundPlaceGhostRecipePacket 显示幽灵预览）
        boolean fluidReady = isTankSatisfying(analysis);
        boolean solidsReady = hasAllSolidIngredients(player, analysis.solidIngredients());
        if (!fluidReady || !solidsReady) {
            if (player.connection != null) {
                player.connection.send(new ClientboundPlaceGhostRecipePacket(this.containerId, recipe));
            }
            broadcastChanges();
            return;
        }

        // 3. 填充固体原料（基底流体容器不再塞入 3×2 输入槽）
        if (recipe instanceof BigPotRecipe) {
            super.handlePlacement(placeAll, recipe, player);
        } else if (recipe instanceof CookingPotRecipe cooking) {
            if (analysis.solidIngredients().size() == cooking.getIngredients().size()) {
                super.handlePlacement(placeAll, recipe, player);
            } else {
                placeSolidIngredients(player, analysis.solidIngredients(), placeAll);
            }
        } else {
            super.handlePlacement(placeAll, recipe, player);
        }
        broadcastChanges();
    }

    private boolean isTankSatisfying(RecipeAnalysis analysis) {
        FluidStack tankFluid = blockEntity.getFluid();
        if (!analysis.hasBaseFluid()) {
            return tankFluid.isEmpty();
        }
        if (tankFluid.isEmpty()) {
            return false;
        }
        int required = analysis.requiredAmountFor(tankFluid);
        return required > 0 && tankFluid.getAmount() >= required;
    }

    public boolean hasAllSolidIngredients(Player player, List<Ingredient> solids) {
        if (solids.isEmpty()) {
            return true;
        }
        // 只读模拟：收集 0..5 输入槽与玩家背包全部物品副本计数
        List<ItemStack> pool = new ArrayList<>();
        for (int i = BigPotBlockEntity.INPUT_START; i < BigPotBlockEntity.INPUT_COUNT; i++) {
            ItemStack stack = blockEntity.getInventory().getStackInSlot(i);
            if (!stack.isEmpty()) {
                pool.add(stack.copy());
            }
        }
        for (ItemStack stack : player.getInventory().items) {
            if (!stack.isEmpty()) {
                pool.add(stack.copy());
            }
        }
        for (Ingredient ing : solids) {
            boolean matched = false;
            for (ItemStack candidate : pool) {
                if (!candidate.isEmpty() && ing.test(candidate)) {
                    candidate.shrink(1);
                    matched = true;
                    break;
                }
            }
            if (!matched) {
                return false;
            }
        }
        return true;
    }

    private void autoFillFluidFromInventory(ServerPlayer player, RecipeAnalysis analysis, boolean placeAll) {
        FluidStack tankFluid = blockEntity.getFluid();
        Fluid targetFluid = null;
        int neededPerBatch = -1;
        if (!tankFluid.isEmpty()) {
            int req = analysis.requiredAmountFor(tankFluid);
            if (req <= 0) {
                return;
            }
            targetFluid = tankFluid.getFluid();
            neededPerBatch = req;
        } else {
            Map<Fluid, Integer> totals = collectInventoryFluids(player);
            int bestTotal = -1;
            for (Map.Entry<Fluid, Integer> entry : totals.entrySet()) {
                int req = analysis.requiredAmountForFluid(entry.getKey());
                if (req > 0 && entry.getValue() >= req && entry.getValue() > bestTotal) {
                    targetFluid = entry.getKey();
                    neededPerBatch = req;
                    bestTotal = entry.getValue();
                }
            }
            if (targetFluid == null) {
                return;
            }
        }

        int targetAmount = placeAll ? blockEntity.getTankCapacity() : neededPerBatch;
        boolean pouredAny = false;
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.items.size() && blockEntity.getFluid().getAmount() < targetAmount; i++) {
            ItemStack stack = inv.items.get(i);
            if (stack.isEmpty()) {
                continue;
            }
            Optional<ContainedFluid> opt = FluidItemResolverRegistry.resolveContained(level, stack);
            if (opt.isEmpty()) {
                continue;
            }
            ContainedFluid contained = opt.get();
            FluidStack fluid = contained.fluid();
            if (!fluid.getFluid().isSame(targetFluid)) {
                continue;
            }
            while (!stack.isEmpty() && blockEntity.getFluid().getAmount() < targetAmount) {
                if (blockEntity.fillFluid(fluid, FluidAction.SIMULATE) != fluid.getAmount()) {
                    break;
                }
                blockEntity.fillFluid(fluid, FluidAction.EXECUTE);
                pouredAny = true;
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                    if (stack.isEmpty()) {
                        inv.items.set(i, contained.emptyContainer().copy());
                    } else {
                        giveOrDrop(player, contained.emptyContainer().copy());
                    }
                } else {
                    break;
                }
            }
        }
        if (pouredAny) {
            level.playSound(null, blockEntity.getBlockPos(),
                    SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.85F, 1.0F);
        }
    }

    private void placeSolidIngredients(ServerPlayer player, List<Ingredient> solids, boolean placeAll) {
        if (solids.size() > BigPotBlockEntity.INPUT_COUNT) {
            return;
        }
        // 先将输入槽已有物品安全归还背包
        for (int i = BigPotBlockEntity.INPUT_START; i < BigPotBlockEntity.INPUT_COUNT; i++) {
            ItemStack existing = blockEntity.getInventory().extractItem(i, 64, false);
            if (!existing.isEmpty()) {
                giveOrDrop(player, existing);
            }
        }
        Inventory inv = player.getInventory();
        int[] filledSlots = new int[solids.size()];
        for (int i = 0; i < solids.size(); i++) {
            filledSlots[i] = -1;
            Ingredient ing = solids.get(i);
            for (int invIdx = 0; invIdx < inv.items.size(); invIdx++) {
                ItemStack stack = inv.items.get(invIdx);
                if (!stack.isEmpty() && ing.test(stack)) {
                    ItemStack one = stack.split(1);
                    blockEntity.getInventory().setStackInSlot(i, one);
                    filledSlots[i] = invIdx;
                    break;
                }
            }
        }
        if (placeAll) {
            // 尽可能均分补充，直到任一固体槽耗尽背包对应物品或达到堆叠上限
            boolean added = true;
            while (added) {
                added = false;
                for (int i = 0; i < solids.size(); i++) {
                    ItemStack current = blockEntity.getInventory().getStackInSlot(i);
                    if (current.isEmpty() || current.getCount() >= current.getMaxStackSize()) {
                        continue;
                    }
                    Ingredient ing = solids.get(i);
                    for (int invIdx = 0; invIdx < inv.items.size(); invIdx++) {
                        ItemStack stack = inv.items.get(invIdx);
                        if (!stack.isEmpty() && ing.test(stack) && ItemStack.isSameItemSameTags(current, stack)) {
                            stack.shrink(1);
                            ItemStack grown = current.copy();
                            grown.grow(1);
                            blockEntity.getInventory().setStackInSlot(i, grown);
                            added = true;
                            break;
                        }
                    }
                }
            }
        }
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (index == BigPotBlockEntity.OUTPUT_SLOT) {
            if (!moveItemStackTo(stack, INV_START, HOTBAR_END, true)) {
                return ItemStack.EMPTY;
            }
            slot.onQuickCraft(stack, copy);
        } else if (index >= INV_START) {
            ItemStack required = blockEntity.getServingContainer();
            boolean isContainer = (!required.isEmpty() && ItemStack.isSameItemSameTags(stack, required))
                    || stack.is(ModTags.SERVING_CONTAINERS);
            boolean movedToContainer = isContainer && moveItemStackTo(
                    stack, BigPotBlockEntity.CONTAINER_SLOT, BigPotBlockEntity.CONTAINER_SLOT + 1, false);
            if (!movedToContainer && !moveItemStackTo(
                    stack, BigPotBlockEntity.INPUT_START, BigPotBlockEntity.INPUT_COUNT, false)) {
                if (index < INV_END) {
                    if (!moveItemStackTo(stack, INV_END, HOTBAR_END, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!moveItemStackTo(stack, INV_START, INV_END, false)) {
                    return ItemStack.EMPTY;
                }
            }
        } else if (!moveItemStackTo(stack, INV_START, HOTBAR_END, false)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == copy.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return copy;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return blockEntity.isInstalled() && stillValid(access, player, ModBlocks.BIG_STOVE.get());
    }

    @Override
    public void fillCraftSlotsStackedContents(@NotNull StackedContents helper) {
        for (int i = BigPotBlockEntity.INPUT_START; i < BigPotBlockEntity.INPUT_COUNT; i++) {
            helper.accountSimpleStack(blockEntity.getInventory().getStackInSlot(i));
        }
        // 当流体已倒入左侧流体槽时，向配方书补录等效的 FD 流体容器计数，避免已倒液后配方被误标缺料
        FluidStack tankFluid = blockEntity.getFluid();
        if (!tankFluid.isEmpty()) {
            for (CookingPotRecipe cooking : level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.COOKING.get())) {
                for (Ingredient ing : cooking.getIngredients()) {
                    FluidStack minMatch = FluidItemResolverRegistry.findMinMatchingFluid(level, ing, tankFluid);
                    if (minMatch.isEmpty() || minMatch.getAmount() > tankFluid.getAmount()) {
                        continue;
                    }
                    int count = Math.max(1, tankFluid.getAmount() / minMatch.getAmount());
                    for (ItemStack candidate : ing.getItems()) {
                        Optional<ContainedFluid> opt = FluidItemResolverRegistry.resolveContained(level, candidate);
                        if (opt.isPresent() && opt.get().fluid().getFluid().isSame(tankFluid.getFluid())) {
                            helper.accountSimpleStack(candidate.copyWithCount(Math.min(64, count)));
                            break;
                        }
                    }
                }
            }
        }
    }

    @Override
    public void clearCraftingContent() {
        for (int i = BigPotBlockEntity.INPUT_START; i < BigPotBlockEntity.INPUT_COUNT; i++) {
            blockEntity.getInventory().setStackInSlot(i, ItemStack.EMPTY);
        }
    }

    @Override
    public boolean recipeMatches(@NotNull Recipe<? super RecipeWrapper> recipe) {
        StationInput input = new StationInput(blockEntity.getInventory(), BigPotBlockEntity.INPUT_COUNT,
                blockEntity.getFluid(), blockEntity.getBlockState());
        if (recipe instanceof CookingPotRecipe cookingPot) {
            return BigPotCookingCompat.matches(cookingPot, input, level);
        }
        return recipe.matches(input, level);
    }

    @Override
    public int getResultSlotIndex() {
        return BigPotBlockEntity.MEAL_DISPLAY_SLOT;
    }

    @Override
    public int getGridWidth() {
        return 3;
    }

    @Override
    public int getGridHeight() {
        return 2;
    }

    @Override
    public int getSize() {
        return BigPotBlockEntity.INPUT_COUNT + 1;
    }

    @Override
    public @NotNull RecipeBookType getRecipeBookType() {
        return ModMenus.BIG_POT_RECIPE_BOOK;
    }

    @Override
    public boolean shouldMoveToInventory(int slotIndex) {
        return slotIndex < BigPotBlockEntity.INPUT_COUNT;
    }

    private static BigPotBlockEntity getBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        BlockEntity entity = playerInventory.player.level().getBlockEntity(extraData.readBlockPos());
        if (entity instanceof BigPotBlockEntity pot) {
            return pot;
        }
        throw new IllegalStateException("Expected BigPotBlockEntity at menu position, got " + entity);
    }

    private final class BigPotResultSlot extends SlotItemHandler {
        private final Player player;
        private int removeCount;

        private BigPotResultSlot(Player player, IItemHandler itemHandler, int index, int xPosition, int yPosition) {
            super(itemHandler, index, xPosition, yPosition);
            this.player = player;
        }

        @Override
        public boolean mayPlace(@NotNull ItemStack stack) {
            return false;
        }

        @Override
        public @NotNull ItemStack remove(int amount) {
            if (hasItem()) {
                removeCount += Math.min(amount, getItem().getCount());
            }
            return super.remove(amount);
        }

        @Override
        public void onTake(@NotNull Player takingPlayer, @NotNull ItemStack stack) {
            checkTakeAchievements(stack);
            super.onTake(takingPlayer, stack);
        }

        @Override
        protected void onQuickCraft(@NotNull ItemStack stack, int amount) {
            removeCount += amount;
            checkTakeAchievements(stack);
        }

        @Override
        protected void checkTakeAchievements(@NotNull ItemStack stack) {
            stack.onCraftedBy(player.level(), player, removeCount);
            if (!player.level().isClientSide) {
                blockEntity.awardUsedRecipesAndPopExperience(player);
            }
            removeCount = 0;
        }
    }
}
