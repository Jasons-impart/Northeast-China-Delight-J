package com.gunmu.northeast_china_delight.api.recipe;

import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;

/** Exactly one of fluid and tag is set. A null FluidInput denotes a dry recipe. */
public record FluidInput(@Nullable Fluid fluid, @Nullable TagKey<Fluid> tag, int amount) {
    public FluidInput {
        if ((fluid == null) == (tag == null) || amount <= 0) {
            throw new IllegalArgumentException("Invalid fluid input");
        }
    }

    public boolean test(FluidStack stack) {
        return stack.getAmount() >= amount && (tag != null ? stack.getFluid().is(tag) : fluid == stack.getFluid());
    }
}
