package com.gunmu.northeast_china_delight.common.crafting;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.api.mechanic.FluidItemResolverRegistry;
import com.gunmu.northeast_china_delight.api.mechanic.FluidItemResolverRegistry.ContainedFluid;
import com.gunmu.northeast_china_delight.api.mechanic.FluidItemResolverRegistry.FillResult;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import com.gunmu.northeast_china_delight.common.util.WaterContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fluids.capability.IFluidHandler.FluidAction;

import java.util.Optional;

/** 注册 Forge 流体能力与模组/原版/FD 常见无 Capability 流体容器的内置解析器。 */
public final class BuiltinFluidItemResolvers {
    private static final int BOTTLE_MB = WaterContainerHelper.BOTTLE_VOLUME_MB;
    private static final int BASIN_MB = WaterContainerHelper.BASIN_VOLUME_MB;

    private BuiltinFluidItemResolvers() {
    }

    public static void register() {
        FluidItemResolverRegistry.register(
                DdIds.of(NortheastChinaDelight.MODID, "forge_fluid_handler"),
                100,
                new ForgeFluidHandlerResolver());
        FluidItemResolverRegistry.register(
                DdIds.of(NortheastChinaDelight.MODID, "builtin_containers"),
                200,
                new BuiltinContainerResolver());
    }

    private static final class ForgeFluidHandlerResolver implements FluidItemResolverRegistry.Resolver {
        @Override
        public Optional<ContainedFluid> resolveContained(Level level, ItemStack stack) {
            return FluidUtil.getFluidHandler(stack.copyWithCount(1)).resolve().flatMap(handler -> {
                FluidStack simulated = handler.drain(Integer.MAX_VALUE, FluidAction.SIMULATE);
                if (simulated.isEmpty()) {
                    return Optional.empty();
                }
                FluidStack drained = handler.drain(simulated.getAmount(), FluidAction.EXECUTE);
                if (drained.isEmpty()) {
                    return Optional.empty();
                }
                return Optional.of(new ContainedFluid(drained, handler.getContainer()));
            });
        }

        @Override
        public Optional<FillResult> resolveFill(Level level, ItemStack emptyStack, FluidStack availableFluid) {
            return FluidUtil.getFluidHandler(emptyStack.copyWithCount(1)).resolve().flatMap(handler -> {
                if (handler.getTanks() <= 0 || !handler.getFluidInTank(0).isEmpty()) {
                    return Optional.empty();
                }
                int filled = handler.fill(availableFluid.copy(), FluidAction.EXECUTE);
                if (filled <= 0 || filled > availableFluid.getAmount()) {
                    return Optional.empty();
                }
                return Optional.of(new FillResult(filled, handler.getContainer()));
            });
        }
    }

    private static final class BuiltinContainerResolver implements FluidItemResolverRegistry.Resolver {
        @Override
        public Optional<ContainedFluid> resolveContained(Level level, ItemStack stack) {
            if (WaterContainerHelper.isWaterBottle(stack)) {
                return Optional.of(new ContainedFluid(
                        new FluidStack(Fluids.WATER, BOTTLE_MB), new ItemStack(Items.GLASS_BOTTLE)));
            }
            if (stack.is(ModItems.WATER_BASIN.get())) {
                return Optional.of(new ContainedFluid(
                        new FluidStack(Fluids.WATER, BASIN_MB), new ItemStack(ModItems.LARGE_BASIN.get())));
            }
            if (ForgeMod.MILK.isPresent()
                    && stack.is(vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get())) {
                return Optional.of(new ContainedFluid(
                        new FluidStack(ForgeMod.MILK.get(), BOTTLE_MB), new ItemStack(Items.GLASS_BOTTLE)));
            }
            return Optional.empty();
        }

        @Override
        public Optional<FillResult> resolveFill(Level level, ItemStack emptyStack, FluidStack availableFluid) {
            if (emptyStack.is(Items.GLASS_BOTTLE)) {
                if (availableFluid.getFluid().isSame(Fluids.WATER) && availableFluid.getAmount() >= BOTTLE_MB) {
                    return Optional.of(new FillResult(BOTTLE_MB, WaterContainerHelper.waterBottle()));
                }
                if (ForgeMod.MILK.isPresent() && availableFluid.getFluid().isSame(ForgeMod.MILK.get())
                        && availableFluid.getAmount() >= BOTTLE_MB) {
                    return Optional.of(new FillResult(BOTTLE_MB,
                            new ItemStack(vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get())));
                }
            }
            if (emptyStack.is(ModItems.LARGE_BASIN.get())
                    && availableFluid.getFluid().isSame(Fluids.WATER)
                    && availableFluid.getAmount() >= BASIN_MB) {
                return Optional.of(new FillResult(BASIN_MB, new ItemStack(ModItems.WATER_BASIN.get())));
            }
            return Optional.empty();
        }
    }
}
