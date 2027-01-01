package com.gunmu.northeast_china_delight.common.item;

import com.gunmu.northeast_china_delight.common.blockentity.BasinStandBlockEntity;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class WaterBasinItem extends ItemNameBlockItem {
    private static final String TAG_WASH_USES = "WashUses";

    public WaterBasinItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    public static int getWashUses(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? 0
                : Math.max(0, Math.min(BasinStandBlockEntity.USES_BEFORE_EMPTY, tag.getInt(TAG_WASH_USES)));
    }

    public static ItemStack withWashUses(ItemStack stack, int uses) {
        int clamped = Math.max(0, Math.min(BasinStandBlockEntity.USES_BEFORE_EMPTY, uses));
        if (clamped <= 0) {
            return stack;
        }
        stack.getOrCreateTag().putInt(TAG_WASH_USES, clamped);
        return stack;
    }

    /** 潜行时返回 PASS，让 {@link #use} 处理倒水。 */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isSecondaryUseActive()) {
            return InteractionResultHolder.pass(stack);
        }
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }
        BlockPos pos = hit.getBlockPos();
        Direction side = hit.getDirection();
        BlockPos beside = pos.relative(side);
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(beside, side, stack)) {
            return InteractionResultHolder.fail(stack);
        }
        BlockState state = level.getBlockState(pos);
        BlockPos target = state.getBlock() instanceof LiquidBlockContainer ? pos : beside;
        if (!((BucketItem) Items.WATER_BUCKET).emptyContents(player, level, target, hit)) {
            return InteractionResultHolder.fail(stack);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        ItemStack result = player.getAbilities().instabuild
                ? stack
                : ItemUtils.createFilledResult(stack, player, new ItemStack(ModItems.LARGE_BASIN.get()));
        return InteractionResultHolder.sidedSuccess(result, level.isClientSide());
    }
}
