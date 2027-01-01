package com.gunmu.northeast_china_delight.client;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.block.base.AbstractQuadBlock;
import com.gunmu.northeast_china_delight.common.block.station.BigStoveBlock;
import com.gunmu.northeast_china_delight.common.blockentity.BigPotBlockEntity;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import com.gunmu.northeast_china_delight.common.util.DdIds;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 大铁锅内容物渲染器：
 * - 10 种盛宴在展示槽时独占整锅渲染 3D 内馅模型；
 * - 非盛宴按「展示槽成品 → 输入槽原料 → 输出槽成品」互斥渲染，原料松散分布于锅底并在有流体时半沉浮于水面上下。
 */
final class BigPotRenderer implements BlockEntityRenderer<BigPotBlockEntity> {
    private static final float INNER_BOTTOM_Y = 10.1F / 16.0F;
    private static final float MAX_FLUID_Y = 16.0F / 16.0F;
    private static final float FLUID_HALF_SIZE = 0.625F;

    private static final float FEAST_SURFACE_Y = 14.8F / 16.0F;
    private static final float FEAST_MODEL_SURFACE_Y = 8.78F / 16.0F;
    private static final float FEAST_SCALE_XZ = 1.99F;
    private static final float FEAST_SCALE_Y = 1.15F;

    private static final float INPUT_SCALE = 0.31F;
    private static final float PRODUCT_SCALE = 0.40F;
    private static final float POT_SAFE_RADIUS = 0.44F;

    private static final ResourceLocation MODEL_SAUERKRAUT_BONE_STEW = feastModel("sauerkraut_bone_stew_4");
    private static final ResourceLocation MODEL_GROUND_POT_CHICKEN = feastModel("ground_pot_chicken_4");
    private static final ResourceLocation MODEL_GROUND_POT_RIBS = feastModel("ground_pot_ribs_4");
    private static final ResourceLocation MODEL_SLAUGHTER_FEAST = feastModel("slaughter_feast_4");
    private static final ResourceLocation MODEL_PORK_VERMICELLI_STEW = feastModel("pork_vermicelli_stew_4");
    private static final ResourceLocation MODEL_HARVEST_STEW = feastModel("harvest_stew_4");
    private static final ResourceLocation MODEL_DEMOLI_FISH_STEW = feastModel("demoli_fish_stew_4");
    private static final ResourceLocation MODEL_SAUERKRAUT_SEAFOOD_STEW = feastModel("sauerkraut_seafood_stew_4");
    private static final ResourceLocation MODEL_CHICKEN_MUSHROOM_STEW = feastModel("chicken_mushroom_stew_4");
    private static final ResourceLocation MODEL_STEAMED_RICE = feastModel("steamed_rice_4");

    private static final ResourceLocation BIG_POT_SAUERKRAUT_BONE_STEW = bigPotFeastModel("sauerkraut_bone_stew");
    private static final ResourceLocation BIG_POT_GROUND_POT_CHICKEN = bigPotFeastModel("ground_pot_chicken");
    private static final ResourceLocation BIG_POT_GROUND_POT_RIBS = bigPotFeastModel("ground_pot_ribs");
    private static final ResourceLocation BIG_POT_SLAUGHTER_FEAST = bigPotFeastModel("slaughter_feast");
    private static final ResourceLocation BIG_POT_PORK_VERMICELLI_STEW = bigPotFeastModel("pork_vermicelli_stew");
    private static final ResourceLocation BIG_POT_HARVEST_STEW = bigPotFeastModel("harvest_stew");
    private static final ResourceLocation BIG_POT_DEMOLI_FISH_STEW = bigPotFeastModel("demoli_fish_stew");
    private static final ResourceLocation BIG_POT_SAUERKRAUT_SEAFOOD_STEW = bigPotFeastModel("sauerkraut_seafood_stew");
    private static final ResourceLocation BIG_POT_CHICKEN_MUSHROOM_STEW = bigPotFeastModel("chicken_mushroom_stew");
    private static final ResourceLocation BIG_POT_STEAMED_RICE = bigPotFeastModel("steamed_rice");

