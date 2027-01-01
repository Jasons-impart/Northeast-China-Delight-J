package com.gunmu.northeast_china_delight.common.registry;

import com.gunmu.northeast_china_delight.api.mechanic.SeasoningFluidRegistry;
import com.gunmu.northeast_china_delight.common.item.SeasoningContainerItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import static com.gunmu.northeast_china_delight.NortheastChinaDelight.MODID;

/** Independent deferred registers. Constructors never resolve other registries during class loading. */
public final class FluidRegistryHelper {
    private static final DeferredRegister<FluidType> TYPES =
            DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, MODID);
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, MODID);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final RegistryObject<Item> EMPTY_JAR = ITEMS.register("empty_jar",
            () -> new SeasoningContainerItem(new Item.Properties()));
    private static final List<Family> FAMILIES = new ArrayList<>();
    private static final ResourceLocation HANDLER = new ResourceLocation(MODID, "glass_bottle");

    private FluidRegistryHelper() {
    }

    public static Family register(String id, String bottleId,
            Supplier<FluidType> factory, int slope, int decrease, int ticks) {
        return register(id, bottleId, factory, slope, decrease, ticks, SeasoningContainerItem::new);
    }

    public static Family register(String id, String bottleId, Supplier<FluidType> factory, int slope, int decrease,
            int ticks, Function<Item.Properties, Item> bottleFactory) {
        var type = TYPES.register(id, factory);
        // RegistryObject lookups break the source/flowing/property cycle without instantiating a fluid early.
        var sourceRef = RegistryObject.<Fluid, Fluid>create(new ResourceLocation(MODID, id), ForgeRegistries.FLUIDS);
        var flowingRef = RegistryObject.<Fluid, Fluid>create(new ResourceLocation(MODID, "flowing_" + id),
                ForgeRegistries.FLUIDS);
        var properties = new ForgeFlowingFluid.Properties(type, sourceRef, flowingRef)
                .slopeFindDistance(slope).levelDecreasePerBlock(decrease).tickRate(ticks);
        var source = FLUIDS.register(id, () -> new ForgeFlowingFluid.Source(properties));
        var flowing = FLUIDS.register("flowing_" + id, () -> new ForgeFlowingFluid.Flowing(properties));
        var block = BLOCKS.register(id, () -> new LiquidBlock(source, BlockBehaviour.Properties.copy(Blocks.WATER)));
        RegistryObject<Item> bucket = ITEMS.register(id + "_bucket", () -> new BucketItem(source,
                new Item.Properties().stacksTo(1).craftRemainder(Items.BUCKET)));
        properties.bucket(bucket).block(block);
        RegistryObject<Item> bottle = ITEMS.register(bottleId,
                () -> bottleFactory.apply(new Item.Properties().craftRemainder(Items.GLASS_BOTTLE)));
        RegistryObject<Item> jar = ITEMS.register(id + "_jar",
                () -> new SeasoningContainerItem(new Item.Properties().craftRemainder(EMPTY_JAR.get())));
        Family family = new Family(type, source, flowing, block, bucket, bottle, jar);
        FAMILIES.add(family);
        return family;
    }

    public static List<Family> families() {
        return List.copyOf(FAMILIES);
    }

    public static void bind(IEventBus bus) {
        TYPES.register(bus);
        FLUIDS.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        bus.addListener(FluidRegistryHelper::setup);
        MinecraftForge.EVENT_BUS.addGenericListener(ItemStack.class, FluidRegistryHelper::attachGlassBottle);
    }

    private static void setup(FMLCommonSetupEvent event) {
        for (Family family : FAMILIES) {
            SeasoningFluidRegistry.register(family.source.get(), family.bottle.get(), family.jar.get());
        }
    }

    // Vanilla glass bottles have no mod-owned initCapabilities hook.
    private static void attachGlassBottle(AttachCapabilitiesEvent<ItemStack> event) {
        if (event.getObject().is(Items.GLASS_BOTTLE)) {
            event.addCapability(HANDLER, new SeasoningContainerItem.Handler(event.getObject()));
        }
    }

    public record Family(RegistryObject<FluidType> type, RegistryObject<ForgeFlowingFluid.Source> source,
            RegistryObject<ForgeFlowingFluid.Flowing> flowing, RegistryObject<LiquidBlock> block,
            RegistryObject<Item> bucket, RegistryObject<Item> bottle, RegistryObject<Item> jar) {}
}
