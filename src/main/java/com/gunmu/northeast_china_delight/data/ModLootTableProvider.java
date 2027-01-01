package com.gunmu.northeast_china_delight.data;

import com.gunmu.northeast_china_delight.common.block.base.AbstractQuadBlock;
import com.gunmu.northeast_china_delight.common.block.decor.PaperLatticeWindowBlock;
import com.gunmu.northeast_china_delight.common.block.feast.DdFeastBlock;
import com.gunmu.northeast_china_delight.common.block.station.BasinStandBlock;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

final class ModLootTableProvider extends LootTableProvider {
    private final PackOutput.PathProvider paths;

    ModLootTableProvider(PackOutput output) {
        super(output, Set.of(), List.of(new SubProviderEntry(Drops::new, LootContextParamSets.BLOCK)));
        paths = output.createPathProvider(PackOutput.Target.DATA_PACK, "loot_tables");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        // 原版 LootTableProvider 会强制设置 random_sequence。旧装饰与收纳方块沿用世界随机源。
        List<CompletableFuture<?>> writes = new ArrayList<>();
        writes.add(super.run(output));
        new DecorDrops().generate((id, builder) -> {
            var table = builder.setParamSet(LootContextParamSets.BLOCK).build();
            writes.add(DataProvider.saveStable(output, LootDataType.TABLE.parser().toJsonTree(table), paths.json(id)));
        });
        return CompletableFuture.allOf(writes.toArray(CompletableFuture<?>[]::new));
    }

    private abstract static class BlockDrops extends BlockLootSubProvider {
        private final List<Block> blocks = new ArrayList<>();

        BlockDrops() {
            super(Set.of(), FeatureFlags.REGISTRY.allFlags());
        }

        @Override
        protected void add(Block block, LootTable.Builder builder) {
            blocks.add(block);
            super.add(block, builder);
        }

        @Override
        protected Iterable<Block> getKnownBlocks() {
            return blocks;
        }

