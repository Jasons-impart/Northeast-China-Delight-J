package com.gunmu.northeast_china_delight.gametest;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.block.base.AbstractQuadBlock;
import com.gunmu.northeast_china_delight.common.block.base.AbstractQuadBlock.Part;
import com.gunmu.northeast_china_delight.common.block.station.BigStoveBlock;
import com.gunmu.northeast_china_delight.common.blockentity.BigPotBlockEntity;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@GameTestHolder(NortheastChinaDelight.MODID)
@PrefixGameTestTemplate(false)
public final class QuadBlockGameTests {
    @GameTest(template = "empty")
    public static void survivalBreaksAnyPart(GameTestHelper h) {
        breakWithPlayer(h, GameType.SURVIVAL);
    }

    @GameTest(template = "empty")
    public static void creativeClearsAnyPartWithoutDrops(GameTestHelper h) {
        breakWithPlayer(h, GameType.CREATIVE);
    }

    private static void breakWithPlayer(GameTestHelper h, GameType mode) {
        var level = h.getLevel();
        var root = h.absolutePos(new BlockPos(1, 2, 1));
        var player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "quad-test"));
        player.setPos(root.west().getCenter());
        player.gameMode.changeGameModeForPlayer(mode);
        for (Block block : List.of(ModBlocks.BIG_STOVE.get(), ModBlocks.FLORAL_DOUBLE_BED.get())) {
            for (var part : Part.values()) {
                place(h, root, block);
                Map<Item, Integer> expected = Map.of(block.asItem(), 1);
                if (block instanceof BigStoveBlock) {
                    var pot = (BigPotBlockEntity) level.getBlockEntity(root);
                    var inventory = pot.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(AssertionError::new);
                    h.assertTrue(inventory.insertItem(0, new ItemStack(Items.CARROT), false).isEmpty(), "Insert");
                    player.setShiftKeyDown(true);
                    player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                    h.assertTrue(pot.interactInWorld(player, InteractionHand.MAIN_HAND), "Close lid");
                    player.setShiftKeyDown(false);
                    expected = Map.of(block.asItem(), 1, ModItems.BIG_IRON_POT.get(), 1, Items.CARROT, 1);
                }
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_PICKAXE));
                var pos = root.offset(part.getOffset(Direction.NORTH));
                h.assertTrue(player.gameMode.destroyBlock(pos), "Break failed " + part);
                checkRemoval(h, root, mode == GameType.CREATIVE ? Map.of() : expected, block + " " + part);
            }
        }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void onlyControllerHasLoot(GameTestHelper h) {
        var level = h.getLevel();
        var root = h.absolutePos(new BlockPos(1, 2, 1));
        for (Block block : List.of(ModBlocks.BIG_STOVE.get(), ModBlocks.FLORAL_DOUBLE_BED.get())) {
            place(h, root, block);
            for (var part : Part.values()) {
                var pos = root.offset(part.getOffset(Direction.NORTH));
                var state = level.getBlockState(pos);
                var drops = Block.getDrops(state, level, pos, level.getBlockEntity(pos));
                boolean single = drops.size() == 1 && drops.get(0).is(block.asItem()) && drops.get(0).getCount() == 1;
                h.assertTrue(part == Part.NW ? single : drops.isEmpty(), block + " loot " + part + " " + drops);
            }
            level.destroyBlock(root.east(), false);
            Map<Item, Integer> contents = block instanceof BigStoveBlock
                    ? Map.of(ModItems.BIG_IRON_POT.get(), 1) : Map.of();
            checkRemoval(h, root, contents, "No block loot " + block);
        }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void stoveRespectsHarvestTool(GameTestHelper h) {
        var root = h.absolutePos(new BlockPos(1, 2, 1));
        var stove = ModBlocks.BIG_STOVE.get();
        var player = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), "quad-tools"));
        player.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        place(h, root, stove);
        player.gameMode.destroyBlock(root.east());
        checkRemoval(h, root, Map.of(ModItems.BIG_IRON_POT.get(), 1), "Bare hand");
        place(h, root, stove);
        var tool = new ItemStack(Items.DIAMOND_PICKAXE);
        tool.setDamageValue(tool.getMaxDamage() - 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        player.gameMode.destroyBlock(root.east());
        h.assertTrue(tool.isEmpty(), "Pickaxe should have broken");
        checkRemoval(h, root, Map.of(stove.asItem(), 1, ModItems.BIG_IRON_POT.get(), 1), "Last durability");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void explosionAndChainBreakOnlyDropOnce(GameTestHelper h) {
        var level = h.getLevel();
        var root = h.absolutePos(new BlockPos(1, 2, 1));
        var cells = List.of(root.south().east(), root.south(), root.east(), root);
        for (Block block : List.of(ModBlocks.BIG_STOVE.get(), ModBlocks.FLORAL_DOUBLE_BED.get())) {
            var expected = block instanceof BigStoveBlock
                    ? Map.of(block.asItem(), 1, ModItems.BIG_IRON_POT.get(), 1) : Map.of(block.asItem(), 1);
            place(h, root, block);
            for (var pos : cells) {
                level.destroyBlock(pos, true);
            }
            checkRemoval(h, root, expected, "Chain " + block);
            for (var targets : List.of(cells, List.of(root.east()), List.of(root))) {
                place(h, root, block);
                new Explosion(level, null, root.getX(), root.getY(), root.getZ(), 4, targets).finalizeExplosion(false);
                checkRemoval(h, root, expected, "Explosion " + block + " " + targets);
            }
        }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void doubleBedBlocksPistons(GameTestHelper h) {
        var bed = ModBlocks.FLORAL_DOUBLE_BED.get().defaultBlockState();
        for (var part : Part.values()) {
            var state = bed.setValue(AbstractQuadBlock.PART, part);
            h.assertTrue(state.getPistonPushReaction() == PushReaction.BLOCK, "Movable bed " + part);
        }
        h.succeed();
    }

    private static void place(GameTestHelper h, BlockPos root, Block block) {
        var state = block.defaultBlockState();
        if (block instanceof BigStoveBlock) {
            state = state.setValue(BigStoveBlock.POT, BigStoveBlock.Pot.POT);
        }
        h.getLevel().setBlockAndUpdate(root, state);
        block.setPlacedBy(h.getLevel(), root, state, null, ItemStack.EMPTY);
    }

    private static void checkRemoval(GameTestHelper h, BlockPos root, Map<Item, Integer> expected, String context) {
        var level = h.getLevel();
        for (var part : Part.values()) {
            var pos = root.offset(part.getOffset(Direction.NORTH));
            h.assertTrue(level.isEmptyBlock(pos) && level.getBlockEntity(pos) == null, context + " orphan " + part);
        }
        Map<Item, Integer> actual = new HashMap<>();
        var area = new AABB(root).expandTowards(1, 0, 1).inflate(0.5);
        for (var entity : level.getEntitiesOfClass(ItemEntity.class, area)) {
            var stack = entity.getItem();
            actual.merge(stack.getItem(), stack.getCount(), Integer::sum);
            entity.discard();
        }
        h.assertTrue(actual.equals(expected), context + " expected " + expected + ", got " + actual);
    }
}
