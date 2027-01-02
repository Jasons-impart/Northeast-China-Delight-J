package com.gunmu.northeast_china_delight.data;

import com.gunmu.northeast_china_delight.common.block.bed.FloralDoubleBedBlock;
import com.gunmu.northeast_china_delight.common.block.crop.CornStalkBlock;
import com.gunmu.northeast_china_delight.common.block.decor.DoorCurtainBlock;
import com.gunmu.northeast_china_delight.common.block.decor.GinghamTableclothBlock;
import com.gunmu.northeast_china_delight.common.block.decor.ScreenGateBlock;
import com.gunmu.northeast_china_delight.common.block.feast.DdFeastBlock;
import com.gunmu.northeast_china_delight.common.block.feast.SkewerBlock;
import com.gunmu.northeast_china_delight.common.block.station.BasinStandBlock;
import com.gunmu.northeast_china_delight.common.block.station.BasinStandBlock.Basin;
import com.gunmu.northeast_china_delight.common.block.station.GrillStoveBlock;
import com.gunmu.northeast_china_delight.common.registry.FluidRegistryHelper;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.List;

import static com.gunmu.northeast_china_delight.NortheastChinaDelight.MODID;

final class ModBlockStateProvider extends BlockStateProvider {
    private static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    private final ExistingFileHelper files;

    ModBlockStateProvider(PackOutput output, ExistingFileHelper files) {
        super(output, MODID, files);
        this.files = files;
    }

    @Override
    protected void registerStatesAndModels() {
        for (var family : FluidRegistryHelper.families()) {
            simpleBlock(family.block().get(), new ModelFile.UncheckedModelFile(mcLoc("block/water")));
        }
        for (var block : ModBlocks.BLOCKS.getEntries()) {
            if (!files.exists(block.getId(), PackType.CLIENT_RESOURCES, ".json", "blockstates")) {
                registerBlock(block.get(), block.getId().getPath());
            }
        }
    }

    private void registerBlock(Block block, String name) {
        if (block instanceof DdFeastBlock feast) {
            feast(feast, name.replaceFirst("_pot$", ""));
        } else if (block instanceof StairBlock stairs) {
            stairsBlock(stairs, model(name), model(name + "_inner"), model(name + "_outer"));
        } else if (block instanceof SlabBlock slab) {
            String full = slab == ModBlocks.BLUE_BRICK_SLAB.get() ? "blue_bricks" : name.replaceFirst("_slab$", "");
            slabBlock(slab, model(name), model(name + "_top"), model(full));
        } else if (block instanceof DoorBlock door) {
            doorBlock(door, model(name + "_bottom_left"), model(name + "_bottom_left_open"),
                    model(name + "_bottom_right"), model(name + "_bottom_right_open"),
                    model(name + "_top_left"), model(name + "_top_left_open"),
                    model(name + "_top_right"), model(name + "_top_right_open"));
        } else if (block instanceof GinghamTableclothBlock) {
            tablecloth(block, name.replaceFirst("_gingham_tablecloth$", ""));
        } else if (block instanceof ScreenGateBlock) {
            gate(block, name);
        } else if (block instanceof SkewerBlock) {
            skewer(block, name);
        } else if (block instanceof CropBlock) {
            stages(block, name, BlockStateProperties.AGE_7);
        } else if (block instanceof DoorCurtainBlock || block == ModBlocks.HAND_PUMP.get()) {
            for (DoubleBlockHalf half : DoubleBlockHalf.values()) {
                for (Direction facing : Direction.Plane.HORIZONTAL) {
                    getVariantBuilder(block).partialState().with(FACING, facing)
                            .with(BlockStateProperties.DOUBLE_BLOCK_HALF, half)
                            .modelForState().modelFile(model(name + "_" + half)).rotationY(rotation(facing)).addModel();
                }
            }
        } else {
            registerOther(block, name);
        }
    }

    private void registerOther(Block block, String name) {
        switch (name) {
            case "floral_double_bed" -> bed();
            case "grill_stove" -> grillStove(block);
            case "blue_brick_wall" -> wall(block, name);
            case "creative_vat" -> simpleBlock(block, model("vat"));
            case "green_onion_crop", "hazel_mushroom_colony", "hazelnut_bush", "wood_ear_crop" ->
                    stages(block, name, BlockStateProperties.AGE_3);
            case "ginseng_crop" -> stages(block, name, BlockStateProperties.AGE_7);
            case "corn_stalk" -> stages(block, name, CornStalkBlock.STAGE);
            case "folded_quilt", "radiator", "kang_wall_fret", "kang_wall_landscape", "kang_wall_flower",
                    "small_stool", "wild_wood_ear" -> horizontalBlock(block, model(name));
            case "large_basin", "pillow" -> layer(block, name);
            case "water_basin" -> {
                layer(block, "large_basin");
                layer(block, name);
            }
            case "basin_stand" -> {
                layer(block, name);
                layer(block, name + "_basin", Basin.BASIN, Basin.WATER);
                layer(block, name + "_water", Basin.WATER);
            }
            default -> simpleBlock(block, model(name));
        }
    }

    private ModelFile model(String name) {
        return new ModelFile.UncheckedModelFile(modLoc("block/" + name));
    }

    private int rotation(Direction facing) {
        return ((int) facing.toYRot() + 180) % 360;
    }

