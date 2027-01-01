package com.gunmu.northeast_china_delight.api.event;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;

/** Posted on the last strike, before damaging the tool. Results have already been rolled once. */
@Cancelable
public final class MortarPoundEvent extends StationEvent {
    private FluidStack fluid = FluidStack.EMPTY;

    private final Player player;
    private List<ItemStack> outputs;

    public MortarPoundEvent(Player player, BlockPos pos, ResourceLocation recipeId, List<ItemStack> outputs) {
        super(player.level(), pos, recipeId);
        this.player = player;
        setOutputs(outputs);
    }

    public FluidStack getFluid() {
        return fluid.copy();
    }

    public void setFluid(FluidStack value) {
        fluid = value.copy();
    }

    public Player getPlayer() {
        return player;
    }

    public List<ItemStack> getOutputs() {
        return outputs.stream().map(ItemStack::copy).toList();
    }

    public void setOutputs(List<ItemStack> values) {
        outputs = values.stream().map(ItemStack::copy).toList();
    }
}
