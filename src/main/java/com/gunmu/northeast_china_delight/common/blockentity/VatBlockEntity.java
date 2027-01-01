package com.gunmu.northeast_china_delight.common.blockentity;

import com.gunmu.northeast_china_delight.api.event.VatFermentEvent;
import com.gunmu.northeast_china_delight.common.advancement.ModAdvancements;
import com.gunmu.northeast_china_delight.common.crafting.StationRecipes;
import com.gunmu.northeast_china_delight.common.crafting.VatRecipe;
import com.gunmu.northeast_china_delight.common.registry.ModBlockEntities;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;

public final class VatBlockEntity extends BatchStation {
    private State state = State.IDLE;
    private ResourceLocation recipeId;
    private int remaining;
    private boolean check = true;

    public VatBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.VAT.get(), pos, state, 4, 4000);
    }

    public State getState() {
        return state;
    }

    public boolean use(Player player, InteractionHand hand) {
        int before = productFluid ? tank.getFluidAmount() : 0;
        boolean used = interact(player, hand);
        if (used && tank.getFluidAmount() < before) {
            StationUse.award(player, ModAdvancements.VAT_FLUID, "brew");
        }
        return used;
    }

    public void onCoverChanged() {
        check = true;
    }

    public void tick() {
        if (state == State.DONE) {
            return;
        }
        if (check) {
            check = false;
            VatRecipe recipe = findRecipe(StationRecipes.VAT.get(), createRecipeInput()).orElse(null);
            if (recipe == null) {
                if (state == State.FERMENTING) {
                    reset();
                }
                return;
            }
            if (state != State.FERMENTING || !recipe.getId().equals(recipeId)) {
                recipeId = recipe.getId();
                remaining = getBlockState().is(ModBlocks.CREATIVE_VAT.get()) ? 1 : recipe.getFermentationTicks();
                state = State.FERMENTING;
                markDirtyAndSync();
            }
        }
        if (state != State.FERMENTING) {
            return;
        }
        setChanged();
        if (--remaining > 0) {
            return;
        }
        if (!(level.getRecipeManager().byKey(recipeId).orElse(null) instanceof VatRecipe recipe)
                || !recipe.matches(createRecipeInput(), level)) {
            reset();
            return;
        }
        var event = new VatFermentEvent(level, worldPosition, recipeId, recipe.getFluidOutput());
        event.setItem(recipe.getResultItem(level.registryAccess()));
        if (MinecraftForge.EVENT_BUS.post(event)
                || !finish(recipe.getInputFluid(), event.getItem(), event.getOutput())) {
            reset();
        }
    }

    @Override
    protected boolean isOpen() {
        return state != State.FERMENTING;
    }

    @Override
    protected void onContentsChanged() {
        super.onContentsChanged();
        state = hasProduct() ? State.DONE : State.IDLE;
        check = state == State.IDLE;
    }

    @Override
    protected void writeStation(CompoundTag tag, boolean update) {
        super.writeStation(tag, update);
        tag.putString("State", state.name());
        if (!update && state == State.FERMENTING) {
            tag.putInt("Remaining", remaining);
            tag.putString("Recipe", recipeId.toString());
        }
    }

    @Override
    protected void readStation(CompoundTag tag, boolean update) {
        super.readStation(tag, update);
        state = tag.contains("State") ? State.valueOf(tag.getString("State")) : State.IDLE;
        if (!update) {
            remaining = tag.getInt("Remaining");
            recipeId = ResourceLocation.tryParse(tag.getString("Recipe"));
            check = true;
        }
    }

    private void reset() {
        state = State.IDLE;
        remaining = 0;
        recipeId = null;
        markDirtyAndSync();
    }

    public enum State { IDLE, FERMENTING, DONE }
}
