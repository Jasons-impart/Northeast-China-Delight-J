package com.gunmu.northeast_china_delight.common.blockentity.base;

import com.gunmu.northeast_china_delight.api.mechanic.ICapabilityProxyBlock;
import com.gunmu.northeast_china_delight.common.block.base.AbstractQuadBlock;
import com.gunmu.northeast_china_delight.common.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.Nullable;

/** 2×2 多格工站从格的轻量 Capability 转发代理（无 tick、无业务 NBT、不缓存引用）。 */
public final class QuadProxyBlockEntity extends BlockEntity {
    public QuadProxyBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.QUAD_PROXY.get(), pos, state);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (level == null || isRemoved()) {
            return LazyOptional.empty();
        }
        BlockState state = getBlockState();
        if (state.getBlock() instanceof ICapabilityProxyBlock proxy
                && state.hasProperty(AbstractQuadBlock.PART)
                && state.getValue(AbstractQuadBlock.PART) != AbstractQuadBlock.Part.NW) {
            return proxy.getCapability(level, worldPosition, state, cap, side);
        }
        return super.getCapability(cap, side);
    }
}
