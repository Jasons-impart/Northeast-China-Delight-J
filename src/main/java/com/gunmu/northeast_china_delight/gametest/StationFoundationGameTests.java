package com.gunmu.northeast_china_delight.gametest;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.api.mechanic.SeasoningFluidRegistry;
import com.gunmu.northeast_china_delight.common.block.base.AbstractQuadBlock.Part;
import com.gunmu.northeast_china_delight.common.registry.FluidRegistryHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.HashSet;

import static net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
import static net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE;

@GameTestHolder(NortheastChinaDelight.MODID)
@PrefixGameTestTemplate(false)
public final class StationFoundationGameTests {
    private StationFoundationGameTests() {
    }

    @GameTest(template = "empty")
    public static void containerRoundTrip(GameTestHelper helper) {
        helper.assertTrue(FluidRegistryHelper.families().size() == 14, "Expected 14 seasoning fluids");
        for (var family : FluidRegistryHelper.families()) {
            var fluid = family.source().get();
            var mapping = SeasoningFluidRegistry.findByFluid(family.flowing().get()).orElseThrow();
            helper.assertTrue(mapping.fluid() == fluid, "Flowing fluid has no source");
            helper.assertTrue(fluid.getBucket() == family.bucket().get(), "Bucket mismatch");
            checkContainer(helper, Items.GLASS_BOTTLE, family.bottle().get(), fluid, 250);
            checkContainer(helper, FluidRegistryHelper.EMPTY_JAR.get(), family.jar().get(), fluid, 50);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void rotatedPartsFindController(GameTestHelper helper) {
        var root = new BlockPos(7, 64, -3);
        for (var facing : Direction.Plane.HORIZONTAL) {
            var cells = new HashSet<BlockPos>();
            for (var part : Part.values()) {
                var cell = root.offset(part.getOffset(facing));
                helper.assertTrue(cells.add(cell)
                        && part.getControllerPos(cell, facing).equals(root), "Invalid footprint");
            }
        }
        helper.succeed();
    }

    private static void checkContainer(GameTestHelper helper, Item empty, Item filled, Fluid fluid, int mb) {
        var stack = new ItemStack(empty);
        var handler = stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).orElseThrow(IllegalStateException::new);
        var offer = new FluidStack(fluid, mb + 1);
        helper.assertTrue(handler.fill(new FluidStack(fluid, mb - 1), EXECUTE) == 0, "Partial fill");
        helper.assertTrue(handler.fill(offer, SIMULATE) == mb && handler.getContainer().is(empty), "Fill simulation");
        helper.assertTrue(handler.fill(offer, EXECUTE) == mb && handler.getContainer().is(filled), "Fill failed");
        var full = handler.getContainer();
        helper.assertTrue(full.isStackable() && full.getCraftingRemainingItem().is(empty), "Invalid remainder");
        var drain = full.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).orElseThrow(IllegalStateException::new);
        helper.assertTrue(drain.drain(mb - 1, EXECUTE).isEmpty(), "Partial drain");
        helper.assertTrue(drain.drain(mb, SIMULATE).getAmount() == mb
                && drain.getContainer().is(filled), "Drain simulation");
        var result = drain.drain(offer, EXECUTE);
        helper.assertTrue(result.getFluid() == fluid && result.getAmount() == mb && drain.getContainer().is(empty),
                "Drain failed for " + filled);
        helper.assertTrue(drain.drain(mb, EXECUTE).isEmpty(), "Double drain");
    }
}
