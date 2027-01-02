package com.gunmu.northeast_china_delight.gametest;

import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.gunmu.northeast_china_delight.NortheastChinaDelight;
import com.gunmu.northeast_china_delight.api.NcdTags;
import com.gunmu.northeast_china_delight.common.crafting.StationRecipes;
import com.gunmu.northeast_china_delight.common.registry.FluidRegistryHelper;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(NortheastChinaDelight.MODID)
@PrefixGameTestTemplate(false)
public final class StationRecipeGameTests {
    @GameTest(template = "empty")
    public static void seasoningCraftRemainders(GameTestHelper helper) {
        var families = FluidRegistryHelper.families();
        helper.assertTrue(families.size() == 14, "Missing liquid family");
        for (var f : families) {
            Item bottle = f.bottle().get(), jar = f.jar().get(), empty = FluidRegistryHelper.EMPTY_JAR.get();
            helper.assertTrue(new ItemStack(bottle).is(NcdTags.Items.GRILL_SEASONINGS)
                    && new ItemStack(jar).is(NcdTags.Items.GRILL_SEASONINGS), "Missing grill liquid");
            craft(helper, bottle, empty, jar, 5, Items.GLASS_BOTTLE, 1);
            craft(helper, Items.GLASS_BOTTLE, jar, bottle, 1, empty, 5);
        }
        for (var powder : List.of(
                ModItems.CUMIN, ModItems.CHILI_POWDER, ModItems.PEPPER_POWDER, ModItems.PEPPER_SALT)) {
            var stack = new ItemStack(powder.get());
            helper.assertTrue(stack.isStackable() && stack.is(NcdTags.Items.DRY_SEASONINGS)
                    && stack.is(NcdTags.Items.GRILL_SEASONINGS), "Missing dry seasoning");
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void customRecipeFields(GameTestHelper h) {
        var id = new ResourceLocation(NortheastChinaDelight.MODID, "custom");
        var serializer = StationRecipes.VAT_SERIALIZER.get();
        var json = JsonParser.parseString("""
                {
                  "ingredients": [{"item":"minecraft:potato"}],
                  "input_fluid": {"tag":"minecraft:water","amount":250},
                  "seal":"#minecraft:wool_carpets", "ferment_time":20,
                  "result_item":{"item":"minecraft:apple","nbt":{"marker":42}},
                  "result_fluid":{"fluid":"minecraft:water","amount":50}
                }
                """).getAsJsonObject();
        var buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            serializer.toNetwork(buf, serializer.fromJson(id, json));
            var recipe = serializer.fromNetwork(id, buf);
            h.assertTrue(recipe.accepts(Blocks.RED_CARPET.defaultBlockState())
                    && recipe.getInputFluid().amount() == 250 && recipe.getInputFluid().tag() != null
                    && recipe.getFluidOutput().getAmount() == 50
                    && recipe.getResultItem(h.getLevel().registryAccess()).getOrCreateTag().getInt("marker") == 42,
                    "Lost custom seal, NBT or fluid fields");
        } finally {
            buf.release();
        }
        json.addProperty("ferment_time", 0);
        try {
            serializer.fromJson(id, json);
            h.fail("Accepted zero duration");
        } catch (JsonSyntaxException expected) {
            h.succeed();
        }
    }

    @GameTest(template = "empty")
    public static void stationNetworkRoundTrip(GameTestHelper h) {
        check(h, StationRecipes.VAT.get(), StationRecipes.VAT_SERIALIZER.get(), 24);
        check(h, StationRecipes.BIG_POT.get(), StationRecipes.BIG_POT_SERIALIZER.get(), 10);
        check(h, StationRecipes.GRILL.get(), StationRecipes.GRILL_SERIALIZER.get(), 13);
        check(h, StationRecipes.POUND.get(), StationRecipes.POUND_SERIALIZER.get(), 11);
        h.succeed();
    }

    private static void craft(GameTestHelper h, Item single, Item five,
            Item result, int count, Item remainder, int returned) {
        var menu = new DummyMenu();
        var grid = new TransientCraftingContainer(menu, 3, 3);
        grid.setItem(0, new ItemStack(single));
        for (int i = 1; i <= 5; i++) {
            grid.setItem(i, new ItemStack(five));
        }
        var level = h.getLevel();
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow();
        var crafted = recipe.assemble(grid, level.registryAccess());
        h.assertTrue(crafted.is(result) && crafted.getCount() == count, "Wrong portion size for " + result);
        int empties = 0;
        for (var stack : recipe.getRemainingItems(grid)) {
            if (stack.isEmpty()) {
                continue;
            }
            h.assertTrue(stack.is(remainder), "Unexpected remainder");
            empties += stack.getCount();
        }
        h.assertTrue(empties == returned, "Wrong empty container count");
    }

    private static <C extends Container, T extends Recipe<C>> void check(GameTestHelper h, RecipeType<T> type,
            RecipeSerializer<T> serializer, int minimum) {
        var recipes = h.getLevel().getRecipeManager().getAllRecipesFor(type);
        h.assertTrue(recipes.size() >= minimum, "Missing recipes for " + type + " (" + recipes.size() + ")");
        RegistryAccess access = h.getLevel().registryAccess();
        for (var recipe : recipes) {
            var buf = new FriendlyByteBuf(Unpooled.buffer());
            var copy = new FriendlyByteBuf(Unpooled.buffer());
            try {
                serializer.toNetwork(buf, recipe);
                int length = buf.readableBytes();
                var decoded = serializer.fromNetwork(recipe.getId(), buf);
                h.assertTrue(decoded != null && !buf.isReadable(), "Unread bytes " + recipe.getId());
                serializer.toNetwork(copy, decoded);
                buf.readerIndex(0);
                h.assertTrue(length == copy.readableBytes() && buf.equals(copy)
                        && ItemStack.matches(recipe.getResultItem(access), decoded.getResultItem(access)),
                        "Network mismatch " + recipe.getId());
            } finally {
                buf.release();
                copy.release();
            }
        }
    }

    private static final class DummyMenu extends AbstractContainerMenu {
        private DummyMenu() {
            super(null, 0);
        }

        @Override
        public ItemStack quickMoveStack(Player player, int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }
}
