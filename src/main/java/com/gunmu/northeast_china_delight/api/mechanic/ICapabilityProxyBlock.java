package com.gunmu.northeast_china_delight.api.mechanic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.Nullable;

/** Implemented by multi-cell or proxy blocks that expose a capability owned by another block entity. */
public interface ICapabilityProxyBlock {
    <T> LazyOptional<T> getCapability(Level level, BlockPos pos, BlockState state,
            Capability<T> capability, @Nullable Direction face);
}
