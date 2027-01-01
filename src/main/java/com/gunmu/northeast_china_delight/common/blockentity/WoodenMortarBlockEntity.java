package com.gunmu.northeast_china_delight.common.blockentity;

import com.gunmu.northeast_china_delight.api.event.MortarPoundEvent;
import com.gunmu.northeast_china_delight.common.advancement.ModAdvancements;
import com.gunmu.northeast_china_delight.common.crafting.StationRecipes;
import com.gunmu.northeast_china_delight.common.registry.ModBlockEntities;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;

import java.util.List;

public final class WoodenMortarBlockEntity extends BatchStation {
    private int hits;

    public WoodenMortarBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WOODEN_MORTAR.get(), pos, state, 1, 1000);
    }

    public boolean use(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(ModItems.WOODEN_MALLET.get())) {
            return interact(player, hand);
        }
        if (hasProduct()) {
            return false;
        }
        var recipe = findRecipe(StationRecipes.POUND.get(), createRecipeInput()).orElse(null);
        if (recipe == null) {
            return false;
        }
        if (++hits >= recipe.getStrikes()) {
            hits = 0;
            setChanged();
            var result = recipe.getResultItem(level.registryAccess());
            var event = new MortarPoundEvent(player, worldPosition, recipe.getId(),
                    result.isEmpty() ? List.of() : List.of(result));
            event.setFluid(recipe.getFluidOutput());
            if (MinecraftForge.EVENT_BUS.post(event)) {
                return false;
            }
            var outputs = event.getOutputs();
            if (!finish(recipe.getInputFluid(), outputs.isEmpty()
                    ? ItemStack.EMPTY : outputs.get(0), event.getFluid())) {
                return false;
            }
            for (int i = 1; i < outputs.size(); i++) {
                Block.popResource(level, worldPosition, outputs.get(i));
            }
        } else {
            setChanged();
        }
        held.hurtAndBreak(1, player, owner -> owner.broadcastBreakEvent(hand));
        StationUse.award(player, ModAdvancements.POUND, "pound");
        level.playSound(null, worldPosition, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 1, 0.8F);
        return true;
    }

    @Override
    protected void onContentsChanged() {
        super.onContentsChanged();
        hits = 0;
    }

    @Override
    protected void writeStation(CompoundTag tag, boolean update) {
        super.writeStation(tag, update);
        if (!update) {
            tag.putInt("Hits", hits);
        }
    }

    @Override
    protected void readStation(CompoundTag tag, boolean update) {
        super.readStation(tag, update);
        hits = tag.getInt("Hits");
    }
}
