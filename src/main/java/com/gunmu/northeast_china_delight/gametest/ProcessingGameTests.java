package com.gunmu.northeast_china_delight.gametest;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.api.event.BigPotCookEvent;
import com.gunmu.northeast_china_delight.api.event.GrillCookEvent;
import com.gunmu.northeast_china_delight.api.event.MortarPoundEvent;
import com.gunmu.northeast_china_delight.api.event.VatFermentEvent;
import com.gunmu.northeast_china_delight.api.mechanic.FluidItemResolverRegistry;
import com.gunmu.northeast_china_delight.api.mechanic.FluidItemResolverRegistry.ContainedFluid;
import com.gunmu.northeast_china_delight.common.block.base.AbstractQuadBlock.Part;
import com.gunmu.northeast_china_delight.common.block.station.BigStoveBlock;
import com.gunmu.northeast_china_delight.common.block.station.GrillStoveBlock;
import com.gunmu.northeast_china_delight.common.blockentity.BigPotBlockEntity;
import com.gunmu.northeast_china_delight.common.blockentity.GrillStoveBlockEntity;
import com.gunmu.northeast_china_delight.common.blockentity.VatBlockEntity;
import com.gunmu.northeast_china_delight.common.blockentity.WoodenMortarBlockEntity;
import com.gunmu.northeast_china_delight.common.blockentity.base.QuadProxyBlockEntity;
import com.gunmu.northeast_china_delight.common.crafting.BigPotCookingCompat;
import com.gunmu.northeast_china_delight.common.menu.BigPotMenu;
import com.gunmu.northeast_china_delight.common.registry.FluidRegistryHelper;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import com.gunmu.northeast_china_delight.common.registry.ModFluids;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.gunmu.northeast_china_delight.common.util.WaterContainerHelper;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;

import java.util.Optional;
import java.util.UUID;

@GameTestHolder(NortheastChinaDelight.MODID)
@PrefixGameTestTemplate(false)
public final class ProcessingGameTests {
    private static final BlockPos HERE = new BlockPos(1, 1, 1);
    private static final InteractionHand HAND = InteractionHand.MAIN_HAND;

