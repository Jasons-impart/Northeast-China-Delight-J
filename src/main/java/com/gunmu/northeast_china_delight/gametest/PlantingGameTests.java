package com.gunmu.northeast_china_delight.gametest;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.block.crop.GinsengCropBlock;
import com.gunmu.northeast_china_delight.common.block.crop.HazelnutBushBlock;
import com.gunmu.northeast_china_delight.common.event.ModGameplayEvents;
import com.gunmu.northeast_china_delight.common.registry.ModBlockTags;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.function.Supplier;

/** 榛子丛替换雪层并以自身模型显示积雪，脚下的草方块应保留。 */
@GameTestHolder(NortheastChinaDelight.MODID)
@PrefixGameTestTemplate(false)
public final class PlantingGameTests {
    private static final List<Supplier<Block>> FARMLAND_CROPS = List.of(
            ModBlocks.SOYBEAN_CROP,
            ModBlocks.EGGPLANT_CROP,
            ModBlocks.GREEN_PEPPER_CROP,
            ModBlocks.CORN_CROP,
            ModBlocks.GREEN_BEANS_CROP,
            ModBlocks.BUCKWHEAT_CROP,
            ModBlocks.NAPA_CABBAGE_CROP,
            ModBlocks.SNOW_MUSTARD_CROP,
            ModBlocks.CUCUMBER_CROP,
            ModBlocks.SWEET_POTATO_CROP,
            ModBlocks.RED_CHILI_CROP,
            ModBlocks.PEANUT_CROP,
            ModBlocks.RED_BEAN_CROP,
            ModBlocks.GREEN_ONION_CROP,
            ModBlocks.GREEN_RADISH_CROP,
            ModBlocks.BELLFLOWER_CROP,
            ModBlocks.GINSENG_CROP
    );

    private PlantingGameTests() {
    }

