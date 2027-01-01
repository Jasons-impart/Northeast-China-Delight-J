package com.gunmu.northeast_china_delight.data;

import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.DyeColor;
import net.minecraftforge.client.model.generators.BlockModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

import java.util.List;

import static com.gunmu.northeast_china_delight.NortheastChinaDelight.MODID;

final class BeddingModelProvider extends BlockModelProvider {
    BeddingModelProvider(PackOutput output, ExistingFileHelper files) {
        super(output, MODID, files);
    }

    static String path(DyeColor color, boolean head, boolean occupied) {
        return "bed/" + color.getName() + (head ? "_head" : "_foot") + (occupied ? "_open" : "");
    }

    @Override
    protected void registerModels() {
        for (DyeColor color : DyeColor.values()) {
            for (boolean head : List.of(false, true)) {
                bedding(color, head, false);
                bedding(color, head, true);
            }
        }
    }

    private void bedding(DyeColor color, boolean head, boolean occupied) {
        var model = getBuilder("block/" + path(color, head, occupied)).texture("particle", mcLoc("block/oak_planks"))
                .texture("cloth", mcLoc("block/" + color.getName() + "_wool"))
                .texture("linen", mcLoc("block/white_wool"))
                .texture("petal", mcLoc("block/pink_wool")).texture("center", mcLoc("block/yellow_wool"));
        model.element().from(0, 0, 0).to(16, 5, 16).allFaces((d, f) -> f.texture("#particle")).end();
        model.element().from(0, 5, 0).to(16, 9, 16).allFaces((d, f) -> f.texture("#cloth")).end();
        if (head) {
            model.element().from(2, 9, 1).to(14, 11, 8).allFaces((d, f) -> f.texture("#linen")).end();
        }
        if (!occupied) {
            model.element().from(0, 9, head ? 10 : 0).to(16, 10, 16).allFaces((d, f) -> f.texture("#cloth")).end();
            if (head) {
                model.element().from(0, 10, 10).to(16, 10.25f, 12).allFaces((d, f) -> f.texture("#linen")).end();
            } else {
                for (var dir : Direction.Plane.HORIZONTAL) {
                    int x = 7 + 2 * dir.getStepX(), z = 7 + 2 * dir.getStepZ();
                    model.element().from(x, 10, z).to(x + 2, 10.1f, z + 2)
                            .allFaces((d, f) -> f.texture("#petal")).end();
                }
                model.element().from(7, 10, 7).to(9, 10.1f, 9).allFaces((d, f) -> f.texture("#center")).end();
            }
        }
    }
}
