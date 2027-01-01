package com.gunmu.northeast_china_delight.common.blockentity.base;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.templates.FluidTank;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** World-facing station with optional fluid storage. A capacity of zero disables the tank. */
public abstract class AbstractStationBlockEntity extends BlockEntity {
    protected final ItemStackHandler inventory;
    @Nullable
    protected final FluidTank tank;
    private final Map<Direction, LazyOptional<IItemHandler>> items = new HashMap<>();
    private final Map<Direction, LazyOptional<IFluidHandler>> fluids = new HashMap<>();
    private final Map<RecipeType<?>, RecipeManager.CachedCheck<?, ?>> recipes = new HashMap<>();
    @Nullable
    private CompoundTag lastSent;
    private boolean loading;
    private boolean capsValid = true;

    private boolean batching;

    protected AbstractStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state,
            int slots, int tankCapacity) {
        super(type, pos, state);
        inventory = new ItemStackHandler(slots) {
            @Override
            protected void onContentsChanged(int slot) {
                handleContentsChanged();
            }
        };
        tank = tankCapacity <= 0 ? null : new FluidTank(tankCapacity) {
            @Override
            protected void onContentsChanged() {
                handleContentsChanged();
            }
        };
    }

    protected void onContentsChanged() {
    }

    /** Commit an entire batch before exposing its new state to observers. */
    protected final void batch(Runnable action) {
        batching = true;
        try {
            action.run();
        } finally {
            batching = false;
            handleContentsChanged();
        }
    }

    public final ItemStack getDisplayItem(int slot) {
        return inventory.getStackInSlot(slot).copy();
    }

    public void dropContents() {
        if (level == null || level.isClientSide) {
            return;
        }
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Block.popResource(level, worldPosition, stack.copy());
            }
        }
    }

    /** Return a restricted wrapper or null to close a face. A null face is an unsided request. */
    @Nullable
    protected IItemHandler getItemHandler(@Nullable Direction side) {
        return inventory.getSlots() == 0 ? null : inventory;
    }

    @Nullable
    protected IFluidHandler getFluidHandler(@Nullable Direction side) {
        return tank;
    }

    /** Invalidate existing references when the station rotates or changes its automation rules. */
    protected final void resetFaces() {
        items.values().forEach(LazyOptional::invalidate);
        fluids.values().forEach(LazyOptional::invalidate);
        items.clear();
        fluids.clear();
    }

    /** Forge rechecks the last successful id against the current recipe manager on every query. */
    @SuppressWarnings("unchecked")
    protected final <C extends Container, R extends Recipe<C>> Optional<R> findRecipe(RecipeType<R> type, C input) {
        if (level == null) {
            return Optional.empty();
        }
        var check = (RecipeManager.CachedCheck<C, R>) recipes.computeIfAbsent(type,
                key -> RecipeManager.createCheck(type));
        return check.getRecipeFor(input, level);
    }

    /** Override for station-specific data. Exclude server-only fields from client updates. */
    protected void writeStation(CompoundTag tag, boolean clientUpdate) {
    }

    protected void readStation(CompoundTag tag, boolean clientUpdate) {
    }

    /** Mark the chunk for disk save without notifying neighbors/comparators every tick. */
    protected final void markChunkDirtyOnly() {
        if (loading || level == null || level.isClientSide || isRemoved()) {
            return;
        }
        level.blockEntityChanged(worldPosition);
    }

    /** Call on mutations only. Use markChunkDirtyOnly() for private counters that advance every tick. */
    protected final void markDirtyAndSync() {
        if (loading || level == null || level.isClientSide || isRemoved()) {
            return;
        }
        setChanged();
        CompoundTag update = getUpdateTag();
        if (update.equals(lastSent)) {
            return;
        }
        lastSent = update;
        BlockState state = getBlockState();
        level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (!capsValid || isRemoved()) {
            return LazyOptional.empty();
        }
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            return items.computeIfAbsent(side, face -> optional(getItemHandler(face))).cast();
        }
        if (cap == ForgeCapabilities.FLUID_HANDLER) {
            return fluids.computeIfAbsent(side, face -> optional(getFluidHandler(face))).cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        capsValid = false;
        resetFaces();
        recipes.clear();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        capsValid = true;
    }

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        if (!capsValid) {
            reviveCaps();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        writeContents(tag, false);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        readContents(tag, false);
        lastSent = getUpdateTag();
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag update = new CompoundTag();
        writeContents(update, true);
        return update;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        readContents(tag, true);
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet) {
        if (packet.getTag() != null) {
            handleUpdateTag(packet.getTag());
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private void handleContentsChanged() {
        if (!loading && !batching) {
            onContentsChanged();
            markDirtyAndSync();
        }
    }

    private static <T> LazyOptional<T> optional(@Nullable T value) {
        return value == null ? LazyOptional.empty() : LazyOptional.of(() -> value);
    }

    private void writeContents(CompoundTag tag, boolean clientUpdate) {
        tag.put("Inventory", inventory.serializeNBT());
        if (tank != null) {
            tag.put("Tank", tank.writeToNBT(new CompoundTag()));
        }
        writeStation(tag, clientUpdate);
    }

    private void readContents(CompoundTag tag, boolean clientUpdate) {
        loading = true;
        try {
            CompoundTag saved = tag.getCompound("Inventory").copy();
            saved.putInt("Size", inventory.getSlots());
            inventory.deserializeNBT(saved);
            if (tank != null) {
                tank.readFromNBT(tag.getCompound("Tank"));
            }
            readStation(tag, clientUpdate);
        } finally {
            loading = false;
        }
    }
}
