package com.gunmu.northeast_china_delight.common.blockentity;

import com.gunmu.northeast_china_delight.api.recipe.FluidInput;
import com.gunmu.northeast_china_delight.api.recipe.StationInput;
import com.gunmu.northeast_china_delight.common.blockentity.base.AbstractStationBlockEntity;
import com.gunmu.northeast_china_delight.common.util.WaterContainerHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;

import static net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;

/** One item per ingredient slot, one output slot and one shared tank. */
public abstract class BatchStation extends AbstractStationBlockEntity {
    protected final int output;
    protected boolean productFluid;

    BatchStation(BlockEntityType<?> type, BlockPos pos, BlockState state, int inputs, int capacity) {
        this(type, pos, state, inputs, inputs + 1, capacity);
    }

    BatchStation(BlockEntityType<?> type, BlockPos pos, BlockState state, int inputs, int totalSlots, int capacity) {
        super(type, pos, state, totalSlots, requirePositiveCapacity(capacity));
        if (totalSlots <= inputs) {
            throw new IllegalArgumentException("BatchStation totalSlots must exceed inputs: " + totalSlots);
        }
        output = inputs;
    }

    private static int requirePositiveCapacity(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("BatchStation requires positive tank capacity, got " + capacity);
        }
        return capacity;
    }

    protected StationInput createRecipeInput() {
        return new StationInput(inventory, output, tank.getFluid(), level.getBlockState(worldPosition.above()));
    }

    public FluidStack getFluid() {
        return tank.getFluid().copy();
    }

    public ItemStack getOutput() {
        return getDisplayItem(output);
    }

    protected boolean hasProduct() {
        return productFluid || !inventory.getStackInSlot(output).isEmpty();
    }

    protected boolean isOpen() {
        return true;
    }

    protected boolean acceptsContainerIngredient(ItemStack stack) {
        return false;
    }

    protected boolean canServe() {
        return true;
    }

    protected boolean interact(Player player, InteractionHand hand) {
        if (!isOpen()) {
            return false;
        }
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty()) {
            return takeItem(player);
        }
        if (WaterContainerHelper.tryPourInto(player, hand, held, getFluidHandler(null),
                (p, replacement) -> exchange(p, hand, replacement))) {
            return true;
        }
        if (WaterContainerHelper.tryCollectFrom(player, hand, held, tank,
                (p, replacement) -> exchange(p, hand, replacement))) {
            return true;
        }
        if (FluidUtil.getFluidHandler(held.copyWithCount(1)).isPresent()) {
            return useFluidContainer(player, hand, held);
        }
        if (WaterContainerHelper.isFluidContainerItem(held)) {
            return acceptsContainerIngredient(held) && addIngredient(player, hand);
        }
        return addIngredient(player, hand);
    }

    /** 仅尝试处理手持流体容器（水盆、水瓶、水桶及第三方流体容器）的装卸液交互。 */
    protected boolean interactFluidOnly(Player player, InteractionHand hand) {
        if (!isOpen()) {
            return false;
        }
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty()) {
            return false;
        }
        if (WaterContainerHelper.tryPourInto(player, hand, held, getFluidHandler(null),
                (p, replacement) -> exchange(p, hand, replacement))) {
            return true;
        }
        if (WaterContainerHelper.tryCollectFrom(player, hand, held, tank,
                (p, replacement) -> exchange(p, hand, replacement))) {
            return true;
        }
        if (FluidUtil.getFluidHandler(held.copyWithCount(1)).isPresent()) {
            return FluidUtil.interactWithFluidHandler(player, hand, getFluidHandler(null));
        }
        return false;
    }

    protected boolean finish(FluidInput input, ItemStack item, FluidStack fluid) {
        if (item.isEmpty() && fluid.isEmpty() || fluid.getAmount() > tank.getCapacity()
                || !fluid.isEmpty() && tank.getFluidAmount() != (input == null ? 0 : input.amount())) {
            return false;
        }
        batch(() -> {
            for (int i = 0; i < output; i++) {
                ItemStack stack = inventory.extractItem(i, 1, false);
                if (!stack.isEmpty()) {
                    Block.popResource(level, worldPosition, stack.getCraftingRemainingItem());
                }
            }
            if (input != null) {
                tank.drain(input.amount(), EXECUTE);
            }
            productFluid = !fluid.isEmpty();
            if (productFluid) {
                tank.fill(fluid, EXECUTE);
            }
            inventory.setStackInSlot(output, item.copy());
        });
        return true;
    }

    @Override
    protected void onContentsChanged() {
        if (tank.isEmpty()) {
            productFluid = false;
        }
    }

    @Override
    protected void writeStation(CompoundTag tag, boolean update) {
        tag.putBoolean("ProductFluid", productFluid);
    }

    @Override
    protected void readStation(CompoundTag tag, boolean update) {
        productFluid = tag.getBoolean("ProductFluid");
    }

    @Override
    protected IItemHandler getItemHandler(Direction side) {
        return new BatchItemHandler();
    }

    @Override
    protected IFluidHandler getFluidHandler(Direction side) {
        return new BatchFluidHandler();
    }

    private boolean takeItem(Player player) {
        for (int i = output; i >= 0; i--) {
            if (inventory.getStackInSlot(i).isEmpty()) {
                continue;
            }
            if (i == output && !canServe()) {
                return false;
            }
            StationUse.give(player, inventory.extractItem(i, 64, false));
            return true;
        }
        return false;
    }

    private boolean useFluidContainer(Player player, InteractionHand hand, ItemStack held) {
        if (FluidUtil.interactWithFluidHandler(player, hand, getFluidHandler(null))) {
            return true;
        }
        return acceptsContainerIngredient(held) && addIngredient(player, hand);
    }

    private boolean addIngredient(Player player, InteractionHand hand) {
        if (hasProduct()) {
            return false;
        }
        for (int i = 0; i < output; i++) {
            if (inventory.getStackInSlot(i).isEmpty()) {
                inventory.setStackInSlot(i, StationUse.take(player, hand));
                return true;
            }
        }
        return false;
    }

    private static void exchange(Player player, InteractionHand hand, ItemStack replacement) {
        if (player.getAbilities().instabuild) {
            return;
        }
        StationUse.take(player, hand);
        StationUse.give(player, replacement);
    }

    private final class BatchItemHandler implements IItemHandler {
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
            return slot == output ? 64 : 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < output && isOpen() && !hasProduct();
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack.isEmpty() || !isItemValid(slot, stack) || !getStackInSlot(slot).isEmpty()) {
                return stack;
            }
            if (!simulate) {
                inventory.setStackInSlot(slot, stack.copyWithCount(1));
            }
            return stack.copyWithCount(stack.getCount() - 1);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == output && canServe() ? inventory.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }
    }

    private final class BatchFluidHandler implements IFluidHandler {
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
            return isOpen() && !hasProduct();
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return isFluidValid(0, resource) ? tank.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return isOpen() ? tank.drain(resource, action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int amount, FluidAction action) {
            return isOpen() ? tank.drain(amount, action) : FluidStack.EMPTY;
        }
    }
}
