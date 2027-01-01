package com.gunmu.northeast_china_delight.api.recipe;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.RecipeWrapper;

/** Recipe view of a station, excluding any output slots outside {@code inputSlots}. */
public final class StationInput extends RecipeWrapper {
    private final int inputSlots;
    private final FluidStack fluid;
    private final BlockState cover;

    public StationInput(IItemHandlerModifiable items, FluidStack fluid, BlockState cover) {
        this(items, Math.max(0, items.getSlots() - 1), fluid, cover);
    }

    public StationInput(IItemHandlerModifiable items, int inputSlots, FluidStack fluid, BlockState cover) {
        super(items);
        if (inputSlots < 0 || inputSlots > items.getSlots()) {
            throw new IllegalArgumentException("inputSlots out of range: " + inputSlots + " (slots=" + items.getSlots() + ")");
        }
        this.inputSlots = inputSlots;
        this.fluid = fluid.copy();
        this.cover = cover;
    }

    public FluidStack getFluid() {
        return fluid.copy();
    }

    public BlockState getCover() {
        return cover;
    }

    @Override
    public int getContainerSize() {
        return inputSlots;
    }
}
