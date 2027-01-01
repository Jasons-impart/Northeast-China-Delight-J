package com.gunmu.northeast_china_delight.api.event;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.Cancelable;

/** Cancel to restart cooking with inputs intact. The slot index is zero-based. */
@Cancelable
public final class GrillCookEvent extends StationEvent {
    private ItemStack output;
    private final int slot;

    public GrillCookEvent(Level level, BlockPos pos, ResourceLocation recipeId, int slot, ItemStack output) {
        super(level, pos, recipeId);
        this.slot = slot;
        setOutput(output);
    }

    public int getSlot() {
        return slot;
    }

    public ItemStack getOutput() {
        return output.copy();
    }

    public void setOutput(ItemStack value) {
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Use cancellation to suppress cooking");
        }
        output = value.copy();
    }
}