    @GameTest(template = "empty")
    public static void grillAutomationProbe(GameTestHelper h) {
        h.setBlock(HERE, ModBlocks.GRILL_STOVE.get());
        var grill = (GrillStoveBlockEntity) h.getLevel().getBlockEntity(h.absolutePos(HERE));
        var items = grill.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(AssertionError::new);
        var before = grill.saveWithoutMetadata();
        var base = new ItemStack(ModItems.OIL_EDGE.get(), 3);
        h.assertTrue(items.isItemValid(0, base), "Grill prefix rejected");
        h.assertTrue(items.isItemValid(0, new ItemStack(Items.PORKCHOP)), "Campfire recipe rejected");
        h.assertTrue(!items.isItemValid(0, new ItemStack(Items.STONE)), "Invalid grill base");
        h.assertTrue(items.insertItem(0, base, true).getCount() == 2, "Expected one simulated portion");
        h.assertTrue(base.getCount() == 3 && before.equals(grill.saveWithoutMetadata()), "Probe mutated state");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void vatWaterExchange(GameTestHelper h) {
        h.setBlock(HERE, ModBlocks.VAT.get());
        var root = h.absolutePos(HERE);
        var player = player(h);
        var vat = (VatBlockEntity) h.getLevel().getBlockEntity(root);
        put(h, player, root, ModItems.WATER_BASIN.get());
        h.assertTrue(vat.getFluid().getAmount() == 1000, "Basin volume changed");
        put(h, player, root, Items.GLASS_BOTTLE);
        h.assertTrue(vat.getFluid().getAmount() == 750, "Bottle volume changed");
        h.assertTrue(!use(player, root, ModItems.LARGE_BASIN.get(), 0), "Partially filled a basin");
        h.assertTrue(vat.getFluid().getAmount() == 750 && vat.getDisplayItem(0).isEmpty(),
                "Failed water exchange consumed fluid or inserted the container");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void fermentOnlyUnderCloth(GameTestHelper h) {
        var level = h.getLevel();
        var root = h.absolutePos(HERE);
        var player = player(h);
        var hooks = new Hooks(root);
        h.setBlock(HERE, ModBlocks.VAT.get());
        var vat = (VatBlockEntity) level.getBlockEntity(root);
        MinecraftForge.EVENT_BUS.register(hooks);
        try {
            put(h, player, root, ModItems.SOYBEAN.get());
            put(h, player, root, Items.WATER_BUCKET);
            level.setBlockAndUpdate(root.above(), Blocks.STONE.defaultBlockState());
            vat.tick();
            h.assertTrue(vat.getState() == VatBlockEntity.State.IDLE, "Wrong seal");
            level.setBlockAndUpdate(root.above(), Blocks.WHITE_CARPET.defaultBlockState());
            vat.tick();
            h.assertTrue(vat.getState() == VatBlockEntity.State.FERMENTING, "Did not start");
            var before = vat.getUpdateTag();
            for (int i = 0; i < 100; i++) {
                vat.tick();
            }
            h.assertTrue(before.equals(vat.getUpdateTag()), "Timer leaked to clients");
            vat.load(vat.saveWithoutMetadata());
            for (int i = 0; i < 499; i++) {
                vat.tick();
            }
            h.assertTrue(hooks.vats == 1 && vat.getDisplayItem(0).is(ModItems.SOYBEAN.get())
                    && vat.getFluid().getAmount() == 1000, "Cancellation consumed inputs");
            level.removeBlock(root.above(), false);
            level.setBlockAndUpdate(root.above(), Blocks.WHITE_CARPET.defaultBlockState());
            for (int i = 0; i < 601; i++) {
                vat.tick();
            }
            h.assertTrue(hooks.vats == 2 && vat.getState() == VatBlockEntity.State.DONE
                    && vat.getOutput().getCount() == 2 && vat.getFluid().isEmpty(), "Changed yield lost");
            put(h, player, root, Items.AIR);
            h.assertTrue(vat.getState() == VatBlockEntity.State.IDLE, "Did not reset");
        } finally {
            MinecraftForge.EVENT_BUS.unregister(hooks);
        }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void vatBottleJarAndMixedYield(GameTestHelper h) {
        var level = h.getLevel();
        var root = h.absolutePos(HERE);
        var player = player(h);
        h.setBlock(HERE, ModBlocks.VAT.get());
        var vat = (VatBlockEntity) level.getBlockEntity(root);
        var family = ModFluids.SOY_SAUCE;
        put(h, player, root, family.bottle().get());
        put(h, player, root, family.jar().get());
        h.assertTrue(vat.getFluid().getAmount() == 300, "Did not combine 250 and 50 mB");
        put(h, player, root, Items.GLASS_BOTTLE);
        put(h, player, root, FluidRegistryHelper.EMPTY_JAR.get());
        h.assertTrue(vat.getFluid().isEmpty(), "Volume changed on extraction");
        put(h, player, root, ModItems.NAPA_CABBAGE.get());
        put(h, player, root, ModItems.SALT.get());
        put(h, player, root, Items.WATER_BUCKET);
        level.setBlockAndUpdate(root.above(), Blocks.STONE.defaultBlockState());
        for (int i = 0; i < 1200; i++) {
            vat.tick();
        }
        h.assertTrue(vat.getState() == VatBlockEntity.State.DONE && !vat.getOutput().isEmpty()
                && vat.getFluid().getFluid() == ModFluids.SOUR_WATER.source().get(), "Incomplete pickle batch");
        put(h, player, root, Items.AIR);
        h.assertTrue(vat.getState() == VatBlockEntity.State.DONE
                && !use(player, root, ModItems.NAPA_CABBAGE.get(), 0), "Chained fermentation");
        put(h, player, root, Items.BUCKET);
        h.assertTrue(vat.getState() == VatBlockEntity.State.IDLE, "Liquid output locked the vat");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void quadStoveCooksRice(GameTestHelper h) {
        var level = h.getLevel();
        var root = h.absolutePos(HERE);
        var player = player(h);
        var hooks = new Hooks(root);
        var stove = ModBlocks.BIG_STOVE.get();
        h.setBlock(HERE, stove);
        stove.setPlacedBy(level, root, level.getBlockState(root), player, new ItemStack(stove));
        var pot = (BigPotBlockEntity) level.getBlockEntity(root);
        var other = root.south().east();
        for (var part : Part.values()) {
            var cell = root.offset(part.getOffset(Direction.NORTH));
            var entity = level.getBlockEntity(cell);
            boolean expected = part == Part.NW
                    ? entity instanceof BigPotBlockEntity
                    : entity instanceof QuadProxyBlockEntity;
            h.assertTrue(level.getBlockState(cell).is(stove) && expected,
                    "Unexpected controller for " + part);
        }
        var proxyBe = level.getBlockEntity(other);
        h.assertTrue(proxyBe != null
                && proxyBe.getCapability(ForgeCapabilities.ITEM_HANDLER).isPresent()
                && proxyBe.getCapability(ForgeCapabilities.FLUID_HANDLER).isPresent(),
                "Proxy cell did not forward capabilities");
        MinecraftForge.EVENT_BUS.register(hooks);
        try {
            player.setShiftKeyDown(true);
            h.assertTrue(!use(player, root.east(), Items.AIR, 0),
                    "Bare stove must ignore empty shift-right-click");
            player.setShiftKeyDown(false);
            h.assertTrue(!pot.isInstalled()
                    && level.getBlockState(root).getValue(BigStoveBlock.POT) == BigStoveBlock.Pot.NONE,
                    "Empty shift-right-click on bare stove must not spawn a pot");
            put(h, player, other, ModItems.BIG_IRON_POT.get());
            put(h, player, other, Items.WATER_BUCKET);
            put(h, player, other, Items.WATER_BUCKET);
            var rice = BuiltInRegistries.ITEM.get(new ResourceLocation("farmersdelight:rice"));
            var items = pot.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(AssertionError::new);
            for (int i = 0; i < 4; i++) {
                items.insertItem(i, new ItemStack(rice, 2), false);
            }
            pot.tick();
            h.assertTrue(pot.getDisplayItem(BigPotBlockEntity.MEAL_DISPLAY_SLOT).isEmpty() && !pot.isCooking(),
                    "Uncovered pot cooked");
            player.setShiftKeyDown(true);
            put(h, player, root.east(), Items.AIR);
            player.setShiftKeyDown(false);
            h.assertTrue(pot.isCovered(), "Lid did not close");
            pot.tick();
            var before = pot.getUpdateTag();
            h.assertTrue(before.getBoolean("Cooking") && !before.contains("Remaining") && !before.contains("Fuel"),
                    "Pot should sync cooking state without private counters");
            for (int i = 0; i < 298; i++) {
                pot.tick();
            }
            h.assertTrue(before.equals(pot.getUpdateTag()) && pot.getOutput().isEmpty(), "Premature update");
            pot.tick();
            h.assertTrue(hooks.pots == 1
                    && pot.getDisplayItem(BigPotBlockEntity.MEAL_DISPLAY_SLOT).is(ModItems.PEN_MI_FAN.get())
                    && pot.getDisplayItem(BigPotBlockEntity.MEAL_DISPLAY_SLOT).getCount() == 1,
                    "No cooked rice");
            // 连续烹饪第二锅（验证 stacksTo(1) 的大盆盛宴仍可在锅内堆叠继续煮）
            for (int i = 0; i < 300; i++) {
                pot.tick();
            }
            h.assertTrue(!pot.getUpdateTag().getBoolean("Cooking")
                    && hooks.pots == 2
                    && pot.getDisplayItem(BigPotBlockEntity.MEAL_DISPLAY_SLOT).is(ModItems.PEN_MI_FAN.get())
                    && pot.getDisplayItem(BigPotBlockEntity.MEAL_DISPLAY_SLOT).getCount() == 2,
                    "Pot did not continue cooking second batch");
            // 未取出展示槽产物前，自动化应仍可向输入槽添加原料、向流体槽注入流体
            var fluids = pot.getCapability(ForgeCapabilities.FLUID_HANDLER).orElseThrow(AssertionError::new);
            h.assertTrue(items.insertItem(0, new ItemStack(rice), false).isEmpty(),
                    "Item input blocked while meal awaits serving");
            h.assertTrue(fluids.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE) == 1000,
                    "Fluid input blocked while meal awaits serving");
            items.insertItem(BigPotBlockEntity.CONTAINER_SLOT, new ItemStack(Items.BOWL), false);
            pot.tick();
            h.assertTrue(pot.getDisplayItem(BigPotBlockEntity.OUTPUT_SLOT).isEmpty(), "Wrong serving vessel");
            pot.getInventory().setStackInSlot(BigPotBlockEntity.CONTAINER_SLOT, ItemStack.EMPTY);
            items.insertItem(BigPotBlockEntity.CONTAINER_SLOT, new ItemStack(ModItems.LARGE_BASIN.get(), 2), false);
            pot.tick();
            h.assertTrue(pot.getDisplayItem(BigPotBlockEntity.MEAL_DISPLAY_SLOT).is(ModItems.PEN_MI_FAN.get())
                    && pot.getDisplayItem(BigPotBlockEntity.MEAL_DISPLAY_SLOT).getCount() == 1
                    && pot.getDisplayItem(BigPotBlockEntity.CONTAINER_SLOT).is(ModItems.LARGE_BASIN.get())
                    && pot.getDisplayItem(BigPotBlockEntity.CONTAINER_SLOT).getCount() == 1
                    && pot.getDisplayItem(BigPotBlockEntity.OUTPUT_SLOT).is(ModItems.PEN_MI_FAN.get())
                    && pot.getDisplayItem(BigPotBlockEntity.OUTPUT_SLOT).getCount() == 1,
                    "First serving of unstackable feast not dispensed");
            h.assertTrue(items.extractItem(BigPotBlockEntity.OUTPUT_SLOT, 1, false).is(ModItems.PEN_MI_FAN.get()),
                    "Could not extract first serving");
            pot.tick();
            h.assertTrue(pot.getDisplayItem(BigPotBlockEntity.MEAL_DISPLAY_SLOT).isEmpty()
                    && pot.getDisplayItem(BigPotBlockEntity.CONTAINER_SLOT).isEmpty()
                    && pot.getDisplayItem(BigPotBlockEntity.OUTPUT_SLOT).is(ModItems.PEN_MI_FAN.get())
                    && pot.getDisplayItem(BigPotBlockEntity.OUTPUT_SLOT).getCount() == 1,
                    "Rice not served continuously");
            level.removeBlock(other, false);
            h.assertTrue(level.isEmptyBlock(root), "Orphaned controller");
        } finally {
            MinecraftForge.EVENT_BUS.unregister(hooks);
        }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void quadStoveAutoOutputsContainerlessMeal(GameTestHelper h) {
        var level = h.getLevel();
        var root = h.absolutePos(HERE);
        var player = player(h);
        var stove = ModBlocks.BIG_STOVE.get();
        h.setBlock(HERE, stove);
        stove.setPlacedBy(level, root, level.getBlockState(root), player, new ItemStack(stove));
        var pot = (BigPotBlockEntity) level.getBlockEntity(root);
        put(h, player, root, ModItems.BIG_IRON_POT.get());
        var items = pot.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(AssertionError::new);
        for (int i = 0; i < BigPotBlockEntity.INPUT_COUNT; i++) {
            items.insertItem(i, new ItemStack(ModItems.SOYBEAN.get(), 2), false);
        }
        player.setShiftKeyDown(true);
        put(h, player, root, Items.AIR);
        player.setShiftKeyDown(false);
        h.assertTrue(pot.isCovered(), "Lid did not close");
        // FD 厨锅大酱块 cookingtime=240，大灶按 0.75 倍加速应为 180 ticks
        for (int i = 0; i < 185; i++) {
            pot.tick();
        }
        h.assertTrue(pot.getUpdateTag().contains("Serving"), "Update tag missing Serving");
        h.assertTrue(pot.getDisplayItem(BigPotBlockEntity.MEAL_DISPLAY_SLOT).isEmpty()
                && pot.getDisplayItem(BigPotBlockEntity.OUTPUT_SLOT).is(ModItems.SOY_PASTE_CHUNK.get())
                && pot.getDisplayItem(BigPotBlockEntity.OUTPUT_SLOT).getCount() == 1,
                "Containerless meal did not move to output slot at 0.75x cook time");
        // 未取出输出槽产物前，自动化应仍可向输入槽添加原料、向流体槽注入流体
        var fluids = pot.getCapability(ForgeCapabilities.FLUID_HANDLER).orElseThrow(AssertionError::new);
        h.assertTrue(items.insertItem(0, new ItemStack(ModItems.SOYBEAN.get()), false).isEmpty(),
                "Item input blocked while output slot has meal");
        h.assertTrue(fluids.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE) == 1000,
                "Fluid input blocked while output slot has meal");
        // 清空刚才验证注水的清水，以便后续继续干烧大酱块
        pot.clearFluid();
        // 占住输出槽后再次烹饪，验证滞留于展示槽且自动化不可直接从展示槽取出
        pot.getInventory().setStackInSlot(BigPotBlockEntity.OUTPUT_SLOT, new ItemStack(Items.CARROT));
        for (int i = 0; i < 205; i++) {
            pot.tick();
        }
        h.assertTrue(pot.getDisplayItem(BigPotBlockEntity.MEAL_DISPLAY_SLOT).is(ModItems.SOY_PASTE_CHUNK.get())
                && pot.getDisplayItem(BigPotBlockEntity.MEAL_DISPLAY_SLOT).getCount() == 1,
                "Blocked meal did not stay in meal display slot");
        h.assertTrue(items.extractItem(BigPotBlockEntity.MEAL_DISPLAY_SLOT, 1, false).isEmpty(),
                "Meal display slot must not allow direct extraction");
        // 清空输出槽后下一次 tick 自动移入
        pot.getInventory().setStackInSlot(BigPotBlockEntity.OUTPUT_SLOT, ItemStack.EMPTY);
        pot.tick();
        h.assertTrue(pot.getDisplayItem(BigPotBlockEntity.MEAL_DISPLAY_SLOT).isEmpty()
                && pot.getDisplayItem(BigPotBlockEntity.OUTPUT_SLOT).is(ModItems.SOY_PASTE_CHUNK.get())
                && pot.getDisplayItem(BigPotBlockEntity.OUTPUT_SLOT).getCount() == 1,
                "Unblocked meal did not move to output slot");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void quadStoveStrictFluidAndMinimalAmount(GameTestHelper h) {
        var level = h.getLevel();
        var root = h.absolutePos(HERE);
        var player = player(h);
        var stove = ModBlocks.BIG_STOVE.get();
        h.setBlock(HERE, stove);
        stove.setPlacedBy(level, root, level.getBlockState(root), player, new ItemStack(stove));
        var pot = (BigPotBlockEntity) level.getBlockEntity(root);
        put(h, player, root, ModItems.BIG_IRON_POT.get());
        var items = pot.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(AssertionError::new);
        player.setShiftKeyDown(true);
        put(h, player, root, Items.AIR);
        player.setShiftKeyDown(false);

        // 1. 锅内有水时，干烧 FD 配方（大酱块）应被拒绝
        for (int i = 0; i < BigPotBlockEntity.INPUT_COUNT; i++) {
            items.insertItem(i, new ItemStack(ModItems.SOYBEAN.get()), false);
        }
        pot.fillFluid(new FluidStack(Fluids.WATER, 250), IFluidHandler.FluidAction.EXECUTE);
        for (int i = 0; i < 205; i++) {
            pot.tick();
        }
        h.assertTrue(!pot.isCooking()
                && pot.getDisplayItem(BigPotBlockEntity.MEAL_DISPLAY_SLOT).isEmpty()
                && pot.getDisplayItem(BigPotBlockEntity.OUTPUT_SLOT).isEmpty(),
                "Dry FD recipe must not cook when tank has fluid");

        // 清空并测试热可可
        for (int i = 0; i < BigPotBlockEntity.INPUT_COUNT; i++) {
            pot.getInventory().setStackInSlot(i, ItemStack.EMPTY);
        }
        pot.clearFluid();

        // 2. 空流体槽时直接把 milk_bottle 放进 3x2 输入槽不得匹配
        var milkBottle = vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get();
        var hotCocoa = vectorwing.farmersdelight.common.registry.ModItems.HOT_COCOA.get();
        items.insertItem(0, new ItemStack(milkBottle), false);
        items.insertItem(1, new ItemStack(Items.SUGAR), false);
        items.insertItem(2, new ItemStack(Items.COCOA_BEANS), false);
        items.insertItem(3, new ItemStack(Items.COCOA_BEANS), false);
        for (int i = 0; i < 205; i++) {
            pot.tick();
        }
        h.assertTrue(!pot.isCooking()
                && pot.getDisplayItem(BigPotBlockEntity.MEAL_DISPLAY_SLOT).isEmpty()
                && pot.getDisplayItem(BigPotBlockEntity.OUTPUT_SLOT).isEmpty(),
                "Milk bottle in 3x2 grid must not satisfy FD fluid recipe");

        // 3. 仅在左侧流体槽放入 250mB 牛奶 + 糖 + 2 可可豆，应按最小流体量成功匹配并仅消耗 250mB
        pot.getInventory().setStackInSlot(0, ItemStack.EMPTY);
        h.assertTrue(ForgeMod.MILK.isPresent(), "ForgeMod.MILK not enabled");
        pot.fillFluid(new FluidStack(ForgeMod.MILK.get(), 250), IFluidHandler.FluidAction.EXECUTE);
        for (int i = 0; i < 205; i++) {
            pot.tick();
        }
        h.assertTrue(pot.getFluid().isEmpty()
                && pot.getDisplayItem(BigPotBlockEntity.MEAL_DISPLAY_SLOT).is(hotCocoa),
                "Hot cocoa did not cook with 250mB milk in tank");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void fluidItemResolverAndMultiFluidSplit(GameTestHelper h) {
        var level = h.getLevel();
        var milkBottle = vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get();

        // 1. 内置与 Forge 解析器校验
        h.assertTrue(FluidItemResolverRegistry.resolveContained(level, WaterContainerHelper.waterBottle())
                .map(c -> c.fluid().getFluid().isSame(Fluids.WATER) && c.fluid().getAmount() == 250
                        && c.emptyContainer().is(Items.GLASS_BOTTLE))
                .orElse(false), "Water bottle resolver failed");
        h.assertTrue(FluidItemResolverRegistry.resolveContained(level, new ItemStack(ModItems.WATER_BASIN.get()))
                .map(c -> c.fluid().getFluid().isSame(Fluids.WATER) && c.fluid().getAmount() == 1000
                        && c.emptyContainer().is(ModItems.LARGE_BASIN.get()))
                .orElse(false), "Water basin resolver failed");
        h.assertTrue(FluidItemResolverRegistry.resolveContained(level, new ItemStack(milkBottle))
                .map(c -> c.fluid().getFluid().isSame(ForgeMod.MILK.get()) && c.fluid().getAmount() == 250)
                .orElse(false), "FD milk bottle resolver failed");

        // 2. 自定义扩展注册与注销
        var customId = new ResourceLocation(NortheastChinaDelight.MODID, "gametest_custom_fluid");
        FluidItemResolverRegistry.register(customId, 50, (lvl, stack) ->
                stack.is(Items.SLIME_BALL)
                        ? Optional.of(new ContainedFluid(new FluidStack(Fluids.WATER, 100), new ItemStack(Items.BOWL)))
                        : Optional.empty());
        try {
            h.assertTrue(FluidItemResolverRegistry.resolveContained(level, new ItemStack(Items.SLIME_BALL))
                    .map(c -> c.fluid().getAmount() == 100 && c.emptyContainer().is(Items.BOWL))
                    .orElse(false), "Custom resolver not invoked");
        } finally {
            FluidItemResolverRegistry.unregister(customId);
        }
        h.assertTrue(FluidItemResolverRegistry.resolveContained(level, new ItemStack(Items.SLIME_BALL)).isEmpty(),
                "Custom resolver not unregistered");

        // 3. 混合 Tag 防误伤（流体容器 + 纯固体）
        var mixed = Ingredient.of(Items.WATER_BUCKET, Items.APPLE);
        h.assertTrue(FluidItemResolverRegistry.resolveIngredientFluids(level, mixed).isEmpty(),
                "Mixed ingredient must not be treated as pure fluid");

        // 4. 多流体基底拆分（1000mB 水 > 250mB 牛奶 → 水做基底走流体槽，牛奶瓶保留为固体原料）
        var ingredients = NonNullList.of(Ingredient.EMPTY,
                Ingredient.of(Items.WATER_BUCKET),
                Ingredient.of(milkBottle),
                Ingredient.of(Items.SUGAR));
        var multiRecipe = new CookingPotRecipe(
                new ResourceLocation(NortheastChinaDelight.MODID, "gametest_multi_fluid"),
                "",
                null,
                ingredients,
                new ItemStack(Items.CAKE),
                ItemStack.EMPTY,
                1.0F,
                200);
        var analysis = BigPotCookingCompat.analyzeRecipe(level, multiRecipe, FluidStack.EMPTY);
        h.assertTrue(analysis.hasBaseFluid()
                && analysis.requiredAmountForFluid(Fluids.WATER) == 1000
                && analysis.solidIngredients().size() == 2,
                "Multi-fluid base split failed: expected water=1000 and 2 solids");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void quadStoveGuiFluidAndRecipeBookPlacement(GameTestHelper h) {
        var level = h.getLevel();
        var root = h.absolutePos(HERE);
        var player = player(h);
        var stove = ModBlocks.BIG_STOVE.get();
        h.setBlock(HERE, stove);
        stove.setPlacedBy(level, root, level.getBlockState(root), player, new ItemStack(stove));
        var pot = (BigPotBlockEntity) level.getBlockEntity(root);
        put(h, player, root, ModItems.BIG_IRON_POT.get());

        var menu = (BigPotMenu) pot.createMenu(1, player.getInventory(), player);
        h.assertTrue(menu != null, "Menu creation failed");

        // 1. 手持水瓶点击倒入 + 空手清空 + 手持水桶倒入 + 手持玻璃瓶舀出
        menu.setCarried(WaterContainerHelper.waterBottle());
        h.assertTrue(menu.clickMenuButton(player, BigPotMenu.BUTTON_FLUID_INTERACT)
                && pot.getFluid().getFluid().isSame(Fluids.WATER)
                && pot.getFluid().getAmount() == 250
                && menu.getCarried().is(Items.GLASS_BOTTLE),
                "GUI pour water bottle failed");
        menu.setCarried(ItemStack.EMPTY);
        h.assertTrue(menu.clickMenuButton(player, BigPotMenu.BUTTON_FLUID_CLEAR)
                && pot.getFluid().isEmpty(),
                "GUI clear fluid failed");
        menu.setCarried(new ItemStack(Items.WATER_BUCKET));
        h.assertTrue(menu.clickMenuButton(player, BigPotMenu.BUTTON_FLUID_INTERACT)
                && pot.getFluid().getAmount() == 1000
                && menu.getCarried().is(Items.BUCKET),
                "GUI pour water bucket failed");
        menu.setCarried(new ItemStack(Items.GLASS_BOTTLE));
        h.assertTrue(menu.clickMenuButton(player, BigPotMenu.BUTTON_FLUID_INTERACT)
                && pot.getFluid().getAmount() == 750
                && WaterContainerHelper.isWaterBottle(menu.getCarried()),
                "GUI drain water bottle failed");

        // 2. 缺料（缺牛奶或缺固体）点击 hot_cocoa 不抛异常、不误填/不清空现有输入槽，补齐后再点击自动倒空牛奶瓶并仅填固体原料
        pot.clearFluid();
        player.getInventory().clearContent();
        menu.setCarried(ItemStack.EMPTY);
        var milkBottle = vectorwing.farmersdelight.common.registry.ModItems.MILK_BOTTLE.get();
        var hotCocoaRecipe = level.getRecipeManager()
                .byKey(new ResourceLocation("farmersdelight", "cooking/hot_cocoa"))
                .orElseThrow(AssertionError::new);
        ServerPlayer serverPlayer = FakePlayerFactory.get(level,
                new GameProfile(UUID.randomUUID(), "ncd_fluid_tester"));
        // 仅放糖（缺牛奶、缺可可豆）：点击不得破坏现有输入槽、不得倒入牛奶
        pot.getInventory().setStackInSlot(0, new ItemStack(Items.SUGAR));
        serverPlayer.getInventory().clearContent();
        menu.handlePlacement(false, hotCocoaRecipe, serverPlayer);
        h.assertTrue(pot.getFluid().isEmpty() && pot.getDisplayItem(0).is(Items.SUGAR),
                "Missing ingredients placement should preserve existing slot and trigger ghost preview");
        // 补齐完整原料后再点击
        pot.getInventory().setStackInSlot(0, ItemStack.EMPTY);
        player.getInventory().add(new ItemStack(milkBottle));
        player.getInventory().add(new ItemStack(Items.SUGAR));
        player.getInventory().add(new ItemStack(Items.COCOA_BEANS, 2));
        h.assertTrue(menu.canSatisfyFluidForRecipe(player, hotCocoaRecipe),
                "canSatisfyFluidForRecipe should detect milk bottle in inventory");
        serverPlayer.getInventory().replaceWith(player.getInventory());
        menu.handlePlacement(false, hotCocoaRecipe, serverPlayer);
        h.assertTrue(pot.getFluid().getFluid().isSame(ForgeMod.MILK.get())
                && pot.getFluid().getAmount() == 250,
                "Recipe book placement did not auto-pour milk bottle");
        for (int i = 0; i < BigPotBlockEntity.INPUT_COUNT; i++) {
            h.assertTrue(!pot.getDisplayItem(i).is(milkBottle),
                    "Recipe book placement must not place milk bottle in 3x2 grid");
        }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void grillPrefixesAndFallback(GameTestHelper h) {
        var level = h.getLevel();
        var root = h.absolutePos(HERE);
        var player = player(h);
        var hooks = new Hooks(root);
        h.setBlock(HERE, ModBlocks.GRILL_STOVE.get());
        var grill = (GrillStoveBlockEntity) level.getBlockEntity(root);
        MinecraftForge.EVENT_BUS.register(hooks);
        try {
            put(h, player, root, ModItems.OIL_EDGE.get());
            var oil = ModFluids.CHILI_OIL;
            h.assertTrue(!use(player, root, oil.jar().get(), 0) && player.getMainHandItem().is(oil.jar().get()),
                    "Accepted wrong order or consumed jar");
            put(h, player, root, ModItems.SALT.get());
            put(h, player, root, oil.jar().get());
            h.assertTrue(player.getInventory().countItem(FluidRegistryHelper.EMPTY_JAR.get()) == 1, "No empty jar");
            h.assertTrue(use(player, root, ModItems.CHICKEN_FRAME.get(), 1)
                    && use(player, root, Items.SUGAR, 1)
                    && use(player, root, oil.bottle().get(), 1), "Unordered steps rejected");
            h.assertTrue(player.getInventory().countItem(Items.GLASS_BOTTLE) == 1, "No empty bottle");
            h.assertTrue(use(player, root, Items.PORKCHOP, 2), "Vanilla fallback rejected");
            h.assertTrue(use(player, root, ModItems.CORN.get(), 3), "Corn rejected");
            var snapshot = grill.getUpdateTag();
            var mirror = new GrillStoveBlockEntity(root, level.getBlockState(root));
            mirror.handleUpdateTag(snapshot);
            h.assertTrue(mirror.getAppliedSeasonings(0).size() == 2
                    && mirror.getAppliedSeasonings(0).get(0).is(ModItems.SALT.get())
                    && mirror.getAppliedSeasonings(1).get(0).is(Items.SUGAR)
                    && mirror.getAppliedSeasonings(2).isEmpty(),
                    "Client cannot reconstruct seasoning prefixes");
            for (int i = 0; i < 200; i++) {
                grill.tick();
            }
            h.assertTrue(snapshot.equals(grill.getUpdateTag()), "Grill synced private counters");
            grill.load(grill.saveWithoutMetadata());
            for (int i = 0; i < 400; i++) {
                grill.tick();
            }
            mirror.handleUpdateTag(grill.getUpdateTag());
            h.assertTrue(mirror.isFinished(0)
                    && mirror.getAppliedSeasonings(0).isEmpty(), "Completed grill retained steps");
            h.assertTrue(hooks.grills == 3 && grill.getDisplayItem(0).is(ModItems.GRILLED_OIL_EDGE.get())
                    && grill.getDisplayItem(1).is(ModItems.GRILLED_CHICKEN_FRAME.get())
                    && grill.getDisplayItem(2).is(Items.COOKED_PORKCHOP), "Wrong grilled results");
            player.setShiftKeyDown(true);
            h.assertTrue(use(player, root, Items.AIR, 3)
                    && grill.getDisplayItem(3).isEmpty(), "Could not reclaim input");
        } finally {
            MinecraftForge.EVENT_BUS.unregister(hooks);
        }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void mortarRightClickAndFluid(GameTestHelper h) {
        var root = h.absolutePos(HERE);
        var player = player(h);
        var hooks = new Hooks(root);
        h.setBlock(HERE, ModBlocks.WOODEN_MORTAR.get());
        var mortar = (WoodenMortarBlockEntity) h.getLevel().getBlockEntity(root);
        MinecraftForge.EVENT_BUS.register(hooks);
        try {
            put(h, player, root, ModItems.SOYBEAN.get());
            for (int i = 0; i < 3; i++) {
                put(h, player, root, ModItems.WOODEN_MALLET.get());
            }
            h.assertTrue(hooks.mortars == 1 && mortar.getFluid().getAmount() == 50, "Expected one jar of oil");
            put(h, player, root, FluidRegistryHelper.EMPTY_JAR.get());
            h.assertTrue(mortar.getFluid().isEmpty()
                    && player.getInventory().countItem(ModFluids.VEGETABLE_OIL.jar().get()) == 1,
                    "Oil not collected");
            put(h, player, root, ModItems.SWEET_POTATO.get());
            put(h, player, root, Items.WATER_BUCKET);
            for (int i = 0; i < 3; i++) {
                put(h, player, root, ModItems.WOODEN_MALLET.get());
            }
            h.assertTrue(hooks.mortars == 2 && !mortar.getOutput().isEmpty()
                    && mortar.getFluid().isEmpty(), "Wet recipe failed");
        } finally {
            MinecraftForge.EVENT_BUS.unregister(hooks);
        }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void quadStoveAwardsAndDropsExperience(GameTestHelper h) {
        var level = h.getLevel();
        var root = h.absolutePos(HERE);
        var player = player(h);
        var stove = ModBlocks.BIG_STOVE.get();
        h.setBlock(HERE, stove);
        stove.setPlacedBy(level, root, level.getBlockState(root), player, new ItemStack(stove));
        var pot = (BigPotBlockEntity) level.getBlockEntity(root);
        put(h, player, root, ModItems.BIG_IRON_POT.get());
        put(h, player, root, Items.WATER_BUCKET);
        var rice = BuiltInRegistries.ITEM.get(new ResourceLocation("farmersdelight:rice"));
        var items = pot.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(AssertionError::new);
        for (int i = 0; i < 4; i++) {
            items.insertItem(i, new ItemStack(rice, 2), false);
        }
        player.setShiftKeyDown(true);
        put(h, player, root, Items.AIR);
        player.setShiftKeyDown(false);

        // 1. 烹饪一锅盆装米饭（300 ticks, 1.5 XP）并检查 RecipesUsed NBT
        for (int i = 0; i < 305; i++) {
            pot.tick();
        }
        var recipeKey = NortheastChinaDelight.MODID + ":big_pot_cooking/steamed_rice";
        h.assertTrue(pot.saveWithoutMetadata().getCompound("RecipesUsed").getInt(recipeKey) == 1,
                "RecipesUsed did not record steamed_rice after cooking");

        // 2. 盛出到成品槽并通过 BigPotMenu 成品槽取出，验证弹出经验球并清空暂存
        items.insertItem(BigPotBlockEntity.CONTAINER_SLOT, new ItemStack(ModItems.LARGE_BASIN.get()), false);
        pot.tick();
        var searchBox = new AABB(root).inflate(4.0);
        player.moveTo(Vec3.atCenterOf(root).add(0.0, 1.0, 0.0));
        level.getEntitiesOfClass(ExperienceOrb.class, searchBox).forEach(ExperienceOrb::discard);
        var menu = new BigPotMenu(1, player.getInventory(), pot, pot.getMenuData());
        var outSlot = menu.getSlot(BigPotBlockEntity.OUTPUT_SLOT);
        var taken = outSlot.remove(1);
        h.assertTrue(taken.is(ModItems.PEN_MI_FAN.get()), "Menu output slot did not hold steamed_rice");
        outSlot.onTake(player, taken);
        var orbsFromTake = level.getEntitiesOfClass(ExperienceOrb.class, searchBox);
        h.assertTrue(!orbsFromTake.isEmpty() && orbsFromTake.stream().mapToInt(ExperienceOrb::getValue).sum() > 0,
                "Taking result from BigPotMenu did not spawn experience orbs");
        h.assertTrue(pot.saveWithoutMetadata().getCompound("RecipesUsed").isEmpty(),
                "RecipesUsed was not cleared after player took result");

        // 3. 再煮一锅并通过漏斗式 IItemHandler 抽走，验证经验暂存；敲掉铁锅时掉落经验球
        orbsFromTake.forEach(ExperienceOrb::discard);
        pot.fillFluid(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);
        for (int i = 0; i < 305; i++) {
            pot.tick();
        }
        items.insertItem(BigPotBlockEntity.CONTAINER_SLOT, new ItemStack(ModItems.LARGE_BASIN.get()), false);
        pot.tick();
        h.assertTrue(items.extractItem(BigPotBlockEntity.OUTPUT_SLOT, 1, false).is(ModItems.PEN_MI_FAN.get()),
                "Hopper-style extraction failed");
        h.assertTrue(pot.saveWithoutMetadata().getCompound("RecipesUsed").getInt(recipeKey) == 1,
                "Hopper extraction must keep RecipesUsed banked in pot");
        pot.dropContents();
        var orbsFromBreak = level.getEntitiesOfClass(ExperienceOrb.class, searchBox);
        h.assertTrue(!orbsFromBreak.isEmpty() && orbsFromBreak.stream().mapToInt(ExperienceOrb::getValue).sum() > 0,
                "Breaking pot did not drop banked experience orbs");
        h.assertTrue(pot.saveWithoutMetadata().getCompound("RecipesUsed").isEmpty(),
                "RecipesUsed was not cleared after dropContents");
        h.succeed();
    }

    private static Player player(GameTestHelper h) {
        var player = h.makeMockPlayer();
        player.getAbilities().instabuild = false;
        return player;
    }

    private static boolean use(Player player, BlockPos pos, Item item, int index) {
        player.setItemInHand(HAND, new ItemStack(item));
        var level = player.level();
        var point = Vec3.atLowerCornerOf(pos).add(0.25 + index % 2 * 0.5, 1, 0.25 + index / 2 * 0.5);
        return level.getBlockState(pos).use(level, player, HAND,
                new BlockHitResult(point, Direction.UP, pos, false)).consumesAction();
    }

    private static void put(GameTestHelper h, Player player, BlockPos pos, Item item) {
        h.assertTrue(use(player, pos, item, 0), "Rejected " + item);
    }

    public static final class Hooks {
        private final BlockPos pos;
        int vats;
        int pots;
        int grills;
        int mortars;

        Hooks(BlockPos pos) {
            this.pos = pos;
        }

        @SubscribeEvent
        public void vat(VatFermentEvent event) {
            if (!event.getPos().equals(pos)) {
                return;
            }
            if (++vats == 1) {
                event.setCanceled(true);
            } else {
                event.setItem(new ItemStack(ModItems.BEAN_SPROUTS.get(), 2));
            }
        }

        @SubscribeEvent
        public void pot(BigPotCookEvent event) {
            if (event.getPos().equals(pos)) {
                pots++;
            }
        }

        @SubscribeEvent
        public void grill(GrillCookEvent event) {
            if (event.getPos().equals(pos)) {
                grills++;
            }
        }

        @SubscribeEvent
        public void mortar(MortarPoundEvent event) {
            if (event.getPos().equals(pos)) {
                mortars++;
            }
        }
    }
}
