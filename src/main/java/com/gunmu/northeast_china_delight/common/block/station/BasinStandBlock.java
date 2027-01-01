package com.gunmu.northeast_china_delight.common.block.station;

import com.gunmu.northeast_china_delight.common.advancement.ModAdvancements;
import com.gunmu.northeast_china_delight.common.block.decor.FacingDecorBlock;
import com.gunmu.northeast_china_delight.common.blockentity.BasinStandBlockEntity;
import com.gunmu.northeast_china_delight.common.item.WaterBasinItem;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.gunmu.northeast_china_delight.common.util.WaterContainerHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class BasinStandBlock extends FacingDecorBlock implements EntityBlock {
    public static final EnumProperty<Basin> BASIN = EnumProperty.create("basin", Basin.class);

    private static final VoxelShape STAND_SHAPE = Block.box(1, 0, 1, 15, 16, 15);

    private static final int HEAL_DURATION_TICKS = 3 * 20;

    private static final int HEAL_COOLDOWN_TICKS = 5 * 20;

    /** 治疗冷却随玩家持久保存，换架或跨维度也不会重置。 */
    private static final String TAG_HEAL_READY_AT = "northeast_china_delight:basin_stand_heal_ready_at";

    public BasinStandBlock(BlockBehaviour.Properties properties) {
        super(properties, STAND_SHAPE, true);
        registerDefaultState(defaultBlockState().setValue(BASIN, Basin.NONE));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BasinStandBlockEntity(pos, state);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hitResult) {
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty()) {
            // 只认空主手，避免主手交互失败后由空副手误取盆。
            return hand == InteractionHand.MAIN_HAND
                    ? handleEmptyHand(state, level, pos, player) : InteractionResult.PASS;
        }
        return useBasin(held, state, level, pos, player, hand);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BASIN);
    }

    private static InteractionResult handleEmptyHand(BlockState state, Level level, BlockPos pos, Player player) {
        if (state.getValue(BASIN) == Basin.WATER && !player.isSecondaryUseActive()) {
            return wash(state, level, pos, player);
        }
        return takeBasin(state, level, pos, player);
    }

    /** 治疗冷却不影响洗脸次数，最后一次洗完才清空水盆。 */
    private static InteractionResult wash(BlockState state, Level level, BlockPos pos, Player player) {
        if (level instanceof ServerLevel server) {
            if (player instanceof ServerPlayer serverPlayer) {
                ModAdvancements.award(serverPlayer, ModAdvancements.WASH_FACE, "wash");
            }
            double x = pos.getX() + 0.5;
            double y = pos.getY() + 0.75;
            double z = pos.getZ() + 0.5;
            server.sendParticles(ParticleTypes.SPLASH, x, y, z, 16, 0.22, 0.08, 0.22, 0.06);
            server.sendParticles(ParticleTypes.FALLING_WATER, x, y + 0.03, z, 6, 0.16, 0.01, 0.16, 0.0);
            if (tryStartHealing(player, server.getServer().overworld().getGameTime())) {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, HEAL_DURATION_TICKS, 0));
            }
            if (level.getBlockEntity(pos) instanceof BasinStandBlockEntity stand) {
                if (stand.getUses() >= BasinStandBlockEntity.USES_BEFORE_EMPTY) {
                    level.setBlock(pos, state.setValue(BASIN, Basin.BASIN), Block.UPDATE_ALL);
                    level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                } else {
                    stand.setUses(stand.getUses() + 1);
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static boolean tryStartHealing(Player player, long gameTime) {
        CompoundTag data = player.getPersistentData();
        long readyAt = data.getLong(TAG_HEAL_READY_AT);
        if (gameTime < readyAt) {
            return false;
        }
        data.putLong(TAG_HEAL_READY_AT, gameTime + HEAL_COOLDOWN_TICKS);
        return true;
    }

    private static InteractionResult takeBasin(BlockState state, Level level, BlockPos pos, Player player) {
        Basin basin = state.getValue(BASIN);
        if (basin == Basin.NONE) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            int washUses = basin == Basin.WATER && level.getBlockEntity(pos) instanceof BasinStandBlockEntity stand
                    ? stand.getUses() : 0;
            level.setBlock(pos, state.setValue(BASIN, Basin.NONE), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, 1.0F);
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            ItemStack item = basin == Basin.WATER
                    ? WaterBasinItem.withWashUses(basin.toItem(), washUses)
                    : basin.toItem();
            if (!player.getInventory().add(item)) {
                player.drop(item, false);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static InteractionResult useBasin(ItemStack held, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand) {
        Basin basin = state.getValue(BASIN);
        if (basin == Basin.NONE) {
            Basin put = held.is(ModItems.LARGE_BASIN.get()) ? Basin.BASIN
                    : held.is(ModItems.WATER_BASIN.get()) ? Basin.WATER : null;
            if (put == null) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide) {
                int washUses = put == Basin.WATER ? WaterBasinItem.getWashUses(held) : 0;
                level.setBlock(pos, state.setValue(BASIN, put), Block.UPDATE_ALL);
                if (put == Basin.WATER && washUses > 0
                        && level.getBlockEntity(pos) instanceof BasinStandBlockEntity stand) {
                    stand.setUses(washUses);
                }
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        boolean pour = basin == Basin.BASIN && (held.is(Items.WATER_BUCKET) || held.is(ModItems.WATER_BASIN.get()));
        boolean scoop = basin == Basin.WATER && (held.is(Items.BUCKET) || held.is(ModItems.LARGE_BASIN.get()));
        if (!pour && !scoop) {
            return InteractionResult.PASS;
        }
        if (scoop && held.is(Items.BUCKET)
                && level.getBlockEntity(pos) instanceof BasinStandBlockEntity stand && stand.getUses() > 0) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            int washUses = pour
                    ? (held.is(ModItems.WATER_BASIN.get()) ? WaterBasinItem.getWashUses(held) : 0)
                    : (level.getBlockEntity(pos) instanceof BasinStandBlockEntity stand ? stand.getUses() : 0);
            boolean withBasin = held.is(ModItems.WATER_BASIN.get()) || held.is(ModItems.LARGE_BASIN.get());
            ItemStack result = pour
                    ? new ItemStack(withBasin ? ModItems.LARGE_BASIN.get() : Items.BUCKET)
                    : WaterContainerHelper.fillFromWaterSource(held);
            if (result == null) {
                return InteractionResult.PASS;
            }
            if (scoop && withBasin && washUses > 0) {
                result = WaterBasinItem.withWashUses(result, washUses);
            }
            player.awardStat(Stats.ITEM_USED.get(held.getItem()));
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, result));
            level.setBlock(pos, state.setValue(BASIN, pour ? Basin.WATER : Basin.BASIN), Block.UPDATE_ALL);
            if (pour && washUses > 0 && level.getBlockEntity(pos) instanceof BasinStandBlockEntity stand) {
                stand.setUses(washUses);
            }
            level.playSound(null, pos, pour ? SoundEvents.BUCKET_EMPTY : SoundEvents.BUCKET_FILL,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(player, pour ? GameEvent.FLUID_PLACE : GameEvent.FLUID_PICKUP, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public enum Basin implements StringRepresentable {
        NONE("none"), BASIN("basin"), WATER("water");
        private final String name;

        Basin(String name) {
            this.name = name;
        }

        ItemStack toItem() {
            return new ItemStack(this == WATER ? ModItems.WATER_BASIN.get() : ModItems.LARGE_BASIN.get());
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