    private static final List<ResourceLocation> FEAST_MODELS = List.of(
            MODEL_SAUERKRAUT_BONE_STEW,
            MODEL_GROUND_POT_CHICKEN,
            MODEL_GROUND_POT_RIBS,
            MODEL_SLAUGHTER_FEAST,
            MODEL_PORK_VERMICELLI_STEW,
            MODEL_HARVEST_STEW,
            MODEL_DEMOLI_FISH_STEW,
            MODEL_SAUERKRAUT_SEAFOOD_STEW,
            MODEL_CHICKEN_MUSHROOM_STEW,
            MODEL_STEAMED_RICE,
            BIG_POT_SAUERKRAUT_BONE_STEW,
            BIG_POT_GROUND_POT_CHICKEN,
            BIG_POT_GROUND_POT_RIBS,
            BIG_POT_SLAUGHTER_FEAST,
            BIG_POT_PORK_VERMICELLI_STEW,
            BIG_POT_HARVEST_STEW,
            BIG_POT_DEMOLI_FISH_STEW,
            BIG_POT_SAUERKRAUT_SEAFOOD_STEW,
            BIG_POT_CHICKEN_MUSHROOM_STEW,
            BIG_POT_STEAMED_RICE
    );

    // 锅底松散非对称 6 槽分布（半径 0.16..0.46，打破花环感）：(x, z, yaw, pitch, phase)
    private static final float[][] INPUT_LAYOUT = {
            {-0.16F, -0.09F,  28.0F, 86.0F, 0.0F },
            { 0.34F, -0.26F, 141.0F, 84.5F, 1.3F },
            {-0.39F,  0.19F, 249.0F, 87.5F, 2.4F },
            { 0.15F,  0.29F,  77.0F, 83.5F, 3.7F },
            {-0.06F, -0.43F, 198.0F, 85.0F, 4.6F },
            { 0.41F,  0.08F, 319.0F, 86.5F, 5.8F }
    };

    // 非盛宴成品居中微错落分布（最多 3 份）：(x, z, yaw, pitch, phase)
    private static final float[][] PRODUCT_LAYOUT = {
            {  0.00F,  0.00F,  22.0F, 85.0F, 0.4F },
            {  0.14F, -0.08F, 143.0F, 83.5F, 2.1F },
            { -0.12F,  0.10F, 267.0F, 86.5F, 3.8F }
    };

    private record FeastModelPair(ResourceLocation bigPotModel, ResourceLocation basinFallback) {
    }

    @Nullable
    private static Map<Item, FeastModelPair> feastModelMap;

    private final ItemRenderer itemRenderer;
    private final BlockRenderDispatcher blockRenderer;

    BigPotRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    static List<ResourceLocation> feastModels() {
        return FEAST_MODELS;
    }

