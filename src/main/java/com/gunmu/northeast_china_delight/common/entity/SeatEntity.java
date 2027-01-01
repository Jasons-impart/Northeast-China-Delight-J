package com.gunmu.northeast_china_delight.common.entity;

import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** 坐姿下脚部比座面低约 0.55 格，因此乘客位置略低于方块底面。 */
public class SeatEntity extends Entity {
    private static final double RIDER_Y = -0.15;

    public SeatEntity(EntityType<? extends SeatEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && (getPassengers().isEmpty()
                || !level().getBlockState(blockPosition()).is(ModBlocks.SMALL_STOOL.get()))) {
            ejectPassengers();
            discard();
        }
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction callback) {
        if (hasPassenger(passenger)) {
            callback.accept(passenger, getX(), getY() + RIDER_Y, getZ());
        }
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
