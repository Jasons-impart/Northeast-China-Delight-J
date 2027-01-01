package com.gunmu.northeast_china_delight.common.block.decor;

import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class PaperLatticeWindowBlock extends LatticeWindowBlock {
    public static final EnumProperty<PaperCut> PAPER_CUT = EnumProperty.create("paper_cut", PaperCut.class);

    public PaperLatticeWindowBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(PAPER_CUT, PaperCut.NONE));
    }

    /** 点击位置先转到朝北的模型坐标，保证角花左右与贴图一致。 */
    public static PaperCut cutFor(BlockState state, BlockPos pos, Vec3 hit) {
        double x = hit.x - pos.getX();
        double y = hit.y - pos.getY();
        double z = hit.z - pos.getZ();
        double mx = switch (state.getValue(FACING)) {
            case SOUTH -> 1 - x;
            case EAST -> z;
            case WEST -> 1 - z;
            default -> x;
        };
        boolean left = mx < 0.3, right = mx > 0.7, top = y > 0.7, bottom = y < 0.3;
        if (top && left) {
            return PaperCut.CORNER_TL;
        }
        if (top && right) {
            return PaperCut.CORNER_TR;
        }
        if (bottom && left) {
            return PaperCut.CORNER_BL;
        }
        if (bottom && right) {
            return PaperCut.CORNER_BR;
        }
        return PaperCut.ROUND;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hitResult) {
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty()) {
            // 只认空主手，避免主手交互失败后由空副手误揭窗花。
            return hand == InteractionHand.MAIN_HAND ? takeOff(state, level, pos, player) : InteractionResult.PASS;
        }
        return peelOff(held, state, level, pos);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        BlockState mirrored = super.mirror(state, mirror);
        if (mirror == Mirror.NONE) {
            return mirrored;
        }
        PaperCut cut = mirrored.getValue(PAPER_CUT);
        PaperCut flipped = switch (cut) {
            case CORNER_TL -> PaperCut.CORNER_TR;
            case CORNER_TR -> PaperCut.CORNER_TL;
            case CORNER_BL -> PaperCut.CORNER_BR;
            case CORNER_BR -> PaperCut.CORNER_BL;
            default -> cut;
        };
        return mirrored.setValue(PAPER_CUT, flipped);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(PAPER_CUT);
    }

    private static InteractionResult takeOff(BlockState state, Level level, BlockPos pos, Player player) {
        if (state.getValue(PAPER_CUT) == PaperCut.NONE) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(PAPER_CUT, PaperCut.NONE), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.PAINTING_BREAK, SoundSource.BLOCKS, 0.8F, 1.2F);
            ItemStack cut = new ItemStack(ModItems.PAPER_CUT.get());
            if (!player.getInventory().add(cut)) {
                player.drop(cut, false);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static InteractionResult peelOff(ItemStack held, BlockState state, Level level, BlockPos pos) {
        if (!held.is(Items.SHEARS) || state.getValue(PAPER_CUT) == PaperCut.NONE) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(PAPER_CUT, PaperCut.NONE), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.SHEEP_SHEAR, SoundSource.BLOCKS, 0.8F, 1.2F);
            popResource(level, pos, new ItemStack(ModItems.PAPER_CUT.get()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public enum PaperCut implements StringRepresentable {
        NONE("none"), ROUND("round"), CORNER_TL("corner_tl"), CORNER_TR("corner_tr"),
        CORNER_BL("corner_bl"), CORNER_BR("corner_br");
        private final String name;

        PaperCut(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
