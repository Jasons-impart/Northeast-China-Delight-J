package com.gunmu.northeast_china_delight.integration.create;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.block.station.BigStoveBlock;
import com.gunmu.northeast_china_delight.common.block.station.GrillStoveBlock;
import com.gunmu.northeast_china_delight.common.block.station.VatBlock;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.kinetics.mechanicalArm.AllArmInteractionPointTypes;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

public final class CreateArmCompat {
    private static final DeferredRegister<ArmInteractionPointType> POINTS =
            DeferredRegister.create(CreateRegistries.ARM_INTERACTION_POINT_TYPE, NortheastChinaDelight.MODID);

    static {
        POINTS.register("big_pot", BigPotPointType::new);
        POINTS.register("vat", () -> new StationPointType(VatBlock.class, 1.05D));
        POINTS.register("grill_stove", () -> new StationPointType(GrillStoveBlock.class, 0.90D));
    }

    private CreateArmCompat() {
    }

    public static void register(IEventBus bus) {
        POINTS.register(bus);
    }

    private static final class BigPotPointType extends ArmInteractionPointType {
        @Override
        public int getPriority() {
            // 只匹配成型的锅，优先级高一些，避免被其他模组的通用方块交互点抢走。
            return 100;
        }

        @Override
        public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
            return state.getBlock() instanceof BigStoveBlock
                    && state.getValue(BigStoveBlock.POT) != BigStoveBlock.Pot.NONE;
        }

        @Nullable
        @Override
        public ArmInteractionPoint createPoint(Level level, BlockPos pos, BlockState state) {
            return new BigPotPoint(this, level, pos, state);
        }
    }

    private static final class BigPotPoint extends AllArmInteractionPointTypes.DepositOnlyArmInteractionPoint {
        private BigPotPoint(ArmInteractionPointType type, Level level, BlockPos pos, BlockState state) {
            super(type, level, pos, state);
        }

        @Override
        public ItemStack insert(ItemStack stack, boolean simulate) {
            var state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof BigStoveBlock stove)) {
                return stack;
            }
            return stove.getCapability(level, pos, state, ForgeCapabilities.ITEM_HANDLER, Direction.UP)
                    .map(items -> ItemHandlerHelper.insertItem(items, stack, simulate)).orElse(stack);
        }

        @Override
        protected Vec3 getInteractionPositionVector() {
            return Vec3.atCenterOf(pos).add(0, 0.55, 0);
        }
    }

    private static final class StationPointType extends ArmInteractionPointType {
        private final Class<? extends Block> station;
        private final double height;

        private StationPointType(Class<? extends Block> station, double height) {
            this.station = station;
            this.height = height;
        }

        @Override
        public int getPriority() {
            return 100;
        }

        @Override
        public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
            return station.isInstance(state.getBlock());
        }

        @Nullable
        @Override
        public ArmInteractionPoint createPoint(Level level, BlockPos pos, BlockState state) {
            return new StationPoint(this, level, pos, state, height);
        }
    }

    private static final class StationPoint extends AllArmInteractionPointTypes.TopFaceArmInteractionPoint {
        private final double height;

        private StationPoint(ArmInteractionPointType type, Level level, BlockPos pos, BlockState state, double height) {
            super(type, level, pos, state);
            this.height = height;
        }

        @Override
        protected Vec3 getInteractionPositionVector() {
            return Vec3.atLowerCornerOf(pos).add(0.5D, height, 0.5D);
        }
    }
}
