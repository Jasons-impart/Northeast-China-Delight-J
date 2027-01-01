package com.gunmu.northeast_china_delight.common.block.decor;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.phys.BlockHitResult;

/** 红漆铁门沿用铁门音效，但允许徒手开关。 */
public class NeDoorBlock extends DoorBlock {
    private final boolean openByHand;

    public NeDoorBlock(BlockBehaviour.Properties properties, BlockSetType type, boolean openByHand) {
        super(properties, type);
        this.openByHand = openByHand;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hitResult) {
        if (!openByHand || type().canOpenByHand()) {
            return super.use(state, level, pos, player, hand, hitResult);
        }
        setOpen(player, level, state, pos, !state.getValue(OPEN));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
