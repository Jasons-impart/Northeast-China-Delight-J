package com.gunmu.northeast_china_delight.common.worldgen;

import com.gunmu.northeast_china_delight.common.util.DdIds;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class CourtyardPiece extends TemplateStructurePiece {
    private static final String ROTATION_TAG = "Rotation";

    public CourtyardPiece(StructureTemplateManager templateManager,
            String templateId, BlockPos pos, Rotation rotation) {
        super(ModWorldGen.COURTYARD_PIECE.get(), 0, templateManager,
                DdIds.parse(templateId), templateId,
                settings(rotation), pos);
    }

    public CourtyardPiece(StructureTemplateManager templateManager, CompoundTag tag) {
        super(ModWorldGen.COURTYARD_PIECE.get(), tag, templateManager,
                id -> settings(rotationFromTag(tag)));
    }

    static Rotation rotationFromTag(CompoundTag tag) {
        String saved = tag.getString(ROTATION_TAG);
        for (Rotation rotation : Rotation.values()) {
            if (rotation.name().equals(saved)) {
                return rotation;
            }
        }

        return Rotation.NONE;
    }

    public static StructurePlaceSettings settings(Rotation rotation) {
        // 生成时光照尚未就绪，跳过形状刷新以免模板中的作物因缺光消失。
        return new StructurePlaceSettings()
                .setRotation(rotation)
                .setMirror(Mirror.NONE)
                .setIgnoreEntities(false)
                .setKnownShape(true);
    }

    public String templateId() {
        return this.templateName;
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        super.addAdditionalSaveData(context, tag);
        tag.putString(ROTATION_TAG, this.getRotation().name());
    }

    @Override
    protected void handleDataMarker(String name, BlockPos pos, ServerLevelAccessor level,
            RandomSource random, BoundingBox box) {
    }
}