    @GameTest(template = "empty")
    public static void modCropsMaintainFarmlandByVanillaTag(GameTestHelper helper) {
        for (Supplier<Block> crop : FARMLAND_CROPS) {
            BlockState state = crop.get().defaultBlockState();
            helper.assertTrue(state.is(BlockTags.MAINTAINS_FARMLAND),
                    state.getBlock().getName().getString() + " 应加入 #minecraft:maintains_farmland");
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void hazelnutGrowsInsideTheSnowLayer(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos ground = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos snowPos = ground.above();

        level.setBlockAndUpdate(ground, Blocks.GRASS_BLOCK.defaultBlockState());
        level.setBlockAndUpdate(snowPos, Blocks.SNOW.defaultBlockState());

        Player player = mockPlayer(helper, GameType.SURVIVAL);
        placeOn(level, player, ModItems.HAZELNUT.get(), snowPos);

        helper.assertTrue(level.getBlockState(ground).is(Blocks.GRASS_BLOCK),
                "榛子丛下面那格应该还是草方块");
        helper.assertTrue(level.getBlockState(snowPos).is(ModBlocks.HAZELNUT_BUSH.get()),
                "榛子丛应该和雪片占同一格");
        helper.assertTrue(level.getBlockState(snowPos).getValue(HazelnutBushBlock.SNOWY),
                "这样种出来的榛子丛应该是覆雪形态（自带雪面）");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void hazelnutOnBareSoilIsNotSnowy(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos ground = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos plant = ground.above();
        level.setBlockAndUpdate(ground, Blocks.GRASS_BLOCK.defaultBlockState());
        Player player = mockPlayer(helper, GameType.SURVIVAL);
        placeOn(level, player, ModItems.HAZELNUT.get(), plant);
        helper.assertTrue(level.getBlockState(plant).is(ModBlocks.HAZELNUT_BUSH.get()),
                "榛子丛应该能种在裸土上");
        helper.assertFalse(level.getBlockState(plant).getValue(HazelnutBushBlock.SNOWY),
                "裸土上的榛子丛不应该覆雪");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void ginsengOnBareSoilIsNotSnowy(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setBiome(helper, "minecraft:snowy_taiga");
        BlockPos ground = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos plant = ground.above();
        level.setBlockAndUpdate(ground, Blocks.GRASS_BLOCK.defaultBlockState());
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                if (Math.abs(dx) > 1 || Math.abs(dz) > 1) {
                    level.setBlockAndUpdate(ground.offset(dx, 0, dz), Blocks.SNOW.defaultBlockState());
                }
            }
        }
        for (int y = 2; y <= 6; y++) {
            level.setBlockAndUpdate(plant.above(y), Blocks.OAK_LEAVES.defaultBlockState());
        }
        level.setBlockAndUpdate(ground.offset(4, 0, 0), Blocks.SNOW.defaultBlockState());
        Player player = mockPlayer(helper, GameType.SURVIVAL);
        placeOn(level, player, ModItems.GINSENG_SEEDS.get(), plant);
        helper.assertTrue(level.getBlockState(plant).is(ModBlocks.GINSENG_CROP.get()),
                "人参放下的瞬间就没有留下，当前=" + level.getBlockState(plant)
                        + "，下方=" + level.getBlockState(plant.below())
                        + "，下方在可种植标签=" + level.getBlockState(plant.below()).is(ModBlockTags.GINSENG_PLANTABLE_ON)
                        + "，群系温度=" + level.getBiome(plant).value().getBaseTemperature()
                        + "，能否存活=" + ModBlocks.GINSENG_CROP.get().defaultBlockState()
                        .canSurvive(level, plant));
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(level.getBlockState(plant).is(ModBlocks.GINSENG_CROP.get()),
                    "人参应该能种下并在方块更新后继续存活");
            helper.assertFalse(level.getBlockState(plant).getValue(GinsengCropBlock.SNOWY),
                    "裸土上的人参不应该覆雪");
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void ginsengInSnowLayerSurvives(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setBiome(helper, "minecraft:snowy_taiga");
        BlockPos ground = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos plant = ground.above();
        level.setBlockAndUpdate(ground, Blocks.GRASS_BLOCK.defaultBlockState());
        level.setBlockAndUpdate(plant, Blocks.SNOW.defaultBlockState());
        addGinsengShade(level, plant);
        Player player = mockPlayer(helper, GameType.SURVIVAL);
        placeOn(level, player, ModItems.GINSENG_SEEDS.get(), plant);
        helper.assertTrue(level.getBlockState(plant).is(ModBlocks.GINSENG_CROP.get())
                        && level.getBlockState(plant).getValue(GinsengCropBlock.SNOWY),
                "参籽应该能把一层雪替换成覆雪人参");
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(level.getBlockState(plant).is(ModBlocks.GINSENG_CROP.get()),
                    "雪层上的人参在方块更新后应该继续存活");
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void ginsengOnSnowBlockSurvives(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setBiome(helper, "minecraft:snowy_taiga");
        BlockPos ground = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos snow = ground.above();
        BlockPos plant = snow.above();
        level.setBlockAndUpdate(ground, Blocks.GRASS_BLOCK.defaultBlockState());
        level.setBlockAndUpdate(snow, Blocks.SNOW_BLOCK.defaultBlockState());
        addGinsengShade(level, plant);
        Player player = mockPlayer(helper, GameType.SURVIVAL);
        placeOn(level, player, ModItems.GINSENG_SEEDS.get(), plant);
        helper.assertTrue(level.getBlockState(plant).is(ModBlocks.GINSENG_CROP.get())
                        && level.getBlockState(plant).getValue(GinsengCropBlock.SNOWY),
                "参籽应该能种在雪块上并显示覆雪形态");
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(level.getBlockState(plant).is(ModBlocks.GINSENG_CROP.get()),
                    "雪块上的人参在方块更新后应该继续存活");
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void ginsengWithoutSnowDoesNotPlant(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setBiome(helper, "minecraft:snowy_taiga");
        BlockPos ground = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos plant = ground.above();
        level.setBlockAndUpdate(ground, Blocks.GRASS_BLOCK.defaultBlockState());
        addGinsengShade(level, plant);
        Player player = mockPlayer(helper, GameType.SURVIVAL);
        placeOn(level, player, ModItems.GINSENG_SEEDS.get(), plant);
        helper.assertFalse(level.getBlockState(plant).is(ModBlocks.GINSENG_CROP.get()),
                "附近没有雪时不应种下参籽");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void bellflowerSeedsPlantOnFarmland(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos ground = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos plant = ground.above();
        level.setBlockAndUpdate(ground, Blocks.FARMLAND.defaultBlockState());
        Player player = mockPlayer(helper, GameType.SURVIVAL);
        placeOn(level, player, ModItems.BELLFLOWER_SEEDS.get(), ground);
        helper.assertTrue(level.getBlockState(plant).is(ModBlocks.BELLFLOWER_CROP.get()),
                "桔梗种子应该能种在耕地上");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void bellflowerSeedsRejectPlainDirt(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos ground = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos plant = ground.above();
        level.setBlockAndUpdate(ground, Blocks.DIRT.defaultBlockState());
        Player player = mockPlayer(helper, GameType.SURVIVAL);
        placeOn(level, player, ModItems.BELLFLOWER_SEEDS.get(), ground);
        helper.assertFalse(level.getBlockState(plant).is(ModBlocks.BELLFLOWER_CROP.get()),
                "桔梗种子不应绕过耕地直接种在泥土上；野生植株由世界生成放置");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void ginsengPlantsWithoutShade(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setBiome(helper, "minecraft:snowy_taiga");
        BlockPos ground = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos plant = ground.above();
        level.setBlockAndUpdate(ground, Blocks.GRASS_BLOCK.defaultBlockState());
        level.setBlockAndUpdate(plant, Blocks.SNOW.defaultBlockState());
        Player player = mockPlayer(helper, GameType.SURVIVAL);
        placeOn(level, player, ModItems.GINSENG_SEEDS.get(), plant);
        helper.assertTrue(level.getBlockState(plant).is(ModBlocks.GINSENG_CROP.get()),
                "头顶没有树叶也应该能种下参籽");
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(level.getBlockState(plant).is(ModBlocks.GINSENG_CROP.get()),
                    "没有树荫的人参在方块更新后应该继续存活");
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void ginsengHarvestRequiresSuccessfulBreak(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        setBiome(helper, "minecraft:snowy_taiga");
        Player player = helper.makeMockSurvivalPlayer();
        BlockPos ground = helper.absolutePos(new BlockPos(1, 1, 1));
        BlockPos protectedGround = ground.east();
        BlockState soil = Blocks.GRASS_BLOCK.defaultBlockState();
        BlockState mature = ModBlocks.GINSENG_CROP.get().defaultBlockState()
                .setValue(GinsengCropBlock.AGE, GinsengCropBlock.MAX_AGE);
        for (BlockPos pos : List.of(ground, protectedGround)) {
            level.setBlockAndUpdate(pos, soil);
            level.setBlockAndUpdate(pos.above(), mature);
            var event = new BlockEvent.BreakEvent(level, pos, soil, player);
            ModGameplayEvents.onGinsengSoilBreak(event);
            helper.assertTrue(level.getBlockState(pos.above()).is(mature.getBlock()), "破坏生效前不能提前收获");
            if (pos.equals(protectedGround)) {
                event.setCanceled(true);
            } else {
                level.removeBlock(pos, false);
            }
        }
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(level.getBlockState(protectedGround.above()).is(mature.getBlock()),
                    "取消刨土后应保留人参");
            helper.assertTrue(level.isEmptyBlock(ground.above()), "刨掉土后应收获成熟人参");
            helper.assertItemEntityCountIs(ModItems.GINSENG.get(), new BlockPos(1, 2, 1), 2.0, 1);
            helper.succeed();
        });
    }

    private static Player mockPlayer(GameTestHelper helper, GameType gameType) {
        return gameType == GameType.CREATIVE ? helper.makeMockPlayer() : helper.makeMockSurvivalPlayer();
    }

    private static void placeOn(ServerLevel level, Player player, Item item, BlockPos clickedPos) {
        ItemStack stack = new ItemStack(item);
        BlockHitResult hit = new BlockHitResult(
                Vec3.atCenterOf(clickedPos).add(0.0, 0.5, 0.0), Direction.UP, clickedPos, false);
        BlockPlaceContext context = new BlockPlaceContext(level, player, InteractionHand.MAIN_HAND, stack, hit);
        if (item instanceof BlockItem blockItem) {
            blockItem.place(context);
        }
    }

    private static void addGinsengShade(ServerLevel level, BlockPos plant) {
        for (int y = 2; y <= 6; y++) {
            level.setBlockAndUpdate(plant.above(y), Blocks.OAK_LEAVES.defaultBlockState());
        }
    }

    private static void setBiome(GameTestHelper helper, String biome) {
        BlockPos center = helper.absolutePos(new BlockPos(1, 1, 1));
        // fillbiome 会把坐标量化到 4 格；边界必须跨过至少一个 quart，才能覆盖中心。
        BlockPos min = center.offset(-4, -4, -4);
        BlockPos max = center.offset(4, 12, 4);
        String command = "fillbiome %d %d %d %d %d %d %s".formatted(
                min.getX(), min.getY(), min.getZ(), max.getX(), max.getY(), max.getZ(), biome);
        helper.getLevel().getServer().getCommands().performPrefixedCommand(
                helper.getLevel().getServer().createCommandSourceStack().withLevel(helper.getLevel()), command);
        helper.assertTrue(helper.getLevel().getBiome(center)
                        .value().getBaseTemperature() < 0.15F,
                "测试群系应该已经切成寒冷群系");
    }
}
