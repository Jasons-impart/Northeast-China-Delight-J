package com.gunmu.northeast_china_delight.common.item;

import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.gunmu.northeast_china_delight.common.util.DdStacks;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;

/** 大灶优先处理盖锅交互，未消耗交互时才举盖格挡。 */
public class PotLidItem extends Item implements Equipable {
    public static final float BLOCKED_FRACTION = 0.3F;
    public static final int DURABILITY = 64;
    private static final float AXE_WEAR = 0.6F;
    private static final int AXE_COOLDOWN = 100;
    private static final int USE_DURATION = 72000;
    private static final float BLOCK_SOUND_PITCH = 0.5F;

    public PotLidItem(Properties properties) {
        super(properties);
    }

    /** 关闭原版按伤害扣耐久的机制，避免与锅盖的磨损叠加。 */
    public static void onShieldBlock(ShieldBlockEvent event) {
        LivingEntity blocker = event.getEntity();
        ItemStack lid = blocker.getUseItem();
        if (!lid.is(ModItems.BIG_POT_LID.get())) {
            return;
        }
        event.setBlockedDamage(event.getOriginalBlockedDamage() * blockedFraction(blocker));
        event.setShieldTakesDamage(false);
        playBlockSound(blocker);
        wear(blocker, lid, event.getDamageSource());
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return USE_DURATION;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.OFFHAND;
    }

    /** Forge 通过工具动作识别可格挡的物品。 */
    @Override
    public boolean canPerformAction(ItemStack stack, ToolAction toolAction) {
        return ToolActions.DEFAULT_SHIELD_ACTIONS.contains(toolAction);
    }

    private static float blockedFraction(LivingEntity blocker) {
        return NortheastOutfit.isComplete(blocker) ? NortheastOutfit.LID_BLOCKED_FRACTION : BLOCKED_FRACTION;
    }

    /** 静默扣耐久，避免原版破损音效与木质音效重叠。 */
    private static void wear(LivingEntity blocker, ItemStack lid, DamageSource source) {
        if (blocker.level().isClientSide() || !(blocker instanceof Player player)) {
            return;
        }
        boolean axe = !source.is(DamageTypeTags.IS_PROJECTILE)
                && source.getDirectEntity() instanceof LivingEntity attacker && attacker.canDisableShield();
        ItemStack before = lid.copy();
        DdStacks.hurtAndBreakSilently(lid, axe ? Math.round(lid.getMaxDamage() * AXE_WEAR) : 1, player);
        if (lid.isEmpty()) {
            player.stopUsingItem();
            playDoorSound(player, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR);
            if (player.level() instanceof ServerLevel server) {
                server.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, before), player.getX(),
                        player.getY(0.6), player.getZ(), 8, 0.2, 0.15, 0.2, 0.05);
            }
        } else if (axe) {
            player.getCooldowns().addCooldown(lid.getItem(), AXE_COOLDOWN);
            playDoorSound(player, SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR);
        }
    }

    private static void playBlockSound(LivingEntity blocker) {
        if (blocker.level().isClientSide()) {
            return;
        }
        blocker.level().playSound(null, blocker.getX(), blocker.getY(), blocker.getZ(), SoundEvents.WOOD_HIT,
                blocker.getSoundSource(), 1.0F, BLOCK_SOUND_PITCH * (0.9F + blocker.getRandom().nextFloat() * 0.2F));
    }

    /** 服务端广播时不排除持盾玩家，确保本人也能听到音效。 */
    private static void playDoorSound(LivingEntity entity, SoundEvent sound) {
        RandomSource random = entity.getRandom();
        entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), sound, entity.getSoundSource(),
                2.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
    }

}
