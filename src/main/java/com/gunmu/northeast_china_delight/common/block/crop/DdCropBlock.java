package com.gunmu.northeast_china_delight.common.block.crop;

import com.gunmu.northeast_china_delight.common.util.DdStacks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class DdCropBlock extends CropBlock {
    public static final int SHEARED_AGE = 4;

    private final Supplier<? extends ItemLike> seed;

    @Nullable
    private final Supplier<? extends ItemLike> shearsHarvest;

    public DdCropBlock(BlockBehaviour.Properties properties, Supplier<? extends ItemLike> seed) {
        this(properties, seed, null);
    }

    public DdCropBlock(BlockBehaviour.Properties properties, Supplier<? extends ItemLike> seed,
            @Nullable Supplier<? extends ItemLike> shearsHarvest) {
        super(properties);
        this.seed = seed;
        this.shearsHarvest = shearsHarvest;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return this.seed.get();
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.shearsHarvest != null && stack.is(Items.SHEARS) && this.isMaxAge(state)) {
            if (!level.isClientSide) {
                popResource(level, pos, new ItemStack(this.shearsHarvest.get()));
                level.setBlock(pos, this.getStateForAge(SHEARED_AGE), 2);
                DdStacks.hurtAndBreak(stack, 1, player, hand);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.use(state, level, pos, player, hand, hit);
    }
}