    @Override
    public void render(@NotNull BigPotBlockEntity pot, float partialTick, @NotNull PoseStack pose,
            @NotNull MultiBufferSource buffers, int light, int overlay) {
        if (pot.getLevel() == null) {
            return;
        }
        BlockState state = pot.getBlockState();
        if (state.getValue(BigStoveBlock.POT) != BigStoveBlock.Pot.POT) {
            return;
        }
        var se = AbstractQuadBlock.Part.SE.getOffset(state.getValue(AbstractQuadBlock.FACING));
        pose.pushPose();
        pose.translate(0.5 + se.getX() * 0.5, 0.0, 0.5 + se.getZ() * 0.5);

        ItemStack meal = pot.getDisplayItem(BigPotBlockEntity.MEAL_DISPLAY_SLOT);
        if (!meal.isEmpty()) {
            FeastModelPair pair = getFeastModel(meal.getItem());
            if (pair != null && renderFeastModel(pair, state, pose, buffers, light, overlay)) {
                pose.popPose();
                return;
            }
        }

        FluidStack fluid = pot.getFluid();
        float fluidY = INNER_BOTTOM_Y;
        boolean floating = !fluid.isEmpty();
        if (floating) {
            float ratio = Mth.clamp(fluid.getAmount() / (float) BigPotBlockEntity.TANK_CAPACITY, 0.0F, 1.0F);
            fluidY = Mth.lerp(ratio, INNER_BOTTOM_Y, MAX_FLUID_Y);
        }

        // 先渲染不透明/半沉入水中的物品，再渲染半透明水面，确保半浸入水下的部分有正确水色遮罩
        float baseY = floating
                ? Math.max(INNER_BOTTOM_Y + 0.010F, fluidY - 0.008F)
                : INNER_BOTTOM_Y + 0.008F;
        float animTime = floating ? (pot.getLevel().getGameTime() + partialTick) : 0.0F;

        if (!meal.isEmpty()) {
            renderLooseProduct(pot, meal, pose, buffers, light, overlay, baseY, floating, animTime);
        } else if (hasAnyInput(pot)) {
            for (int i = 0; i < BigPotBlockEntity.INPUT_COUNT; i++) {
                ItemStack input = pot.getDisplayItem(i);
                if (input.isEmpty()) {
                    continue;
                }
                float[] slot = INPUT_LAYOUT[i];
                float p = slot[4];
                float driftX = floating ? (Mth.sin(animTime * 0.023F + p * 1.7F) * 0.055F
                        + Mth.cos(animTime * 0.037F + p * 0.9F) * 0.030F) : 0.0F;
                float driftZ = floating ? (Mth.cos(animTime * 0.029F + p * 1.3F) * 0.055F
                        + Mth.sin(animTime * 0.019F + p * 2.1F) * 0.030F) : 0.0F;
                float x = Mth.clamp(slot[0] + driftX, -POT_SAFE_RADIUS, POT_SAFE_RADIUS);
                float z = Mth.clamp(slot[1] + driftZ, -POT_SAFE_RADIUS, POT_SAFE_RADIUS);
                float dir = (i % 2 == 0) ? 1.0F : -1.0F;
                float yaw = slot[2] + (floating ? (Mth.sin(animTime * 0.021F + p) * 20.0F
                        + animTime * 0.18F * dir) : 0.0F);
                float bob = floating ? Mth.sin(animTime * 0.075F + p) * 0.022F : 0.0F;
                float sway = floating ? Mth.cos(animTime * 0.055F + p * 1.2F) * 3.5F : 0.0F;
                float y = Math.max(INNER_BOTTOM_Y + 0.008F, baseY + i * 0.006F + bob);
                renderNaturalItem(pot, input, pose, buffers, light, overlay,
                        x, y, z, yaw, slot[3] + sway, INPUT_SCALE);
            }
        } else {
            ItemStack output = pot.getDisplayItem(BigPotBlockEntity.OUTPUT_SLOT);
            if (!output.isEmpty() && getFeastModel(output.getItem()) == null) {
                renderLooseProduct(pot, output, pose, buffers, light, overlay, baseY, floating, animTime);
            }
        }

        if (floating) {
            renderFluidSurface(fluid, fluidY, pose.last(), buffers, light);
        }

        pose.popPose();
    }

