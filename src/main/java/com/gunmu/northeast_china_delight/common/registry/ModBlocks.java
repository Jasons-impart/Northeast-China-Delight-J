package com.gunmu.northeast_china_delight.common.registry;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.block.bed.FloralDoubleBedBlock;
import com.gunmu.northeast_china_delight.common.block.bed.FoldedQuiltBlock;
import com.gunmu.northeast_china_delight.common.block.bed.SleepingPillowBlock;
import com.gunmu.northeast_china_delight.common.block.crop.BellflowerCropBlock;
import com.gunmu.northeast_china_delight.common.block.crop.CornCropBlock;
import com.gunmu.northeast_china_delight.common.block.crop.CornStalkBlock;
import com.gunmu.northeast_china_delight.common.block.crop.DdCabbageCropBlock;
import com.gunmu.northeast_china_delight.common.block.crop.DdCropBlock;
import com.gunmu.northeast_china_delight.common.block.crop.DdSmallCropBlock;
import com.gunmu.northeast_china_delight.common.block.crop.GinsengCropBlock;
import com.gunmu.northeast_china_delight.common.block.crop.HazelMushroomBlock;
import com.gunmu.northeast_china_delight.common.block.crop.HazelMushroomColonyBlock;
import com.gunmu.northeast_china_delight.common.block.crop.HazelnutBushBlock;
import com.gunmu.northeast_china_delight.common.block.crop.WildWoodEarBlock;
import com.gunmu.northeast_china_delight.common.block.crop.WoodEarCropBlock;
import com.gunmu.northeast_china_delight.common.block.decor.DoorCurtainBlock;
import com.gunmu.northeast_china_delight.common.block.decor.FenceScreenBlock;
import com.gunmu.northeast_china_delight.common.block.decor.GinghamTableclothBlock;
import com.gunmu.northeast_china_delight.common.block.decor.LatticeWindowBlock;
import com.gunmu.northeast_china_delight.common.block.decor.NeDoorBlock;
import com.gunmu.northeast_china_delight.common.block.decor.PaperLatticeWindowBlock;
import com.gunmu.northeast_china_delight.common.block.decor.ScreenGateBlock;
import com.gunmu.northeast_china_delight.common.block.decor.StoolBlock;
import com.gunmu.northeast_china_delight.common.block.decor.WallDecorBlock;
import com.gunmu.northeast_china_delight.common.block.feast.DdFeastBlock;
import com.gunmu.northeast_china_delight.common.block.feast.DishBlock;
import com.gunmu.northeast_china_delight.common.block.feast.SkewerBlock;
import com.gunmu.northeast_china_delight.common.block.station.BasinBlock;
import com.gunmu.northeast_china_delight.common.block.station.BasinStandBlock;
import com.gunmu.northeast_china_delight.common.block.station.BigStoveBlock;
import com.gunmu.northeast_china_delight.common.block.station.GrillStoveBlock;
import com.gunmu.northeast_china_delight.common.block.station.HandPumpBlock;
import com.gunmu.northeast_china_delight.common.block.station.VatBlock;
import com.gunmu.northeast_china_delight.common.block.station.WoodenMortarBlock;
import com.gunmu.northeast_china_delight.common.block.storage.AnimalOilBlock;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, NortheastChinaDelight.MODID);

    public static final List<String> CRATE_IDS = StorageBlockIds.CRATE_IDS;
    public static final List<String> SACK_IDS = StorageBlockIds.SACK_IDS;

    /** 盆类方块的静态初始化依赖此音效，须先声明。 */
    public static final SoundType BASIN_SOUND = new SoundType(1.0F, 1.0F, SoundEvents.LANTERN_BREAK,
            SoundEvents.WOOD_STEP, SoundEvents.WOOD_PLACE, SoundEvents.WOOD_HIT, SoundEvents.WOOD_FALL);

    public static final Map<String, Supplier<Block>> CRATES = storageBlocks(CRATE_IDS, SoundType.WOOD);
    public static final Map<String, Supplier<Block>> SACKS = storageBlocks(SACK_IDS, SoundType.WOOL);

    // 延迟获取种子，避免 ModItems 与 ModBlocks 循环初始化。
    public static final Supplier<Block> SOYBEAN_CROP =
            crop("soybean", () -> ModItems.SOYBEAN.get());
    public static final Supplier<Block> EGGPLANT_CROP =
            fruitCrop("eggplant", () -> ModItems.EGGPLANT_SEEDS.get(), () -> ModItems.EGGPLANT.get());
    public static final Supplier<Block> GREEN_PEPPER_CROP =
            fruitCrop("green_pepper", () -> ModItems.GREEN_PEPPER_SEEDS.get(), () -> ModItems.GREEN_PEPPER.get());
    public static final Supplier<Block> CORN_CROP = block(
            "corn_crop",
            properties -> new CornCropBlock(properties, () -> ModItems.CORN_SEEDS.get()),
            cropProperties()
    );
    public static final Supplier<Block> CORN_STALK = block(
            "corn_stalk",
            CornStalkBlock::new,
            plantProperties()
    );
    public static final Supplier<Block> GREEN_BEANS_CROP =
            fruitCrop("green_beans", () -> ModItems.GREEN_BEANS_SEEDS.get(), () -> ModItems.GREEN_BEANS.get());
    public static final Supplier<Block> BUCKWHEAT_CROP =
            crop("buckwheat", () -> ModItems.BUCKWHEAT.get());
    public static final Supplier<Block> NAPA_CABBAGE_CROP =
            cabbageCrop("napa_cabbage", () -> ModItems.NAPA_CABBAGE_SEEDS.get());
    public static final Supplier<Block> SNOW_MUSTARD_CROP =
            cabbageCrop("snow_mustard", () -> ModItems.SNOW_MUSTARD_SEEDS.get());
    public static final Supplier<Block> CUCUMBER_CROP =
            fruitCrop("cucumber", () -> ModItems.CUCUMBER_SEEDS.get(), () -> ModItems.CUCUMBER.get());
    public static final Supplier<Block> SWEET_POTATO_CROP =
            crop("sweet_potato", () -> ModItems.SWEET_POTATO.get());
    public static final Supplier<Block> RED_CHILI_CROP =
            fruitCrop("red_chili", () -> ModItems.RED_CHILI_SEEDS.get(), () -> ModItems.RED_CHILI.get());
    public static final Supplier<Block> PEANUT_CROP =
            crop("peanut", () -> ModItems.PEANUT.get());
    public static final Supplier<Block> RED_BEAN_CROP =
            crop("red_bean", () -> ModItems.RED_BEAN.get());
    public static final Supplier<Block> GREEN_ONION_CROP =
            smallCrop("green_onion", () -> ModItems.GREEN_ONION_SEEDS.get());
    public static final Supplier<Block> GREEN_RADISH_CROP =
            crop("green_radish", () -> ModItems.GREEN_RADISH_SEEDS.get());
    public static final Supplier<Block> BELLFLOWER_CROP = block(
            "bellflower_crop",
            properties -> new BellflowerCropBlock(properties, () -> ModItems.BELLFLOWER_SEEDS.get()),
            cropProperties()
    );

    public static final Supplier<Block> HAZELNUT_BUSH = block(
            "hazelnut_bush",
            HazelnutBushBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .randomTicks()
                    .noCollission()
                    .instabreak()
                    .sound(SoundType.SWEET_BERRY_BUSH)
                    .pushReaction(PushReaction.DESTROY)
    );

    public static final Supplier<Block> HAZEL_MUSHROOM = block(
            "hazel_mushroom",
            HazelMushroomBlock::new,
            mushroomProperties()
    );

    public static final Supplier<Block> HAZEL_MUSHROOM_COLONY = block(
            "hazel_mushroom_colony",
            HazelMushroomColonyBlock::new,
            mushroomProperties()
    );

    public static final Supplier<Block> WOOD_EAR_CROP = block(
            "wood_ear_crop",
            WoodEarCropBlock::new,
            woodEarProperties().randomTicks()
    );

    public static final Supplier<Block> WILD_WOOD_EAR = block(
            "wild_wood_ear",
            WildWoodEarBlock::new,
            woodEarProperties()
    );

    public static final Supplier<Block> GINSENG_CROP = block(
            "ginseng_crop",
            GinsengCropBlock::new,
            plantProperties().randomTicks()
    );

    public static final Supplier<SkewerBlock> CORN_SKEWER = block(
            "corn_skewer",
            properties -> new SkewerBlock(properties, () -> ModItems.CORN.get()),
            skewerProperties()
    );
    public static final Supplier<SkewerBlock> CHILI_SKEWER = block(
            "chili_skewer",
            properties -> new SkewerBlock(properties, () -> ModItems.RED_CHILI.get()),
            skewerProperties()
    );

    public static final Supplier<Block> UNFIRED_VAT_BLANK = block(
            "unfired_vat_blank",
            Block::new,
            BlockBehaviour.Properties.of().strength(3.5f)
    );

    public static final Supplier<Block> VAT = block(
            "vat",
            VatBlock::new,
            BlockBehaviour.Properties.of().strength(3.5f)
    );

    public static final Supplier<Block> CREATIVE_VAT = block(
            "creative_vat",
            VatBlock::new,
            BlockBehaviour.Properties.of().strength(3.5f)
    );

    public static final Supplier<Block> GRILL_STOVE = block(
            "grill_stove", GrillStoveBlock::new,
            BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.METAL)
                    .lightLevel(state -> 13));

    public static final Supplier<Block> WOODEN_MORTAR = block(
            "wooden_mortar",
            WoodenMortarBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
    );

    public static final Supplier<Block> ANIMAL_OIL_BLOCK = block(
            "animal_oil_block",
            AnimalOilBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .speedFactor(0.4F)
                    .jumpFactor(0.5F)
                    .noOcclusion()
                    .sound(SoundType.HONEY_BLOCK)
    );

    public static final Supplier<Block> BLUE_BRICKS = block("blue_bricks", Block::new, blueBrickProperties());
    public static final Supplier<StairBlock> BLUE_BRICK_STAIRS = block(
            "blue_brick_stairs",
            properties -> new StairBlock(() -> BLUE_BRICKS.get().defaultBlockState(), properties),
            blueBrickProperties()
    );
    public static final Supplier<SlabBlock> BLUE_BRICK_SLAB =
            block("blue_brick_slab", SlabBlock::new, blueBrickProperties());
    public static final Supplier<WallBlock> BLUE_BRICK_WALL =
            block("blue_brick_wall", WallBlock::new, blueBrickProperties().forceSolidOn());

    public static final Supplier<Block> PAPER_LATTICE_WINDOW =
            block("paper_lattice_window", PaperLatticeWindowBlock::new, windowProperties(SoundType.WOOD));
    public static final Supplier<Block> GLASS_LATTICE_WINDOW =
            block("glass_lattice_window", LatticeWindowBlock::new, windowProperties(SoundType.GLASS));

    public static final Supplier<Block> SORGHUM_STALK_FENCE = block(
            "sorghum_stalk_fence",
            FenceScreenBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(1.0F)
                    .sound(SoundType.BAMBOO)
                    .noOcclusion()
                    .ignitedByLava()
    );
    public static final Supplier<Block> BOARD_FENCE = block(
            "board_fence",
            FenceScreenBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .ignitedByLava()
    );

    public static final Supplier<Block> PLAIN_DOOR_CURTAIN =
            block("plain_door_curtain", DoorCurtainBlock::new, curtainProperties(MapColor.WOOL));
    public static final Supplier<Block> COTTON_DOOR_CURTAIN =
            block("cotton_door_curtain", DoorCurtainBlock::new, curtainProperties(MapColor.COLOR_BLUE));
    public static final Supplier<Block> FLORAL_DOOR_CURTAIN =
            block("floral_door_curtain", DoorCurtainBlock::new, curtainProperties(MapColor.COLOR_RED));
    public static final Supplier<Block> ARMY_GREEN_DOOR_CURTAIN =
            block("army_green_door_curtain", DoorCurtainBlock::new, curtainProperties(MapColor.COLOR_GREEN));

    public static final Map<DyeColor, Supplier<Block>> GINGHAM_TABLECLOTHS = ginghamTablecloths();

    /** 斜屋顶沿用同色平屋顶的基础方块行为。 */
    public static final Supplier<SlabBlock> RED_STEEL_ROOF_SLAB =
            block("red_steel_roof_slab", SlabBlock::new, steelRoofSlabProperties(MapColor.COLOR_RED));
    public static final Supplier<StairBlock> RED_STEEL_ROOF_STAIRS =
            stairs("red_steel_roof_stairs", RED_STEEL_ROOF_SLAB, steelRoofProperties(MapColor.COLOR_RED));
    public static final Supplier<SlabBlock> BLUE_STEEL_ROOF_SLAB =
            block("blue_steel_roof_slab", SlabBlock::new, steelRoofSlabProperties(MapColor.COLOR_BLUE));
    public static final Supplier<StairBlock> BLUE_STEEL_ROOF_STAIRS =
            stairs("blue_steel_roof_stairs", BLUE_STEEL_ROOF_SLAB, steelRoofProperties(MapColor.COLOR_BLUE));
    public static final Supplier<SlabBlock> GREEN_STEEL_ROOF_SLAB =
            block("green_steel_roof_slab", SlabBlock::new, steelRoofSlabProperties(MapColor.COLOR_GREEN));
    public static final Supplier<StairBlock> GREEN_STEEL_ROOF_STAIRS =
            stairs("green_steel_roof_stairs", GREEN_STEEL_ROOF_SLAB, steelRoofProperties(MapColor.COLOR_GREEN));

    public static final Supplier<Block> WHITE_TILES = block("white_tiles", Block::new, tileProperties(MapColor.SNOW));
    public static final Supplier<Block> BLUE_TILES =
            block("blue_tiles", Block::new, tileProperties(MapColor.COLOR_BLUE));

    public static final Supplier<Block> RED_IRON_GATE = block(
            "red_iron_gate",
            properties -> new NeDoorBlock(properties, BlockSetType.IRON, true),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F)
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY)
    );
    public static final Supplier<Block> KOREAN_PAPER_DOOR = block(
            "korean_paper_door",
            properties -> new NeDoorBlock(properties, BlockSetType.BIRCH, false),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(3.0F)
                    .noOcclusion()
                    .ignitedByLava()
                    .pushReaction(PushReaction.DESTROY)
    );

    public static final Supplier<FloralDoubleBedBlock> FLORAL_DOUBLE_BED = block(
            "floral_double_bed", FloralDoubleBedBlock::new,
            beddingProperties(MapColor.COLOR_RED).pushReaction(PushReaction.BLOCK));

    public static final Supplier<Block> FOLDED_QUILT = block(
            "folded_quilt",
            FoldedQuiltBlock::new,
            beddingProperties(MapColor.COLOR_RED)
    );
    public static final Supplier<Block> PILLOW = block(
            "pillow",
            SleepingPillowBlock::new,
            beddingProperties(MapColor.WOOL)
    );

    public static final Supplier<Block> SMALL_STOOL = block(
            "small_stool",
            StoolBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(1.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .ignitedByLava()
    );

    public static final Supplier<Block> HAND_PUMP = block(
            "hand_pump",
            HandPumpBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GREEN)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 6.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .forceSolidOn()
    );

    public static final Supplier<Block> RED_LANTERN = block(
            "red_lantern",
            properties -> new DishBlock(properties, Block.box(2, 0, 2, 14, 16, 14)),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(0.5F)
                    .sound(SoundType.WOOL)
                    .lightLevel(state -> 15)
                    .noOcclusion()
                    .pushReaction(PushReaction.DESTROY)
    );

    public static final Supplier<Block> SORGHUM_STALK_GATE = block(
            "sorghum_stalk_gate",
            properties -> new ScreenGateBlock(properties, WoodType.BAMBOO),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .forceSolidOn()
                    .strength(1.0F)
                    .sound(SoundType.BAMBOO)
                    .noOcclusion()
                    .ignitedByLava()
    );
    public static final Supplier<Block> BOARD_FENCE_GATE = block(
            "board_fence_gate",
            properties -> new ScreenGateBlock(properties, WoodType.OAK),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .forceSolidOn()
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .ignitedByLava()
    );

    public static final Supplier<Block> BIG_STOVE = block(
            "big_stove",
            BigStoveBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .instrument(NoteBlockInstrument.BASEDRUM)
                    .requiresCorrectToolForDrops()
                    .strength(2.0F, 6.0F)
                    .lightLevel(state -> 15)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)
    );

    public static final Supplier<Block> KANG_WALL_FLOWER = kangWall("kang_wall_flower", MapColor.COLOR_CYAN);
    public static final Supplier<Block> KANG_WALL_LANDSCAPE = kangWall("kang_wall_landscape", MapColor.SAND);
    public static final Supplier<Block> KANG_WALL_FRET = kangWall("kang_wall_fret", MapColor.SAND);

    public static final Supplier<Block> RADIATOR = block(
            "radiator",
            properties -> new WallDecorBlock(properties, 1, 0, 11, 16, 14, 15),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .requiresCorrectToolForDrops()
                    .strength(2.0F, 6.0F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .forceSolidOn()
    );

    public static final Supplier<Block> BASIN_STAND = block(
            "basin_stand",
            BasinStandBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(1.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .ignitedByLava()
    );

    public static final Supplier<Block> LARGE_BASIN =
            block("large_basin", properties -> new BasinBlock(properties, false), basinProperties());

    public static final Supplier<Block> WATER_BASIN =
            block("water_basin", properties -> new BasinBlock(properties, true), basinProperties());

    public static final Supplier<Block> DA_FENG_SHOU_POT =
            feastBlock("harvest_stew", () -> ModItems.DA_FENG_SHOU_BOWL.get());
    public static final Supplier<Block> DI_GUO_JI_POT =
            feastBlock("ground_pot_chicken", () -> ModItems.DI_GUO_JI_BOWL.get());
    public static final Supplier<Block> DI_GUO_PAI_GU_POT =
            feastBlock("ground_pot_ribs", () -> ModItems.DI_GUO_PAI_GU_BOWL.get());
    public static final Supplier<Block> SHA_ZHU_CAI_POT =
            feastBlock("slaughter_feast", () -> ModItems.SHA_ZHU_CAI_BOWL.get());
    public static final Supplier<Block> ZHU_ROU_DUN_FEN_TIAO_POT =
            feastBlock("pork_vermicelli_stew", () -> ModItems.ZHU_ROU_DUN_FEN_TIAO_BOWL.get());
    public static final Supplier<Block> SUAN_CAI_DUN_GU_TOU_POT =
            feastBlock("sauerkraut_bone_stew", () -> ModItems.SUAN_CAI_DUN_GU_TOU_BOWL.get());
    public static final Supplier<Block> XIAO_JI_DUN_MO_GU_POT =
            feastBlock("chicken_mushroom_stew", () -> ModItems.XIAO_JI_DUN_MO_GU_BOWL.get());
    public static final Supplier<Block> SUAN_CAI_HAI_XIAN_GUO_POT =
            feastBlock("sauerkraut_seafood_stew", () -> ModItems.SUAN_CAI_HAI_XIAN_GUO_BOWL.get());
    public static final Supplier<Block> DE_MO_LI_DUN_YU_POT =
            feastBlock("demoli_fish_stew", () -> ModItems.DE_MO_LI_DUN_YU_BOWL.get());
    public static final Supplier<Block> PEN_MI_FAN_POT =
            feastBlock("steamed_rice", () -> BuiltInRegistries.ITEM.get(
                    DdIds.of("farmersdelight", "cooked_rice")));

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }

    private static <B extends Block> Supplier<B> block(String name,
            Function<BlockBehaviour.Properties, ? extends B> factory,
            BlockBehaviour.Properties properties) {
        return BLOCKS.register(name, () -> factory.apply(properties));
    }

    private static Map<String, Supplier<Block>> storageBlocks(List<String> ids, SoundType sound) {
        Map<String, Supplier<Block>> map = new LinkedHashMap<>();
        for (String id : ids) {
            map.put(id, block(id, Block::new,
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.WOOD)
                            .strength(1.0F)
                            .sound(sound)));
        }
        return Collections.unmodifiableMap(map);
    }

    private static Map<DyeColor, Supplier<Block>> ginghamTablecloths() {
        Map<DyeColor, Supplier<Block>> map = new LinkedHashMap<>();
        for (DyeColor color : DyeColor.values()) {
            map.put(color, block(color.getName() + "_gingham_tablecloth", GinghamTableclothBlock::new,
                    BlockBehaviour.Properties.of()
                            .mapColor(color)
                            .strength(0.1F)
                            .sound(SoundType.WOOL)
                            .ignitedByLava()));
        }
        return Collections.unmodifiableMap(map);
    }

    /** 低矮的盆会被流水冲掉，须显式设置 forceSolidOn。 */
    private static BlockBehaviour.Properties basinProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(0.5F)
                .sound(BASIN_SOUND)
                .noOcclusion()
                .forceSolidOn();
    }

    /** serving 指每次用碗盛出的物品。 */
    private static Supplier<Block> feastBlock(String name, Supplier<? extends Item> serving) {
        return block(name + "_pot",
                properties -> new DdFeastBlock(properties, () -> serving.get()),
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.WOOD)
                        .strength(0.5F)
                        .sound(BASIN_SOUND)
                        .noOcclusion()
                        .forceSolidOn());
    }

    private static Supplier<Block> crop(String name, Supplier<? extends ItemLike> seed) {
        return block(name + "_crop", properties -> new DdCropBlock(properties, seed), cropProperties());
    }

    private static Supplier<Block> smallCrop(String name, Supplier<? extends ItemLike> seed) {
        return block(name + "_crop",
                properties -> new DdSmallCropBlock(properties, seed), cropProperties());
    }

    private static Supplier<Block> cabbageCrop(String name, Supplier<? extends ItemLike> seed) {
        return block(name + "_crop",
                properties -> new DdCabbageCropBlock(properties, seed), cropProperties());
    }

    private static Supplier<Block> fruitCrop(String name, Supplier<? extends ItemLike> seed,
            Supplier<? extends ItemLike> fruit) {
        return block(name + "_crop",
                properties -> new DdCropBlock(properties, seed, fruit), cropProperties());
    }

    /** 基础方块可能尚未注册，延迟读取其默认状态。 */
    private static Supplier<StairBlock> stairs(String name,
            Supplier<? extends Block> base, BlockBehaviour.Properties properties) {
        return block(name, p -> new StairBlock(() -> base.get().defaultBlockState(), p), properties);
    }

    private static Supplier<Block> kangWall(String name, MapColor color) {
        return block(name,
                properties -> new WallDecorBlock(properties, 0, 0, 15.5, 16, 16, 16),
                BlockBehaviour.Properties.of()
                        .mapColor(color)
                        .strength(0.5F)
                        .sound(SoundType.WOOL)
                        .noCollission()
                        .noOcclusion()
                        .forceSolidOn()
                        .ignitedByLava()
                        .pushReaction(PushReaction.DESTROY));
    }

    private static BlockBehaviour.Properties beddingProperties(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(0.5F)
                .sound(SoundType.WOOL)
                .noOcclusion()
                .ignitedByLava()
                .pushReaction(PushReaction.DESTROY);
    }

    /** 平屋顶的所有台阶状态均禁止自然刷怪，斜屋顶沿用默认规则。 */
    private static BlockBehaviour.Properties steelRoofSlabProperties(MapColor color) {
        return steelRoofProperties(color).isValidSpawn((state, level, pos, entityType) -> false);
    }

    private static BlockBehaviour.Properties steelRoofProperties(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .requiresCorrectToolForDrops()
                .strength(2.0F, 6.0F)
                .sound(SoundType.METAL);
    }

    private static BlockBehaviour.Properties tileProperties(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(1.5F, 6.0F);
    }

    private static BlockBehaviour.Properties blueBrickProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_GRAY)
                .instrument(NoteBlockInstrument.BASEDRUM)
                .requiresCorrectToolForDrops()
                .strength(2.0F, 6.0F);
    }

    private static BlockBehaviour.Properties windowProperties(SoundType sound) {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .instrument(NoteBlockInstrument.BASS)
                .strength(1.0F)
                .sound(sound)
                .noOcclusion()
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false)
                .ignitedByLava();
    }

    private static BlockBehaviour.Properties curtainProperties(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .strength(0.8F)
                .sound(SoundType.WOOL)
                .noCollission()
                .noOcclusion()
                .ignitedByLava()
                .pushReaction(PushReaction.DESTROY);
    }

    private static BlockBehaviour.Properties cropProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollission()
                .randomTicks()
                .instabreak()
                .sound(SoundType.CROP)
                .pushReaction(PushReaction.DESTROY);
    }

    private static BlockBehaviour.Properties plantProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollission()
                .instabreak()
                .sound(SoundType.CROP)
                .pushReaction(PushReaction.DESTROY);
    }

    private static BlockBehaviour.Properties woodEarProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_BROWN)
                .noCollission()
                .noOcclusion()
                .strength(0.2F)
                .sound(SoundType.FUNGUS)
                .pushReaction(PushReaction.DESTROY);
    }

    private static BlockBehaviour.Properties mushroomProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .randomTicks()
                .noCollission()
                .instabreak()
                .sound(SoundType.GRASS)
                .pushReaction(PushReaction.DESTROY);
    }

    private static BlockBehaviour.Properties skewerProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollission()
                .noOcclusion()
                .instabreak()
                .sound(SoundType.CROP)
                .pushReaction(PushReaction.DESTROY)
                .noLootTable();
    }
}
