package com.gunmu.northeast_china_delight.common.block.station;

import com.gunmu.northeast_china_delight.api.mechanic.ICapabilityProxyBlock;
import com.gunmu.northeast_china_delight.common.advancement.ModAdvancements;
import com.gunmu.northeast_china_delight.common.block.decor.FacingDecorBlock;
import com.gunmu.northeast_china_delight.common.block.feast.DishBlock;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import com.gunmu.northeast_china_delight.common.util.WaterContainerHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

public class HandPumpBlock extends FacingDecorBlock {
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    /** 出水槽和压把不计入选框。 */
    public static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 16, 12);
    public static final VoxelShape UPPER_SHAPE = Block.box(4, 0, 4, 12, 9.65, 12);
    private static final double MOUTH_FORWARD = 0.6;
    private static final double MOUTH_Y = 0.7;
    private static final int PUMP_WATER_MB = 1000;

    public HandPumpBlock(BlockBehaviour.Properties properties) {
        super(properties, SHAPE, true);
        registerDefaultState(defaultBlockState().setValue(HALF, DoubleBlockHalf.LOWER).setValue(POWERED, false));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HALF) == DoubleBlockHalf.UPPER ? UPPER_SHAPE : SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShape(state, level, pos, context);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (pos.getY() >= level.getMaxBuildHeight() - 1 || !level.getBlockState(pos.above()).canBeReplaced(context)) {
            return null;
        }
        BlockState state = super.getStateForPlacement(context);
        // 记录放置时的电平，避免在已通电处误触发一次。
        boolean powered = level.hasNeighborSignal(pos) || level.hasNeighborSignal(pos.above());
        return state == null ? null : state.setValue(HALF, DoubleBlockHalf.LOWER).setValue(POWERED, powered);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
            @Nullable LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        DoubleBlockHalf half = state.getValue(HALF);
        if (direction.getAxis() == Direction.Axis.Y && (half == DoubleBlockHalf.LOWER) == (direction == Direction.UP)) {
            return neighborState.is(this) && neighborState.getValue(HALF) != half
                    ? state.setValue(FACING, neighborState.getValue(FACING))
                            .setValue(POWERED, neighborState.getValue(POWERED))
                    : Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        removeLowerHalfInCreative(level, pos, state, player);
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HALF, POWERED);
    }

    /** 两半共用通电状态，确保每个上升沿只压水一次。 */
    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos,
            boolean movedByPiston) {
        if (level.isClientSide) {
            return;
        }
        BlockPos other = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
        boolean powered = level.hasNeighborSignal(pos) || level.hasNeighborSignal(other);
        if (powered == state.getValue(POWERED)) {
            return;
        }
        level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
        BlockState otherState = level.getBlockState(other);
        if (otherState.is(this)) {
            level.setBlock(other, otherState.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
        }
        if (powered && level instanceof ServerLevel server) {
            pumpOnce(server, base(state, pos), state.getValue(FACING), null);
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hitResult) {
        InteractionResult result = pump(state, player.getItemInHand(hand), level, base(state, pos), player, hand);
        return result == InteractionResult.PASS && hand == InteractionHand.MAIN_HAND
                ? splash(state, level, pos, player)
                : result;
    }

    /** 仅下半格有掉落，破坏上半格时也要遵守采集条件。 */
    private static void removeLowerHalfInCreative(Level level, BlockPos pos, BlockState state, Player player) {
        if (level.isClientSide || state.getValue(HALF) != DoubleBlockHalf.UPPER) {
            return;
        }
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        if (!belowState.is(state.getBlock()) || belowState.getValue(HALF) != DoubleBlockHalf.LOWER) {
            return;
        }
        if (player.isCreative() || !player.hasCorrectToolForDrops(belowState)) {
            level.setBlock(below, Blocks.AIR.defaultBlockState(), 35);
            level.levelEvent(player, 2001, below, Block.getId(belowState));
        }
    }

    private static BlockPos base(BlockState state, BlockPos pos) {
        return state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
    }

    private static InteractionResult pump(BlockState state, ItemStack held, Level level, BlockPos pos, Player player,
            InteractionHand hand) {
        ItemStack filled = WaterContainerHelper.fillFromWaterSource(held);
        if (filled == null) {
            return InteractionResult.PASS;
        }
        if (waterEvaporates(level)) {
            if (level instanceof ServerLevel server) {
                evaporate(server, pos, state.getValue(FACING));
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide) {
            Item used = held.getItem();
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, filled));
            player.awardStat(Stats.ITEM_USED.get(used));
            level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
            awardPumpWater(player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** 任一手持有容器时让出交互，避免抢先触发空手压水。 */
    private static InteractionResult splash(BlockState state, Level level, BlockPos clicked, Player player) {
        if (WaterContainerHelper.isFluidContainerItem(player.getMainHandItem())
                || WaterContainerHelper.isFluidContainerItem(player.getOffhandItem())) {
            return InteractionResult.PASS;
        }
        if (waterEvaporates(level)
                && (!player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty())) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            pumpOnce(server, base(state, clicked), state.getValue(FACING), player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void pumpOnce(ServerLevel server, BlockPos pos, Direction facing, @Nullable Entity by) {
        if (waterEvaporates(server)) {
            evaporate(server, pos, facing);
            return;
        }
        BlockPos target = pourInto(server, pos, facing, by);
        if (target != null) {
            if (by instanceof ServerPlayer serverPlayer) {
                awardPumpWater(serverPlayer);
            }
            stream(server, pos, facing, target);
            return;
        }
        double x = pos.getX() + 0.5 + facing.getStepX() * MOUTH_FORWARD;
        double y = pos.getY() + MOUTH_Y;
        double z = pos.getZ() + 0.5 + facing.getStepZ() * MOUTH_FORWARD;
        server.sendParticles(ParticleTypes.SPLASH, x, y - 0.05, z, 18, 0.05, 0.03, 0.05, 0.12);
        server.sendParticles(ParticleTypes.FALLING_WATER, x, y, z, 6, 0.03, 0.0, 0.03, 0.0);
        server.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.5F, 1.2F);
    }

    private static void awardPumpWater(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            ModAdvancements.award(serverPlayer, ModAdvancements.PUMP_WATER, "pump");
        }
    }

    /** 同层空盆优先于出水口下方的容器。 */
    @Nullable
    private static BlockPos pourInto(ServerLevel level, BlockPos pos, Direction facing, @Nullable Entity player) {
        BlockPos front = pos.relative(facing);
        BlockPos target = level.getBlockState(front).is(ModBlocks.LARGE_BASIN.get()) ? front : front.below();
        BlockState state = level.getBlockState(target);
        boolean poured = false;
        if (state.is(Blocks.CAULDRON)) {
            level.setBlockAndUpdate(target, Blocks.WATER_CAULDRON.defaultBlockState());
            poured = true;
        } else if (state.is(Blocks.WATER_CAULDRON) && state.getValue(LayeredCauldronBlock.LEVEL) < 3) {
            level.setBlockAndUpdate(target, state.cycle(LayeredCauldronBlock.LEVEL));
            poured = true;
        } else if (state.is(ModBlocks.LARGE_BASIN.get())) {
            level.setBlock(target, BasinBlock.withFacing(ModBlocks.WATER_BASIN.get().defaultBlockState(), state),
                    Block.UPDATE_ALL);
            poured = true;
        } else if (state.getBlock() instanceof BasinStandBlock
                && state.getValue(BasinStandBlock.BASIN) == BasinStandBlock.Basin.BASIN) {
            level.setBlock(target, state.setValue(BasinStandBlock.BASIN, BasinStandBlock.Basin.WATER),
                    Block.UPDATE_ALL);
            poured = true;
        } else {
            poured = fillFluidHandler(level, target, state) > 0;
        }
        if (poured) {
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.8F, 1.0F);
            level.gameEvent(player, GameEvent.FLUID_PLACE, target);
        }
        return poured ? target : null;
    }

    private static int fillFluidHandler(ServerLevel level, BlockPos target, BlockState state) {
        var capability = ForgeCapabilities.FLUID_HANDLER;
        IFluidHandler handler;
        if (state.getBlock() instanceof ICapabilityProxyBlock proxy) {
            handler = proxy.getCapability(level, target, state, capability, Direction.UP).orElse(null);
        } else {
            var blockEntity = level.getBlockEntity(target);
            if (blockEntity == null) {
                return 0;
            }
            handler = blockEntity.getCapability(capability, Direction.UP)
                    .orElseGet(() -> blockEntity.getCapability(capability).orElse(null));
        }
        return handler == null ? 0 : handler.fill(new FluidStack(Fluids.WATER, PUMP_WATER_MB),
                IFluidHandler.FluidAction.EXECUTE);
    }

    private static boolean waterEvaporates(Level level) {
        return level.dimensionType().ultraWarm();
    }

    private static void evaporate(ServerLevel server, BlockPos pos, Direction facing) {
        double x = pos.getX() + 0.5 + facing.getStepX() * MOUTH_FORWARD;
        double y = pos.getY() + MOUTH_Y;
        double z = pos.getZ() + 0.5 + facing.getStepZ() * MOUTH_FORWARD;
        server.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 8, 0.15, 0.1, 0.15, 0.02);
        server.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS,
                0.5F, 2.6F + (server.random.nextFloat() - server.random.nextFloat()) * 0.8F);
    }

    private static void stream(ServerLevel level, BlockPos pos, Direction facing, BlockPos target) {
        double x = pos.getX() + 0.5 + facing.getStepX() * MOUTH_FORWARD;
        double z = pos.getZ() + 0.5 + facing.getStepZ() * MOUTH_FORWARD;
        double top = pos.getY() + MOUTH_Y;
        double bottom = target.getY() + (target.getY() == pos.getY()
                ? DishBlock.BASIN_SHAPE.max(Direction.Axis.Y) : 0.9);
        int steps = Math.max(2, (int) Math.ceil((top - bottom) / 0.12));
        for (int i = 0; i <= steps; i++) {
            double y = top - (top - bottom) * i / steps;
            level.sendParticles(ParticleTypes.FALLING_WATER, x, y, z, 2, 0.01, 0.0, 0.01, 0.0);
        }
        level.sendParticles(ParticleTypes.SPLASH, x, bottom, z, 16, 0.12, 0.02, 0.12, 0.1);
    }

}
