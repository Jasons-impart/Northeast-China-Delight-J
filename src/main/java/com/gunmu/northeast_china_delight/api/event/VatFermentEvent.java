package com.gunmu.northeast_china_delight.api.event;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.fluids.FluidStack;

/** Cancel to keep the ingredients. Listeners can replace either product. */
@Cancelable
public final class VatFermentEvent extends StationEvent {
    private FluidStack output;
    private ItemStack item = ItemStack.EMPTY;

    public VatFermentEvent(Level level, BlockPos pos, ResourceLocation recipeId, FluidStack output) {
        super(level, pos, recipeId);
        this.output = output.copy();
    }

    public ItemStack getItem() {
        return item.copy();
    }

    public void setItem(ItemStack value) {
        item = value.copy();
    }

    public void setOutput(FluidStack value) {
        output = value.copy();
    }

    public FluidStack getOutput() {
        return output.copy();
    }

    /** Solid-only recipes have no fluid yield. */
    public void setAmount(int mb) {
        if (mb <= 0 || output.isEmpty()) {
            throw new IllegalArgumentException("A fluid recipe needs a positive yield");
        }
        output.setAmount(mb);
    }
}
