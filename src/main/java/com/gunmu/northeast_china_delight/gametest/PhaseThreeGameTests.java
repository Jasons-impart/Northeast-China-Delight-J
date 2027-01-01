package com.gunmu.northeast_china_delight.gametest;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.api.loot.IModLootInfoProvider;
import com.gunmu.northeast_china_delight.common.block.base.AbstractQuadBlock.Part;
import com.gunmu.northeast_china_delight.common.block.base.AbstractQuadBlock;
import com.gunmu.northeast_china_delight.common.block.bed.FloralDoubleBedBlock;
import com.gunmu.northeast_china_delight.common.block.station.BigStoveBlock;
import com.gunmu.northeast_china_delight.common.block.station.HandPumpBlock;
import com.gunmu.northeast_china_delight.common.loot.ButcherLootModifier;
import com.gunmu.northeast_china_delight.common.loot.ChestLootConfigModifier;
import com.gunmu.northeast_china_delight.common.loot.FishermanLootModifier;
import com.gunmu.northeast_china_delight.common.loot.NortheastFishingLootModifier;
import com.gunmu.northeast_china_delight.common.loot.PigOffalLootModifier;
import com.gunmu.northeast_china_delight.common.loot.StructureSeedsLootModifier;
import com.gunmu.northeast_china_delight.common.loot.VillageSeedsLootModifier;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import com.gunmu.northeast_china_delight.common.villager.ModVillagerProfessions;
import com.gunmu.northeast_china_delight.common.worldgen.CourtyardPiece;
import com.gunmu.northeast_china_delight.common.worldgen.NortheastCourtyardStructure;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.player.SleepingTimeCheckEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import vectorwing.farmersdelight.common.block.FeastBlock;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static net.minecraft.world.InteractionHand.MAIN_HAND;

