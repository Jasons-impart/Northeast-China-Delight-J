package com.gunmu.northeast_china_delight.client;

import com.gunmu.northeast_china_delight.common.block.bed.FloralDoubleBedBlock;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/** Wrap just the original player armor pass. Never change inventory or shared model flags. */
@Mod.EventBusSubscriber(modid = "northeast_china_delight",
        value = Dist.CLIENT)
public final class QuiltSleepLayer<A extends HumanoidModel<AbstractClientPlayer>>
        extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final Set<Player> COVERED =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    private final HumanoidArmorLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>, A> armor;
    private final ModelPart quilt;
    private final ModelPart petals;
    private final ModelPart centers;
    private final ModelPart trim;

    private QuiltSleepLayer(PlayerRenderer renderer,
            HumanoidArmorLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>, A> armor) {
        super(renderer);
        this.armor = armor;
        var mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("quilt", CubeListBuilder.create()
                .addBox(-7, 1, -5, 14, 24, 9), PartPose.ZERO);
        var flowers = CubeListBuilder.create();
        var buds = CubeListBuilder.create();
        for (int y : new int[]{7, 17}) {
            for (int x : new int[]{-4, 2}) {
                buds.addBox(x, y, -5.1F, 2, 2, 0.2F);
                flowers.addBox(x - 2, y, -5.1F, 2, 2, 0.2F).addBox(x + 2, y, -5.1F, 2, 2, 0.2F)
                        .addBox(x, y - 2, -5.1F, 2, 2, 0.2F).addBox(x, y + 2, -5.1F, 2, 2, 0.2F);
            }
        }
        mesh.getRoot().addOrReplaceChild("petals", flowers, PartPose.ZERO);
        mesh.getRoot().addOrReplaceChild("centers", buds, PartPose.ZERO);
        mesh.getRoot().addOrReplaceChild("trim", CubeListBuilder.create()
                .addBox(-7.1F, 1, -5.2F, 14.2F, 2, 9.4F), PartPose.ZERO);
        var root = LayerDefinition.create(mesh, 48, 36).bakeRoot();
        quilt = root.getChild("quilt");
        petals = root.getChild("petals");
        centers = root.getChild("centers");
        trim = root.getChild("trim");
    }

    public static void install(PlayerRenderer renderer) {
        renderer.layers.replaceAll(layer -> layer instanceof HumanoidArmorLayer<AbstractClientPlayer,
                PlayerModel<AbstractClientPlayer>, ?> armor ? new QuiltSleepLayer<>(renderer, armor) : layer);
    }

    public static void clear() {
        COVERED.clear();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void before(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        if (bed(player) != null) {
            COVERED.add(player);
        } else {
            COVERED.remove(player);
        }
    }

    @SubscribeEvent
    public static void after(RenderPlayerEvent.Post event) {
        COVERED.remove(event.getEntity());
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
            float swing, float amount, float partial, float age, float yaw, float pitch) {
        BlockState state = COVERED.contains(player) ? bed(player) : null;
        if (state == null) {
            armor.render(pose, buffers, light, player, swing, amount, partial, age, yaw, pitch);
            return;
        }
        armor.renderArmorPiece(pose, buffers, player, EquipmentSlot.HEAD, light, armor.outerModel);
        String color = state.getValue(FloralDoubleBedBlock.COLOR).getName();
        var wool = buffers.getBuffer(RenderType.entitySolid(
                new ResourceLocation("minecraft", "textures/block/" + color + "_wool.png")));
        quilt.render(pose, wool, light, OverlayTexture.NO_OVERLAY);
        var linen = buffers.getBuffer(RenderType.entitySolid(
                new ResourceLocation("minecraft", "textures/block/white_wool.png")));
        petals.render(pose, linen, light, OverlayTexture.NO_OVERLAY, 1, 0.52F, 0.66F, 1);
        centers.render(pose, linen, light, OverlayTexture.NO_OVERLAY, 1, 0.84F, 0.1F, 1);
        trim.render(pose, linen, light, OverlayTexture.NO_OVERLAY);
    }

    private static BlockState bed(Player player) {
        return player.getSleepingPos().map(player.level()::getBlockState)
                .filter(state -> state.is(ModBlocks.FLORAL_DOUBLE_BED.get())).orElse(null);
    }
}
