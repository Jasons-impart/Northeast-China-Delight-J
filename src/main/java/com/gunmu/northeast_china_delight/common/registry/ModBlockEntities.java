package com.gunmu.northeast_china_delight.common.registry;

import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.common.blockentity.BasinStandBlockEntity;
import com.gunmu.northeast_china_delight.common.blockentity.BigPotBlockEntity;
import com.gunmu.northeast_china_delight.common.blockentity.GrillStoveBlockEntity;
import com.gunmu.northeast_china_delight.common.blockentity.VatBlockEntity;
import com.gunmu.northeast_china_delight.common.blockentity.WoodenMortarBlockEntity;
import com.gunmu.northeast_china_delight.common.blockentity.base.QuadProxyBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, NortheastChinaDelight.MODID);

    public static final Supplier<BlockEntityType<VatBlockEntity>> VAT = BLOCK_ENTITIES.register(
            "vat",
            () -> BlockEntityType.Builder.of(VatBlockEntity::new,
                    ModBlocks.VAT.get(), ModBlocks.CREATIVE_VAT.get()).build(null));

    public static final Supplier<BlockEntityType<GrillStoveBlockEntity>> GRILL_STOVE = BLOCK_ENTITIES.register(
            "grill_stove",
            () -> BlockEntityType.Builder.of(GrillStoveBlockEntity::new, ModBlocks.GRILL_STOVE.get()).build(null));

    public static final Supplier<BlockEntityType<WoodenMortarBlockEntity>> WOODEN_MORTAR = BLOCK_ENTITIES.register(
            "wooden_mortar",
            () -> BlockEntityType.Builder.of(WoodenMortarBlockEntity::new, ModBlocks.WOODEN_MORTAR.get()).build(null));

    /** 大铁锅内容物与逻辑主控：仅挂在大灶 nw 格；其余三格挂轻量代理 {@link #QUAD_PROXY}。 */
    public static final Supplier<BlockEntityType<BigPotBlockEntity>> BIG_POT = BLOCK_ENTITIES.register(
            "big_pot",
            () -> BlockEntityType.Builder.of(BigPotBlockEntity::new, ModBlocks.BIG_STOVE.get()).build(null));

    /** 2×2 多格工站从格的轻量 Capability 转发代理。 */
    public static final Supplier<BlockEntityType<QuadProxyBlockEntity>> QUAD_PROXY = BLOCK_ENTITIES.register(
            "quad_proxy",
            () -> BlockEntityType.Builder.of(QuadProxyBlockEntity::new, ModBlocks.BIG_STOVE.get()).build(null));

    public static final Supplier<BlockEntityType<BasinStandBlockEntity>> BASIN_STAND = BLOCK_ENTITIES.register(
            "basin_stand",
            () -> BlockEntityType.Builder.of(BasinStandBlockEntity::new, ModBlocks.BASIN_STAND.get()).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
