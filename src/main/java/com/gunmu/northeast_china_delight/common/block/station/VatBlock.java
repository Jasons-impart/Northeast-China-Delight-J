package com.gunmu.northeast_china_delight.common.block.station;

import com.gunmu.northeast_china_delight.api.NcdTags;
import com.gunmu.northeast_china_delight.api.mechanic.VatSealRegistry;
import com.gunmu.northeast_china_delight.common.blockentity.VatBlockEntity;
import com.gunmu.northeast_china_delight.common.crafting.StationRecipes;
import com.gunmu.northeast_china_delight.common.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class VatBlock extends StationBlock {
    public VatBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new VatBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,
            BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.VAT.get(),
                (world, pos, block, entity) -> entity.tick());
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
            BlockPos neighbor, boolean moving) {
        if (pos.above().equals(neighbor) && level.getBlockEntity(pos) instanceof VatBlockEntity vat) {
            vat.onCoverChanged();
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        var held = player.getItemInHand(hand);
        if (held.getItem() instanceof BlockItem block && (VatSealRegistry.isSeal(held)
                || block.getBlock().defaultBlockState().is(NcdTags.Blocks.VAT_SEALS)
                || level.getRecipeManager().getAllRecipesFor(StationRecipes.VAT.get())
                        .stream().anyMatch(recipe -> recipe.getSealTag() != null
                                && block.getBlock().defaultBlockState().is(recipe.getSealTag())))) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        return level.getBlockEntity(pos) instanceof VatBlockEntity be && be.use(player, hand)
                ? InteractionResult.CONSUME : InteractionResult.PASS;
    }
}