    private boolean hasAnyInput(BigPotBlockEntity pot) {
        for (int i = 0; i < BigPotBlockEntity.INPUT_COUNT; i++) {
            if (!pot.getDisplayItem(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private void renderLooseProduct(BigPotBlockEntity pot, ItemStack product, PoseStack pose,
            MultiBufferSource buffers, int light, int overlay,
            float baseY, boolean floating, float animTime) {
        int visualCount = Math.min(3, product.getCount());
        for (int i = 0; i < visualCount; i++) {
            float[] lay = PRODUCT_LAYOUT[i];
            float p = lay[4];
            float driftX = floating ? (Mth.sin(animTime * 0.021F + p * 1.5F) * 0.032F
                    + Mth.cos(animTime * 0.033F + p * 0.8F) * 0.018F) : 0.0F;
            float driftZ = floating ? (Mth.cos(animTime * 0.027F + p * 1.2F) * 0.032F
                    + Mth.sin(animTime * 0.017F + p * 1.9F) * 0.018F) : 0.0F;
            float x = Mth.clamp((visualCount == 1 ? 0.0F : lay[0]) + driftX, -POT_SAFE_RADIUS, POT_SAFE_RADIUS);
            float z = Mth.clamp((visualCount == 1 ? 0.0F : lay[1]) + driftZ, -POT_SAFE_RADIUS, POT_SAFE_RADIUS);
            float dir = (i % 2 == 0) ? 1.0F : -1.0F;
            float yaw = lay[2] + (floating ? (Mth.sin(animTime * 0.019F + p) * 18.0F
                    + animTime * 0.14F * dir) : 0.0F);
            float bob = floating ? Mth.sin(animTime * 0.075F + p) * 0.022F : 0.0F;
            float sway = floating ? Mth.cos(animTime * 0.055F + p * 1.2F) * 3.5F : 0.0F;
            float y = Math.max(INNER_BOTTOM_Y + 0.008F, baseY + i * 0.014F + bob);
            renderNaturalItem(pot, product, pose, buffers, light, overlay,
                    x, y, z, yaw, lay[3] + sway, PRODUCT_SCALE);
        }
    }

    private boolean renderFeastModel(FeastModelPair pair, BlockState state, PoseStack pose,
            MultiBufferSource buffers, int light, int overlay) {
        ModelManager modelManager = Minecraft.getInstance().getModelManager();
        BakedModel dedicated = modelManager.getModel(pair.bigPotModel());
        boolean useDedicated = dedicated != modelManager.getMissingModel();
        BakedModel model = useDedicated ? dedicated : modelManager.getModel(pair.basinFallback());
        if (model == modelManager.getMissingModel()) {
            return false;
        }
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-state.getValue(AbstractQuadBlock.FACING).toYRot()));
        if (useDedicated) {
            // 大铁锅专属模型为 20×20 内腔 1:1 像素密度，中心在 (8, 0, 8)
            pose.translate(-0.5F, 0.0F, -0.5F);
        } else {
            pose.translate(0.0F, FEAST_SURFACE_Y, 0.0F);
            pose.scale(FEAST_SCALE_XZ, FEAST_SCALE_Y, FEAST_SCALE_XZ);
            pose.translate(-0.5F, -FEAST_MODEL_SURFACE_Y, -0.5F);
        }
        this.blockRenderer.getModelRenderer().renderModel(
                pose.last(),
                buffers.getBuffer(RenderType.cutout()),
                null,
                model,
                1.0F, 1.0F, 1.0F,
                light,
                overlay,
                ModelData.EMPTY,
                RenderType.cutout());
        pose.popPose();
        return true;
    }

    private void renderFluidSurface(FluidStack fluid, float y, PoseStack.Pose pose,
            MultiBufferSource buffers, int light) {
        var ext = IClientFluidTypeExtensions.of(fluid.getFluid());
        var texture = ext.getStillTexture(fluid);
        if (texture == null) {
            return;
        }
        var atlas = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
        var sprite = atlas.apply(texture);
        int color = ext.getTintColor(fluid);
        if (sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
            sprite = atlas.apply(new ResourceLocation("minecraft", "block/water_still"));
            color = 0xFF86A4CD;
        }
        int r = (color >>> 16) & 255;
        int g = (color >>> 8) & 255;
        int b = color & 255;
        int a = ((color >>> 24) & 255) == 0 ? 225 : (color >>> 24) & 255;
        VertexConsumer vertices = buffers.getBuffer(RenderType.translucent());
        vertex(vertices, pose, -FLUID_HALF_SIZE, y, -FLUID_HALF_SIZE, sprite.getU0(), sprite.getV0(), light, r, g, b, a);
        vertex(vertices, pose, -FLUID_HALF_SIZE, y, FLUID_HALF_SIZE, sprite.getU0(), sprite.getV1(), light, r, g, b, a);
        vertex(vertices, pose, FLUID_HALF_SIZE, y, FLUID_HALF_SIZE, sprite.getU1(), sprite.getV1(), light, r, g, b, a);
        vertex(vertices, pose, FLUID_HALF_SIZE, y, -FLUID_HALF_SIZE, sprite.getU1(), sprite.getV0(), light, r, g, b, a);
    }

    private static void vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z,
            float u, float v, int light, int r, int g, int b, int a) {
        consumer.vertex(pose.pose(), x, y, z)
                .color(r, g, b, a)
                .uv(u, v)
                .uv2(light)
                .normal(pose.normal(), 0, 1, 0)
                .endVertex();
    }

    private void renderNaturalItem(BigPotBlockEntity pot, ItemStack stack, PoseStack pose, MultiBufferSource buffers,
            int light, int overlay, float x, float y, float z, float yaw, float pitch, float scale) {
        pose.pushPose();
        pose.translate(x, y, z);
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        pose.mulPose(Axis.XP.rotationDegrees(pitch));
        pose.scale(scale, scale, scale);
        this.itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, pose, buffers, pot.getLevel(), 0);
        pose.popPose();
    }

