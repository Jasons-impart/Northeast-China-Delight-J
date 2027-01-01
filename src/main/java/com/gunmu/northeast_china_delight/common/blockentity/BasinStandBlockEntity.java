package com.gunmu.northeast_china_delight.common.blockentity;

import com.gunmu.northeast_china_delight.common.block.station.BasinStandBlock;
import com.gunmu.northeast_china_delight.common.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 洗脸次数随水盆清零，治疗冷却由玩家持有。 */
public class BasinStandBlockEntity extends BlockEntity {
    /** 达到此次数后再洗一次才会清空水盆。 */
    public static final int USES_BEFORE_EMPTY = 2;

    private int uses;

    public BasinStandBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BASIN_STAND.get(), pos, state);
    }

    public int getUses() {
        return this.uses;
    }

    public void setUses(int uses) {
        this.uses = uses;
        setChanged();
    }

    @Override
    public void setBlockState(BlockState state) {
        super.setBlockState(state);
        if (this.uses != 0 && state.hasProperty(BasinStandBlock.BASIN)
                && state.getValue(BasinStandBlock.BASIN) != BasinStandBlock.Basin.WATER) {
            this.uses = 0;
            setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("WashUses", this.uses);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.uses = tag.getInt("WashUses");
    }
}