        protected <T extends Comparable<T>> LootItemCondition.Builder state(Block block, Property<T> key, T value) {
            return LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                    .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(key, key.getName(value)));
        }
    }

    private static final class DecorDrops extends BlockDrops {
        @Override
        protected void generate() {
            ModBlocks.CRATES.values().forEach(block -> dropSelf(block.get()));
            ModBlocks.SACKS.values().forEach(block -> dropSelf(block.get()));
            for (Block block : List.of(
                    ModBlocks.ANIMAL_OIL_BLOCK.get(), ModBlocks.BLUE_BRICK_STAIRS.get(),
                    ModBlocks.BLUE_BRICK_WALL.get(),
                    ModBlocks.BLUE_BRICKS.get(), ModBlocks.BLUE_TILES.get(), ModBlocks.WHITE_TILES.get(),
                    ModBlocks.BLUE_STEEL_ROOF_STAIRS.get(), ModBlocks.GREEN_STEEL_ROOF_STAIRS.get(),
                    ModBlocks.RED_STEEL_ROOF_STAIRS.get(), ModBlocks.BOARD_FENCE.get(),
                    ModBlocks.BOARD_FENCE_GATE.get(),
                    ModBlocks.SORGHUM_STALK_FENCE.get(), ModBlocks.SORGHUM_STALK_GATE.get(),
                    ModBlocks.VAT.get(), ModBlocks.CREATIVE_VAT.get(), ModBlocks.WOODEN_MORTAR.get(),
                    ModBlocks.FOLDED_QUILT.get(), ModBlocks.PILLOW.get(), ModBlocks.GLASS_LATTICE_WINDOW.get(),
                    ModBlocks.KANG_WALL_FLOWER.get(), ModBlocks.KANG_WALL_FRET.get(),
                    ModBlocks.KANG_WALL_LANDSCAPE.get(),
                    ModBlocks.LARGE_BASIN.get(), ModBlocks.WATER_BASIN.get(),
                    ModBlocks.RED_LANTERN.get(), ModBlocks.SMALL_STOOL.get())) {
                dropSelf(block);
            }
            for (Block block : List.of(ModBlocks.ARMY_GREEN_DOOR_CURTAIN.get(), ModBlocks.COTTON_DOOR_CURTAIN.get(),
                    ModBlocks.FLORAL_DOOR_CURTAIN.get(), ModBlocks.PLAIN_DOOR_CURTAIN.get(), ModBlocks.HAND_PUMP.get(),
                    ModBlocks.KOREAN_PAPER_DOOR.get(), ModBlocks.RED_IRON_GATE.get())) {
                var lower = state(block, BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
                add(block, LootTable.lootTable().withPool(LootPool.lootPool()
                        .when(ExplosionCondition.survivesExplosion())
                        .add(LootItem.lootTableItem(block).when(lower))));
            }
            for (Block slab : List.of(ModBlocks.BLUE_BRICK_SLAB.get(), ModBlocks.RED_STEEL_ROOF_SLAB.get(),
                    ModBlocks.BLUE_STEEL_ROOF_SLAB.get(), ModBlocks.GREEN_STEEL_ROOF_SLAB.get())) {
                var twice = SetItemCountFunction.setCount(ConstantValue.exactly(2))
                        .when(state(slab, BlockStateProperties.SLAB_TYPE, SlabType.DOUBLE));
                add(slab, LootTable.lootTable().withPool(LootPool.lootPool()
                        .when(ExplosionCondition.survivesExplosion())
                        .add(LootItem.lootTableItem(slab).apply(twice))));
            }
            Block stand = ModBlocks.BASIN_STAND.get();
            add(stand, LootTable.lootTable().withPool(pool(stand))
                    .withPool(pool(ModItems.LARGE_BASIN.get())
                            .when(state(stand, BasinStandBlock.BASIN, BasinStandBlock.Basin.BASIN)))
                    .withPool(pool(ModItems.WATER_BASIN.get())
                            .when(state(stand, BasinStandBlock.BASIN, BasinStandBlock.Basin.WATER))));
            Block window = ModBlocks.PAPER_LATTICE_WINDOW.get();
            var bare = state(window, PaperLatticeWindowBlock.PAPER_CUT, PaperLatticeWindowBlock.PaperCut.NONE);
            add(window, LootTable.lootTable().withPool(pool(window))
                    .withPool(pool(ModItems.PAPER_CUT.get()).when(bare.invert())));
        }

        private LootPool.Builder pool(ItemLike item) {
            return LootPool.lootPool().when(ExplosionCondition.survivesExplosion()).add(LootItem.lootTableItem(item));
        }
    }

    private static final class Drops extends BlockDrops {
        @Override
        protected void generate() {
            for (Block block : List.of(ModBlocks.FLORAL_DOUBLE_BED.get(), ModBlocks.BIG_STOVE.get())) {
                var controller = state(block, AbstractQuadBlock.PART, AbstractQuadBlock.Part.NW);
                add(block, LootTable.lootTable().withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(block).when(controller))));
            }
            dropSelf(ModBlocks.RADIATOR.get());
            dropSelf(ModBlocks.GRILL_STOVE.get());
            ModBlocks.GINGHAM_TABLECLOTHS.values().forEach(block -> dropSelf(block.get()));
            crops();
            for (var entry : ModBlocks.BLOCKS.getEntries()) {
                if (entry.get() instanceof DdFeastBlock feast) {
                    var full = state(feast, DdFeastBlock.SERVINGS, feast.getMaxServings());
                    add(feast, LootTable.lootTable().withPool(LootPool.lootPool()
                            .add(LootItem.lootTableItem(feast).when(full)
                                    .otherwise(LootItem.lootTableItem(ModBlocks.LARGE_BASIN.get())))));
                }
            }
        }

        private void crops() {
            crop(ModBlocks.BUCKWHEAT_CROP.get(), ModItems.BUCKWHEAT.get(), ModItems.BUCKWHEAT.get());
            crop(ModBlocks.CUCUMBER_CROP.get(), ModItems.CUCUMBER.get(), ModItems.CUCUMBER_SEEDS.get());
            crop(ModBlocks.EGGPLANT_CROP.get(), ModItems.EGGPLANT.get(), ModItems.EGGPLANT_SEEDS.get());
            crop(ModBlocks.GREEN_BEANS_CROP.get(), ModItems.GREEN_BEANS.get(), ModItems.GREEN_BEANS_SEEDS.get());
            crop(ModBlocks.GREEN_PEPPER_CROP.get(), ModItems.GREEN_PEPPER.get(), ModItems.GREEN_PEPPER_SEEDS.get());
            crop(ModBlocks.GREEN_RADISH_CROP.get(), ModItems.GREEN_RADISH.get(), ModItems.GREEN_RADISH_SEEDS.get());
            crop(ModBlocks.NAPA_CABBAGE_CROP.get(), ModItems.NAPA_CABBAGE.get(), ModItems.NAPA_CABBAGE_SEEDS.get());
            crop(ModBlocks.RED_BEAN_CROP.get(), ModItems.RED_BEAN.get(), ModItems.RED_BEAN.get());
            crop(ModBlocks.RED_CHILI_CROP.get(), ModItems.RED_CHILI.get(), ModItems.RED_CHILI_SEEDS.get());
            crop(ModBlocks.SNOW_MUSTARD_CROP.get(), ModItems.SNOW_MUSTARD.get(), ModItems.SNOW_MUSTARD_SEEDS.get());
            crop(ModBlocks.SWEET_POTATO_CROP.get(), ModItems.SWEET_POTATO.get(), ModItems.SWEET_POTATO.get());
            Block onion = ModBlocks.GREEN_ONION_CROP.get();
            add(onion, createCropDrops(onion, ModItems.GREEN_ONION.get(), ModItems.GREEN_ONION_SEEDS.get(),
                    state(onion, BlockStateProperties.AGE_3, 3)));

            Block bush = ModBlocks.HAZELNUT_BUSH.get();
            var nuts = ModItems.HAZELNUT.get();
            add(bush, applyExplosionDecay(bush, LootTable.lootTable()
                    .withPool(harvest(nuts, 2, 3).when(state(bush, BlockStateProperties.AGE_3, 3)))
                    .withPool(harvest(nuts, 1, 2).when(state(bush, BlockStateProperties.AGE_3, 2)))));
            Block flower = ModBlocks.BELLFLOWER_CROP.get();
            var mature = state(flower, BlockStateProperties.AGE_7, 7);
            add(flower, applyExplosionDecay(flower, LootTable.lootTable()
                    .withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.BELLFLOWER_ROOT.get())
                            .when(mature).otherwise(LootItem.lootTableItem(ModItems.BELLFLOWER_SEEDS.get()))))
                    .withPool(harvest(ModItems.BELLFLOWER_SEEDS.get(), 1, 2).when(mature))));

            Block mushroom = ModBlocks.HAZEL_MUSHROOM.get();
            add(mushroom, applyExplosionDecay(mushroom, LootTable.lootTable()
                    .withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.HAZEL_MUSHROOM.get())))));
            dropOther(ModBlocks.WILD_WOOD_EAR.get(), ModItems.WOOD_EAR.get());
            Block ear = ModBlocks.WOOD_EAR_CROP.get();
            add(ear, applyExplosionDecay(ear, LootTable.lootTable().withPool(LootPool.lootPool()
                    .add(LootItem.lootTableItem(ModItems.WOOD_EAR.get()).when(state(ear, BlockStateProperties.AGE_3, 3))
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 3)))
                            .otherwise(LootItem.lootTableItem(ModItems.WOOD_EAR.get()))))));
        }

        private void crop(Block block, Item produce, Item seeds) {
            add(block, createCropDrops(block, produce, seeds, state(block, BlockStateProperties.AGE_7, 7)));
        }

        private LootPool.Builder harvest(Item item, int min, int max) {
            return LootPool.lootPool().add(LootItem.lootTableItem(item))
                    .apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)))
                    .apply(ApplyBonusCount.addUniformBonusCount(Enchantments.BLOCK_FORTUNE));
        }
    }
}
