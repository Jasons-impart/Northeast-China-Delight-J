package com.gunmu.northeast_china_delight.common.block.base;

import com.gunmu.northeast_china_delight.api.mechanic.ICapabilityProxyBlock;
import com.gunmu.northeast_china_delight.api.mechanic.IQuadBlockPart;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/** Horizontal four-cell station. Stations may attach inventory to NW. Furniture needs no block entity. */
public abstract class AbstractQuadBlock extends Block implements ICapabilityProxyBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);

    protected AbstractQuadBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(PART, Part.NW));
    }

    public static BlockPos getControllerPos(BlockPos pos, BlockState state) {
        return state.getValue(PART).getControllerPos(pos, state.getValue(FACING));
    }

    /** Explicit lookup for integrations that know the clicked cell. Forge 1.20.1 queries BEs directly. */
    public final <T> LazyOptional<T> getCapability(Level level, BlockPos pos, BlockState state,
            Capability<T> capability, @Nullable Direction face) {
        BlockPos root = getControllerPos(pos, state);
        if (!matches(level.getBlockState(root), Part.NW, state.getValue(FACING))) {
            return LazyOptional.empty();
        }
        BlockEntity entity = level.getBlockEntity(root);
        return entity == null ? LazyOptional.empty() : entity.getCapability(capability, face);
    }

    protected abstract InteractionResult useController(BlockState state, Level level, BlockPos controller,
            Player player, InteractionHand hand, BlockHitResult hit);

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        if (mirror == Mirror.NONE) {
            return state;
        }
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)))
                .setValue(PART, state.getValue(PART).getMirrored());
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockState state = defaultBlockState().setValue(FACING, facing);
        for (Part part : Part.values()) {
            BlockPos pos = context.getClickedPos().offset(part.getOffset(facing));
            BlockState cell = state.setValue(PART, part);
            if (!level.isInWorldBounds(pos) || !level.getWorldBorder().isWithinBounds(pos)
                    || !level.hasChunkAt(pos) || !level.getBlockState(pos).canBeReplaced()
                    || !cell.canSurvive(level, pos)
                    || !level.isUnobstructed(cell, pos, context.getPlayer() == null
                            ? CollisionContext.empty() : CollisionContext.of(context.getPlayer()))
                    || context.getPlayer() != null && !context.getPlayer().mayUseItemAt(pos, context.getClickedFace(),
                            context.getItemInHand())) {
                return null;
            }
        }
        return state;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
            @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (state.getValue(PART) != Part.NW) {
            return;
        }
        Direction facing = state.getValue(FACING);
        for (Part part : Part.values()) {
            if (part == Part.NW) {
                continue;
            }
            BlockPos other = pos.offset(part.getOffset(facing));
            if (!level.getBlockState(other).canBeReplaced()
                    || !level.setBlock(other, state.setValue(PART, part), UPDATE_ALL)) {
                if (!level.isClientSide) {
                    level.removeBlock(pos, false);
                }
                return;
            }
        }
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && player.isCreative()) {
            BlockPos root = getControllerPos(pos, state);
            BlockState controller = level.getBlockState(root);
            if (matches(controller, Part.NW, state.getValue(FACING)) && controller.hasBlockEntity()) {
                // Detach before the stove's onRemove can spill its inventory and cookware.
                level.removeBlockEntity(root);
            }
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player,
            boolean willHarvest, FluidState fluid) {
        // Forge has checked the tool. Its later playerDestroy only sees the originally mined cell.
        if (level instanceof ServerLevel server && willHarvest && !player.isCreative()) {
            dropControllerFromPart(server, pos, state, player, player.getMainHandItem());
        }
        return super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
    }

    @Override
    public void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack tool, boolean dropXp) {
        super.spawnAfterBreak(state, level, pos, tool, dropXp);
        // Explosions and destroyBlock(..., true) evaluate loot before removal, playerDestroy runs after it.
        if (level.getBlockState(pos).is(this)) {
            dropControllerFromPart(level, pos, state, null, tool);
        }
    }

    private void dropControllerFromPart(ServerLevel level, BlockPos pos, BlockState state,
            @Nullable Player player, ItemStack tool) {
        if (state.getValue(PART) == Part.NW) {
            return;
        }
        BlockPos root = getControllerPos(pos, state);
        BlockState controller = level.getBlockState(root);
        if (matches(controller, Part.NW, state.getValue(FACING))) {
            dropResources(controller, level, root, level.getBlockEntity(root), player, tool);
        }
    }

    /** Only unlink matching cells here. The controller handles its own inventory before removal. */
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        super.onRemove(state, level, pos, next, moving);
        if (level.isClientSide || next.is(this)) {
            return;
        }
        Direction facing = state.getValue(FACING);
        BlockPos root = getControllerPos(pos, state);
        if (state.getValue(PART) != Part.NW) {
            if (matches(level.getBlockState(root), Part.NW, facing)) {
                level.removeBlock(root, false);
            }
            return;
        }
        for (Part part : Part.values()) {
            if (part == Part.NW) {
                continue;
            }
            BlockPos other = root.offset(part.getOffset(facing));
            if (matches(level.getBlockState(other), part, facing)) {
                level.removeBlock(other, false);
            }
        }
    }

    @Override
    public final InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        BlockPos root = getControllerPos(pos, state);
        BlockState controller = level.getBlockState(root);
        return matches(controller, Part.NW, state.getValue(FACING))
                ? useController(controller, level, root, player, hand, hit) : InteractionResult.PASS;
    }

    private boolean matches(BlockState state, Part part, Direction facing) {
        return state.is(this) && state.getValue(PART) == part && state.getValue(FACING) == facing;
    }

    public enum Part implements IQuadBlockPart, StringRepresentable {
        NW(0, 0), NE(1, 0), SW(0, 1), SE(1, 1);
        private final int column;
        private final int row;

        Part(int column, int row) {
            this.column = column;
            this.row = row;
        }

        Part getMirrored() {
            return switch (this) {
                case NW -> NE;
                case NE -> NW;
                case SW -> SE;
                case SE -> SW;
            };
        }

        @Override
        public int getColumn() {
            return column;
        }

        @Override
        public int getRow() {
            return row;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }
}