    private static ResourceLocation feastModel(String name) {
        return DdIds.of(NortheastChinaDelight.MODID, "block/feast/" + name);
    }

    private static ResourceLocation bigPotFeastModel(String name) {
        return DdIds.of(NortheastChinaDelight.MODID, "block/big_pot_feast/" + name);
    }

    @Nullable
    private static FeastModelPair getFeastModel(Item item) {
        if (feastModelMap == null) {
            Map<Item, FeastModelPair> map = new HashMap<>();
            map.put(ModItems.SUAN_CAI_DUN_GU_TOU.get(),
                    new FeastModelPair(BIG_POT_SAUERKRAUT_BONE_STEW, MODEL_SAUERKRAUT_BONE_STEW));
            map.put(ModItems.DI_GUO_JI.get(),
                    new FeastModelPair(BIG_POT_GROUND_POT_CHICKEN, MODEL_GROUND_POT_CHICKEN));
            map.put(ModItems.DI_GUO_PAI_GU.get(),
                    new FeastModelPair(BIG_POT_GROUND_POT_RIBS, MODEL_GROUND_POT_RIBS));
            map.put(ModItems.SHA_ZHU_CAI.get(),
                    new FeastModelPair(BIG_POT_SLAUGHTER_FEAST, MODEL_SLAUGHTER_FEAST));
            map.put(ModItems.ZHU_ROU_DUN_FEN_TIAO.get(),
                    new FeastModelPair(BIG_POT_PORK_VERMICELLI_STEW, MODEL_PORK_VERMICELLI_STEW));
            map.put(ModItems.DA_FENG_SHOU.get(),
                    new FeastModelPair(BIG_POT_HARVEST_STEW, MODEL_HARVEST_STEW));
            map.put(ModItems.DE_MO_LI_DUN_YU.get(),
                    new FeastModelPair(BIG_POT_DEMOLI_FISH_STEW, MODEL_DEMOLI_FISH_STEW));
            map.put(ModItems.SUAN_CAI_HAI_XIAN_GUO.get(),
                    new FeastModelPair(BIG_POT_SAUERKRAUT_SEAFOOD_STEW, MODEL_SAUERKRAUT_SEAFOOD_STEW));
            map.put(ModItems.XIAO_JI_DUN_MO_GU.get(),
                    new FeastModelPair(BIG_POT_CHICKEN_MUSHROOM_STEW, MODEL_CHICKEN_MUSHROOM_STEW));
            map.put(ModItems.PEN_MI_FAN.get(),
                    new FeastModelPair(BIG_POT_STEAMED_RICE, MODEL_STEAMED_RICE));
            feastModelMap = map;
        }
        return feastModelMap.get(item);
    }
}