@GameTestHolder(NortheastChinaDelight.MODID)
@PrefixGameTestTemplate(false)
public final class PhaseThreeGameTests {
    @GameTest(template = "empty")
    public static void doubleBedLifecycle(GameTestHelper h) {
        var level = h.getLevel();
        var bed = ModBlocks.FLORAL_DOUBLE_BED.get();
        var root = h.absolutePos(new BlockPos(1, 2, 1));
        for (BlockPos p : BlockPos.betweenClosed(root.offset(-1, -1, -1), root.offset(2, -1, 2))) {
            level.setBlockAndUpdate(p, Blocks.STONE.defaultBlockState());
        }
        var left = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "bed-test"));
        left.setPos(root.west().getCenter());
        left.setYRot(0);
        var right = h.makeMockSurvivalPlayer();
        var stack = new ItemStack(bed);
        left.setItemInHand(MAIN_HAND, stack);
        var context = new BlockPlaceContext(left, MAIN_HAND, stack, hit(root));
        var initial = bed.getStateForPlacement(context);
        h.assertTrue(initial != null
                && initial.getValue(AbstractQuadBlock.FACING) == Direction.NORTH, "Placement failed");
        level.setBlockAndUpdate(root, initial);
        bed.setPlacedBy(level, root, initial, left, stack);
        for (DyeColor color : DyeColor.values()) {
            left.setItemInHand(MAIN_HAND, new ItemStack(DyeItem.byColor(color)));
            use(left, root.south().east());
            h.assertTrue(left.getMainHandItem().isEmpty(), "Dye not consumed");
            for (var part : Part.values()) {
                var state = level.getBlockState(root.offset(part.getOffset(Direction.NORTH)));
                h.assertTrue(state.is(bed) && state.getValue(AbstractQuadBlock.PART) == part
                        && state.getValue(FloralDoubleBedBlock.COLOR) == color, "Mismatched bed cell " + part);
            }
        }
        var night = new Object() {
            @SubscribeEvent
            public void allow(SleepingTimeCheckEvent event) {
                if (event.getEntity() == left) {
                    event.setResult(Event.Result.ALLOW);
                }
            }
        };
        MinecraftForge.EVENT_BUS.register(night);
        try {
            use(left, root.south());
            h.assertTrue(left.isSleeping() && root.equals(left.getRespawnPosition()), "Server sleep/spawn failed");
            use(right, root);
            h.assertTrue(!right.isSleeping(), "Two sleepers in one lane");
            use(right, root.south().east());
            h.assertTrue(right.getSleepingPos().orElseThrow().equals(root.east()), "Wrong pillow");
            left.stopSleeping();
            h.assertTrue(!level.getBlockState(root.south()).getValue(FloralDoubleBedBlock.OCCUPIED)
                    && level.getBlockState(root.east()).getValue(FloralDoubleBedBlock.OCCUPIED),
                    "Occupancy crossed lanes");
            h.assertTrue(level.noCollision(left) && Player.findRespawnPositionAndUseSpawnBlock(
                    level, root, 0, false, false).isPresent(), "Unsafe bed exit");
            right.stopSleeping();
        } finally {
            MinecraftForge.EVENT_BUS.unregister(night);
        }
        level.destroyBlock(root.east(), false);
        for (var part : Part.values()) {
            h.assertTrue(level.getBlockState(root.offset(part.getOffset(Direction.NORTH))).isAir(), "Orphan bed part");
        }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void feastNeedsFourBowls(GameTestHelper h) {
        var level = h.getLevel();
        var pos = h.absolutePos(new BlockPos(2, 2, 2));
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        var player = h.makeMockSurvivalPlayer();
        int tested = 0;
        for (var registered : ModBlocks.BLOCKS.getEntries()) {
            if (!(registered.get() instanceof FeastBlock feast)) {
                continue;
            }
            tested++;
            var state = feast.defaultBlockState();
            level.setBlockAndUpdate(pos, state);
            player.getInventory().clearContent();
            use(player, pos);
            h.assertTrue(level.getBlockState(pos).getValue(FeastBlock.SERVINGS) == 4, "Empty hand took food");
            player.setItemInHand(MAIN_HAND, new ItemStack(Items.BOWL, 4));
            for (int i = 0; i < 4; i++) {
                use(player, pos);
            }
            h.assertTrue(level.getBlockState(pos).is(ModBlocks.LARGE_BASIN.get())
                    && player.getInventory().countItem(feast.getServingItem(state).getItem()) == 4
                    && player.getInventory().countItem(Items.BOWL) == 0, "Incorrect portions " + registered.getId());
        }
        h.assertTrue(tested == 10, "Missing feast");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void sideDishMerchantLevels(GameTestHelper h) {
        var levels = VillagerTrades.TRADES.get(ModVillagerProfessions.SIDE_DISH_MERCHANT.get());
        var buyer = h.makeMockSurvivalPlayer();
        for (int level = 1; level <= 5; level++) {
            var pool = levels.get(level);
            h.assertTrue(pool.length >= (level == 5 ? 1 : 2), "Empty trade level " + level);
            for (var listing : pool) {
                var offer = listing.getOffer(buyer, h.getLevel().random);
                h.assertTrue(offer != null && !offer.getResult().isEmpty()
                        && !offer.getBaseCostA().isEmpty(), "Invalid trade");
                if (level == 5) {
                    h.assertTrue(offer.getResult().is(ModItems.CANNED_YELLOW_PEACH.get()), "Peach not guaranteed");
                }
            }
        }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void pumpUsesRisingEdge(GameTestHelper h) {
        var level = h.getLevel();
        var pump = ModBlocks.HAND_PUMP.get();
        var base = h.absolutePos(new BlockPos(2, 2, 2));
        var target = base.north().below();
        var state = pump.defaultBlockState().setValue(HandPumpBlock.FACING, Direction.NORTH);
        level.setBlockAndUpdate(base.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(base, state);
        pump.setPlacedBy(level, base, state, null, ItemStack.EMPTY);
        for (var block : List.of(ModBlocks.VAT.get(), ModBlocks.WOODEN_MORTAR.get())) {
            level.setBlockAndUpdate(target, block.defaultBlockState());
            var handler = level.getBlockEntity(target).getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.UP)
                    .orElseThrow(IllegalStateException::new);
            level.setBlockAndUpdate(base.east(), Blocks.REDSTONE_BLOCK.defaultBlockState());
            var water = handler.getFluidInTank(0).copy();
            h.assertTrue(water.getFluid() == Fluids.WATER && water.getAmount() > 0, "Pump failed " + block);
            level.updateNeighborsAt(base.east(), Blocks.REDSTONE_BLOCK);
            h.assertTrue(handler.getFluidInTank(0).getAmount() == water.getAmount(), "Repeated fill");
            level.removeBlock(base.east(), false);
        }
        // The outlet is over the SE corner. Only NW has a tank.
        var stove = ModBlocks.BIG_STOVE.get();
        var root = target.north().west();
        var installed = stove.defaultBlockState().setValue(BigStoveBlock.POT, BigStoveBlock.Pot.POT);
        level.removeBlock(target, false);
        level.setBlockAndUpdate(root, installed);
        stove.setPlacedBy(level, root, installed, null, ItemStack.EMPTY);
        level.setBlockAndUpdate(base.east(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        var tank = level.getBlockEntity(root).getCapability(ForgeCapabilities.FLUID_HANDLER)
                .orElseThrow(IllegalStateException::new);
        h.assertTrue(tank.getFluidInTank(0).getFluid() == Fluids.WATER, "No water routed to iron pot");
        level.removeBlock(base.east(), false);
        level.setBlockAndUpdate(target, Blocks.CAULDRON.defaultBlockState());
        level.setBlockAndUpdate(base.east(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        h.assertTrue(level.getBlockState(target).is(Blocks.WATER_CAULDRON), "Cauldron stayed empty");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void curtainDyes(GameTestHelper h) {
        var menu = new DummyMenu();
        var grid = new TransientCraftingContainer(menu, 3, 3);
        var level = h.getLevel();
        Map.of(Items.RED_DYE, ModBlocks.FLORAL_DOOR_CURTAIN.get(), Items.BLUE_DYE, ModBlocks.COTTON_DOOR_CURTAIN.get(),
                Items.GREEN_DYE, ModBlocks.ARMY_GREEN_DOOR_CURTAIN.get()).forEach((dye, result) -> {
            grid.setItem(0, new ItemStack(ModBlocks.PLAIN_DOOR_CURTAIN.get()));
            grid.setItem(1, new ItemStack(dye));
            var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow();
            h.assertTrue(recipe.assemble(grid, level.registryAccess()).is(result.asItem()), "Wrong curtain for " + dye);
        });
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void courtyardQuadsSurviveRotation(GameTestHelper h) {
        var manager = h.getLevel().getStructureManager();
        for (String id : NortheastCourtyardStructure.DEFAULT_TEMPLATES) {
            var template = manager.get(DdIds.parse(id)).orElseThrow();
            for (var rotation : Rotation.values()) {
                for (var block : List.of(ModBlocks.FLORAL_DOUBLE_BED.get(), ModBlocks.BIG_STOVE.get())) {
                    var cells = template.filterBlocks(BlockPos.ZERO, CourtyardPiece.settings(rotation), block);
                    if (block == ModBlocks.FLORAL_DOUBLE_BED.get()) {
                        h.assertTrue(!cells.isEmpty(), "Missing bed " + id);
                    }
                    for (var cell : cells) {
                        var root = AbstractQuadBlock.getControllerPos(cell.pos(), cell.state());
                        var facing = cell.state().getValue(AbstractQuadBlock.FACING);
                        for (var part : Part.values()) {
                            h.assertTrue(cells.stream().anyMatch(other -> other.pos()
                                    .equals(root.offset(part.getOffset(facing)))
                                    && other.state().getValue(AbstractQuadBlock.PART) == part), "Broken quad in " + id);
                        }
                    }
                }
            }
        }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void outfitBonusTracksEquipment(GameTestHelper h) {
        var player = h.makeMockSurvivalPlayer();
        double base = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.LARGE_BASIN.get()));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModItems.FLORAL_JACKET.get()));
        player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.WOODEN_MALLET.get()));
        var lid = new ItemStack(ModItems.BIG_POT_LID.get());
        player.setItemSlot(EquipmentSlot.OFFHAND, lid);
        MinecraftForge.EVENT_BUS.post(new LivingEquipmentChangeEvent(player,
                EquipmentSlot.OFFHAND, ItemStack.EMPTY, lid));
        h.assertTrue(player.getAttributeValue(Attributes.ATTACK_DAMAGE) == base + 3, "Missing outfit strength");
        player.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        MinecraftForge.EVENT_BUS.post(new LivingEquipmentChangeEvent(player,
                EquipmentSlot.OFFHAND, lid, ItemStack.EMPTY));
        h.assertTrue(player.getAttributeValue(Attributes.ATTACK_DAMAGE) == base, "Strength persisted");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void lootDescriptions(GameTestHelper h) {
        var none = new LootItemCondition[0];
        List<IModLootInfoProvider> modifiers = List.of(new ButcherLootModifier(none), new FishermanLootModifier(none),
                new StructureSeedsLootModifier(none), new VillageSeedsLootModifier(none),
                new PigOffalLootModifier(none), new NortheastFishingLootModifier(none),
                        new ChestLootConfigModifier(none));
        h.assertTrue(modifiers.size() == 7, "Missing global loot modifier");
        for (var modifier : modifiers) {
            h.assertTrue(modifier.conditions().isEmpty(), "Unexpected loot condition");
            h.assertTrue(modifier.tables().isEmpty() == modifier.chestRemoval().isPresent(),
                    "Each modifier must describe pools or a removal rule");
            h.assertTrue(modifier.chestRemoval().isPresent() == (modifier instanceof ChestLootConfigModifier),
                    "Unexpected loot filter");
            modifier.chestRemoval().ifPresent(rule ->
                    h.assertTrue(!rule.test(new ItemStack(Items.CARROT)), "Filter rejected a vanilla item"));
            for (var pool : modifier.tables()) {
                h.assertTrue(pool.total() > 0 && !pool.rolls().isEmpty()
                        && pool.rolls().stream().allMatch(p -> p > 0 && p <= 1)
                        && pool.entries().stream().allMatch(e -> e.item() != Items.AIR && e.weight() > 0
                        && e.min() > 0 && e.max() >= e.min()), "Invalid loot " + pool.name());
            }
        }
        h.assertTrue(modifiers.get(3).tables().get(0).rolls().equals(List.of(0.4F, 0.15F))
                && modifiers.get(3).tables().get(1).total() == 14, "Village loot rolls");
        var pork = modifiers.get(4).tables().get(0);
        h.assertTrue(pork.maxKinds() == 2 && pork.whenBurning().size() == 2 && pork.entries().size() == 7,
                "Pork alternatives");
        h.assertTrue(modifiers.get(5).tables().stream().allMatch(t -> t.total() == 100), "Fishing weights");
        h.succeed();
    }

    private static BlockHitResult hit(BlockPos pos) {
        return new BlockHitResult(pos.getCenter(), Direction.UP, pos, false);
    }

    private static void use(Player player, BlockPos pos) {
        var level = player.level();
        level.getBlockState(pos).use(level, player, MAIN_HAND, hit(pos));
    }

    private static final class DummyMenu extends AbstractContainerMenu {
        private DummyMenu() {
            super(null, 0);
        }

        @Override
        public ItemStack quickMoveStack(Player player, int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }
}
