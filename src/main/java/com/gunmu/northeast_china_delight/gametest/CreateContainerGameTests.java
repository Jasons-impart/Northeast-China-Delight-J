package com.gunmu.northeast_china_delight.gametest;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.block.station.HandPumpBlock;
import com.gunmu.northeast_china_delight.common.registry.FluidRegistryHelper;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.fluids.transfer.GenericItemEmptying;
import com.simibubi.create.content.fluids.transfer.GenericItemFilling;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Registered only when Create is installed. Exercise the real stacked-input spout and drain paths. */
@PrefixGameTestTemplate(false)
public final class CreateContainerGameTests {
    private CreateContainerGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = NortheastChinaDelight.MODID)
    public static void createFillsAndEmptiesSeasonings(GameTestHelper helper) {
        helper.assertTrue(FluidRegistryHelper.families().size() == 14, "Missing seasoning family");
        for (var family : FluidRegistryHelper.families()) {
            roundTrip(helper, family, Items.GLASS_BOTTLE, family.bottle().get(), 250);
            roundTrip(helper, family, FluidRegistryHelper.EMPTY_JAR.get(), family.jar().get(), 50);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = NortheastChinaDelight.MODID)
    public static void pumpHonorsCreateFluidCapabilities(GameTestHelper helper) {
        var level = helper.getLevel();
        var pump = ModBlocks.HAND_PUMP.get();
        var base = helper.absolutePos(new BlockPos(2, 2, 2));
        var target = base.north().below();
        var state = pump.defaultBlockState().setValue(HandPumpBlock.FACING, Direction.NORTH);
        level.setBlockAndUpdate(base.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(base, state);
        pump.setPlacedBy(level, base, state, null, ItemStack.EMPTY);

        level.setBlockAndUpdate(target, AllBlocks.FLUID_TANK.getDefaultState());
        var tank = level.getBlockEntity(target).getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.UP)
                .orElseThrow(IllegalStateException::new);
        level.setBlockAndUpdate(base.east(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        var water = tank.getFluidInTank(0);
        helper.assertTrue(water.getFluid() == Fluids.WATER && water.getAmount() == 1000, "Pump failed to fill tank");
        level.removeBlock(base.east(), false);

        // Create's item drain exposes an extraction-only handler. Never bypass its insertion policy.
        level.setBlockAndUpdate(target, AllBlocks.ITEM_DRAIN.getDefaultState());
        var drain = level.getBlockEntity(target).getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.NORTH)
                .orElseThrow(IllegalStateException::new);
        level.setBlockAndUpdate(base.east(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        helper.assertTrue(drain.getFluidInTank(0).isEmpty(), "Pump bypassed drain insertion policy");
        helper.succeed();
    }

    private static void roundTrip(GameTestHelper helper, FluidRegistryHelper.Family family,
            Item empty, Item full, int mb) {
        var level = helper.getLevel();
        var input = new ItemStack(empty, 2);
        var fluid = new FluidStack(family.source().get(), 1000);
        int needed = GenericItemFilling.getRequiredAmountForItem(level, input, fluid);
        helper.assertTrue(needed == mb && input.getCount() == 2, "Create probe failed for " + full);
        var output = GenericItemFilling.fillItem(level, needed, input, fluid);
        helper.assertTrue(output.is(full) && output.getCount() == 1 && input.getCount() == 1
                && fluid.getAmount() == 1000 - mb, "Create filling failed for " + full);
        var preview = GenericItemEmptying.emptyItem(level, output, true);
        helper.assertTrue(preview.getFirst().getAmount() == mb && output.is(full) && output.getCount() == 1,
                "Create drain simulation consumed " + full);
        var drained = GenericItemEmptying.emptyItem(level, output, false);
        helper.assertTrue(drained.getFirst().getFluid() == family.source().get()
                && drained.getFirst().getAmount() == mb && drained.getSecond().is(empty)
                && output.isEmpty(), "Create emptying failed for " + full);
    }
}
