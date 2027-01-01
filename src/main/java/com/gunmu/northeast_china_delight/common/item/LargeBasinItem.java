package com.gunmu.northeast_china_delight.common.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class LargeBasinItem extends ItemNameBlockItem implements Equipable {
    /** 只添加护甲属性，避免继承 ArmorItem 的耐久和附魔行为。 */
    private static final UUID ARMOR_MODIFIER_ID = UUID.fromString("6f2f5d1e-6e2a-4a3d-9f0e-1b7c4d5a8e11");

    public LargeBasinItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.HEAD;
    }

    /** Equipable 只指定装备槽，右键空气仍需手动处理穿戴。 */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        InteractionResultHolder<ItemStack> scooped = scoopWater(level, player, hand);
        if (scooped != null) {
            return scooped;
        }
        if (getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE).getType() == HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(player.getItemInHand(hand));
        }
        return this.equipSingleBasin(level, player, hand);
    }

    /** 隔水点到水底时返回 PASS，让 {@link #use} 优先舀水。 */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && aimsAtWaterSource(context.getLevel(), player)) {
            return InteractionResult.PASS;
        }
        return super.useOn(context);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        if (slot != EquipmentSlot.HEAD) {
            return super.getDefaultAttributeModifiers(slot);
        }
        return ImmutableMultimap.<Attribute, AttributeModifier>builder()
                .putAll(super.getDefaultAttributeModifiers(slot))
                .put(Attributes.ARMOR,
                        new AttributeModifier(ARMOR_MODIFIER_ID, "large_basin_armor",
                                1.0D, AttributeModifier.Operation.ADDITION))
                .build();
    }

    /** 每次只装备一个空盆，防止整组进入头盔槽。 */
    private InteractionResultHolder<ItemStack> equipSingleBasin(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        EquipmentSlot slot = this.getEquipmentSlot();
        ItemStack equipped = player.getItemBySlot(slot);
        if (equipped.is(this) || (!player.isCreative() && hasBindingCurse(equipped))) {
            return InteractionResultHolder.fail(held);
        }
        if (!level.isClientSide) {
            player.awardStat(Stats.ITEM_USED.get(this));
            player.setItemSlot(slot, held.copyWithCount(1));
            if (player.getAbilities().instabuild) {
                if (!equipped.isEmpty() && !player.getInventory().add(equipped.copy())) {
                    player.drop(equipped.copy(), false);
                }
                return InteractionResultHolder.sidedSuccess(held, false);
            }
            if (held.getCount() == 1) {
                return InteractionResultHolder.sidedSuccess(equipped.copy(), false);
            }
            held.shrink(1);
            if (!equipped.isEmpty() && !player.getInventory().add(equipped.copy())) {
                player.drop(equipped.copy(), false);
            }
            return InteractionResultHolder.sidedSuccess(held, false);
        }
        return InteractionResultHolder.sidedSuccess(held, true);
    }

    private static boolean hasBindingCurse(ItemStack stack) {
        return EnchantmentHelper.hasBindingCurse(stack);
    }

    private static boolean aimsAtWaterSource(Level level, Player player) {
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return false;
        }
        var fluid = level.getFluidState(hit.getBlockPos());
        return fluid.is(FluidTags.WATER) && fluid.isSource();
    }

    @Nullable
    private InteractionResultHolder<ItemStack> scoopWater(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return null;
        }
        BlockPos pos = hit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (!state.getFluidState().is(FluidTags.WATER) || !state.getFluidState().isSource()
                || !(state.getBlock() instanceof BucketPickup pickup)) {
            return null;
        }
        Direction side = hit.getDirection();
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos.relative(side), side, stack)) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide) {
            ItemStack picked = pickup.pickupBlock(level, pos, state);
            if (picked.isEmpty()) {
                return InteractionResultHolder.fail(stack);
            }
            pickup.getPickupSound(state).ifPresent(sound ->
                    level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F));
            level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
            player.awardStat(Stats.ITEM_USED.get(this));
        }
        ItemStack filled = ItemUtils.createFilledResult(stack, player, new ItemStack(ModItems.WATER_BASIN.get()));
        return InteractionResultHolder.sidedSuccess(filled, level.isClientSide());
    }
}
