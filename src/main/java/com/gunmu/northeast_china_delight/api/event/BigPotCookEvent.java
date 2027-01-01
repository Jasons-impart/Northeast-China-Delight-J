package com.gunmu.northeast_china_delight.api.event;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.Cancelable;

/** Cancel to restart cooking with inputs intact. The output count determines the number of servings. */
@Cancelable
public final class BigPotCookEvent extends StationEvent {
    private ItemStack output;

    public BigPotCookEvent(Level level, BlockPos pos, ResourceLocation recipeId, ItemStack output) {
        super(level, pos, recipeId);
        setOutput(output);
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