    private void stages(Block block, String name, IntegerProperty property) {
        var states = getVariantBuilder(block);
        for (int age : property.getPossibleValues()) {
            // Corn ages 4 and 5 share one model.
            int stage = block == ModBlocks.CORN_CROP.get() && age > 4 ? age - 1 : age;
            String path = name + "_stage" + stage;
            if (block == ModBlocks.WOOD_EAR_CROP.get()) {
                for (Direction facing : Direction.Plane.HORIZONTAL) {
                    states.partialState().with(property, age).with(FACING, facing).modelForState()
                            .modelFile(model("wood_ear_stage" + stage)).rotationY(rotation(facing)).addModel();
                }
            } else if (block.defaultBlockState().hasProperty(BlockStateProperties.SNOWY)) {
                for (boolean snowy : List.of(false, true)) {
                    states.partialState().with(property, age).with(BlockStateProperties.SNOWY, snowy)
                            .modelForState().modelFile(model(path + (snowy ? "_snowy" : ""))).addModel();
                }
            } else {
                states.partialState().with(property, age).modelForState().modelFile(model(path)).addModel();
            }
        }
    }

    private void skewer(Block block, String name) {
        for (var part : SkewerBlock.Part.values()) {
            for (int age : SkewerBlock.AGE.getPossibleValues()) {
                String path = name + "_" + part.getSerializedName() + "_stage" + (age + 1);
                getVariantBuilder(block).partialState().with(SkewerBlock.PART, part).with(SkewerBlock.AGE, age)
                        .modelForState().modelFile(model(path)).addModel();
            }
        }
    }

    private void gate(Block block, String name) {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            for (DoorHingeSide hinge : DoorHingeSide.values()) {
                boolean right = hinge == DoorHingeSide.RIGHT;
                for (boolean open : List.of(false, true)) {
                    String suffix = open ? (right ? "_open_right" : "_open") : "";
                    int y = rotation(right && !open ? facing.getOpposite() : facing);
                    getVariantBuilder(block).partialState().with(FACING, facing).with(ScreenGateBlock.HINGE, hinge)
                            .with(BlockStateProperties.OPEN, open).modelForState()
                            .modelFile(model(name + suffix)).rotationY(y).addModel();
                }
            }
        }
    }

    private void tablecloth(Block block, String color) {
        var parts = getMultipartBuilder(block);
        String prefix = "gingham_tablecloth/" + color + "_";
        parts.part().modelFile(model(prefix + "top")).addModel().end();
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            parts.part().modelFile(model(prefix + "skirt_" + facing)).addModel()
                    .condition(PipeBlock.PROPERTY_BY_DIRECTION.get(facing), false).end();
        }
        for (Direction row : List.of(Direction.NORTH, Direction.SOUTH)) {
            for (Direction column : List.of(Direction.EAST, Direction.WEST)) {
                String corner = row.getName().substring(0, 1) + column.getName().substring(0, 1);
                parts.part().modelFile(model(prefix + "corner_" + corner)).addModel()
                        .condition(PipeBlock.PROPERTY_BY_DIRECTION.get(row), false)
                        .condition(PipeBlock.PROPERTY_BY_DIRECTION.get(column), false).end();
            }
        }
    }

    private void wall(Block block, String name) {
        var parts = getMultipartBuilder(block);
        parts.part().modelFile(model(name + "_post")).addModel().condition(WallBlock.UP, true).end();
        for (WallSide height : List.of(WallSide.LOW, WallSide.TALL)) {
            var side = model(name + (height == WallSide.LOW ? "_side" : "_side_tall"));
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                var property = switch (facing) {
                    case NORTH -> WallBlock.NORTH_WALL;
                    case EAST -> WallBlock.EAST_WALL;
                    case SOUTH -> WallBlock.SOUTH_WALL;
                    case WEST -> WallBlock.WEST_WALL;
                    default -> throw new IllegalArgumentException(facing.getName());
                };
                parts.part().modelFile(side).rotationY(rotation(facing)).uvLock(true).addModel()
                        .condition(property, height).end();
            }
        }
    }

    private void layer(Block block, String name, Basin... basins) {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            var part = getMultipartBuilder(block).part().modelFile(model(name)).rotationY(rotation(facing))
                    .addModel().condition(FACING, facing);
            if (basins.length > 0) {
                part.condition(BasinStandBlock.BASIN, basins);
            }
            part.end();
        }
    }

    private void grillStove(Block block) {
        getVariantBuilder(block).forAllStatesExcept(state -> {
            Direction facing = state.getValue(GrillStoveBlock.FACING);
            var shape = state.getValue(GrillStoveBlock.SHAPE);
            return ConfiguredModel.builder()
                    .modelFile(model("grill_stove_" + shape.getSerializedName()))
                    .rotationY(rotation(facing))
                    .build();
        }, GrillStoveBlock.POWERED);
    }

    private void bed() {
        getVariantBuilder(ModBlocks.FLORAL_DOUBLE_BED.get()).forAllStates(state -> {
            boolean head = state.getValue(FloralDoubleBedBlock.PART).getRow() == 0;
            DyeColor color = state.getValue(FloralDoubleBedBlock.COLOR);
            int rotation = rotation(state.getValue(FACING));
            boolean occupied = state.getValue(FloralDoubleBedBlock.OCCUPIED);
            return ConfiguredModel.builder()
                    .modelFile(model(BeddingModelProvider.path(color, head, occupied)))
                    .rotationY(rotation).build();
        });
    }

    private void feast(DdFeastBlock block, String name) {
        var parts = getMultipartBuilder(block);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            int rotation = rotation(facing);
            parts.part().modelFile(models().getExistingFile(modLoc("block/feast/enamel_basin")))
                    .rotationY(rotation).addModel().condition(DdFeastBlock.FACING, facing).end();
            for (int count = 1; count <= block.getMaxServings(); count++) {
                parts.part().modelFile(models().getExistingFile(modLoc("block/feast/" + name + "_" + count)))
                        .rotationY(rotation).addModel().condition(DdFeastBlock.FACING, facing)
                        .condition(DdFeastBlock.SERVINGS, count).end();
            }
        }
    }
}
