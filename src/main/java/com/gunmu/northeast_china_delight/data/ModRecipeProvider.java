package com.gunmu.northeast_china_delight.data;

import com.gunmu.northeast_china_delight.common.registry.FluidRegistryHelper;
import com.gunmu.northeast_china_delight.common.registry.ModBlocks;
import com.gunmu.northeast_china_delight.common.registry.ModFluids;
import com.gunmu.northeast_china_delight.common.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

final class ModRecipeProvider extends RecipeProvider {
    ModRecipeProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> out) {
        new StandardRecipes(out).generate();
        new StationRecipes(out).generate();
        curtain(out, ModBlocks.COTTON_DOOR_CURTAIN.get(), Items.BLUE_DYE);
        curtain(out, ModBlocks.FLORAL_DOOR_CURTAIN.get(), Items.RED_DYE);
        curtain(out, ModBlocks.ARMY_GREEN_DOOR_CURTAIN.get(), Items.GREEN_DYE);
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.FLORAL_DOUBLE_BED.get())
                .pattern("PP").pattern("QQ").pattern("WW")
                .define('P', ModBlocks.PILLOW.get()).define('Q', ModBlocks.FOLDED_QUILT.get())
                .define('W', ItemTags.PLANKS)
                .unlockedBy("has_quilt", has(ModBlocks.FOLDED_QUILT.get())).save(out);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ANIMAL_OIL_BLOCK_ITEM.get())
                .requires(ModItems.ANIMAL_OIL.get(), 4)
                .unlockedBy("has_animal_oil", has(ModItems.ANIMAL_OIL.get())).save(out);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.HAND_PUMP.get())
                .pattern("ABA").pattern("ACA").pattern(" A ")
                .define('A', Items.IRON_INGOT).define('B', Items.STICK).define('C', Items.WATER_BUCKET)
                .unlockedBy("has_iron", has(Items.IRON_INGOT)).save(out);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, FluidRegistryHelper.EMPTY_JAR.get(), 3)
                .pattern("G G").pattern("GGG").define('G', Items.GLASS_PANE)
                .unlockedBy("has_glass", has(Items.GLASS_PANE)).save(out);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.BIG_STOVE.get())
                .pattern("III").pattern("B B").pattern("BBB")
                .define('I', Items.IRON_INGOT).define('B', Items.BRICKS)
                .unlockedBy("has_bricks", has(Items.BRICKS)).save(out);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.GRILL_STOVE.get())
                .pattern(" R ").pattern("I I").pattern("BBB")
                .define('R', ModItems.GRILL_RACK.get()).define('I', Items.IRON_INGOT).define('B', Items.BRICK)
                .unlockedBy("has_rack", has(ModItems.GRILL_RACK.get())).save(out);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GRILL_CLAMP.get())
                .pattern("BB").pattern("S ")
                .define('B', Items.IRON_BARS).define('S', Items.IRON_INGOT)
                .unlockedBy("has_iron_bars", has(Items.IRON_BARS)).save(out);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GRILL_MASTER_BANDANA.get())
                .pattern("WWW").pattern("S S")
                .define('W', Items.WHITE_WOOL).define('S', Items.STRING)
                .unlockedBy("has_wool", has(Items.WHITE_WOOL)).save(out);
        skewer(out, ModItems.RAW_OIL_EDGE_SKEWER.get(), ModItems.OIL_EDGE.get());
        skewer(out, ModItems.RAW_LAMB_SKEWER.get(), Items.MUTTON);
        skewer(out, ModItems.RAW_BEEF_SKEWER.get(), Items.BEEF);
        skewer(out, ModItems.RAW_PORK_SKEWER.get(), Items.PORKCHOP);
        skewer(out, ModItems.RAW_CHICKEN_SKEWER.get(), Items.CHICKEN);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.PEPPER_SALT.get(), 2)
                .requires(ModItems.PEPPER_POWDER.get()).requires(ModItems.SALT.get())
                .unlockedBy("has_pepper", has(ModItems.PEPPER_POWDER.get())).save(out);
        bowl(out, ModFluids.SOY_PASTE, ModItems.SOY_PASTE.get());
        bowl(out, ModFluids.CHILI_SAUCE, ModItems.CHILI_SAUCE.get());
        bowl(out, ModFluids.SOY_MILK, ModItems.SOY_MILK.get());
        for (var family : FluidRegistryHelper.families()) {
            // Each occupied slot returns its own empty container through the standard crafting remainder.
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, family.jar().get(), 5)
                    .requires(family.bottle().get()).requires(FluidRegistryHelper.EMPTY_JAR.get(), 5)
                    .unlockedBy("has_bottle", has(family.bottle().get()))
                    .save(out, family.jar().getId().withPrefix("portion/"));
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, family.bottle().get())
                    .requires(family.jar().get(), 5).requires(Items.GLASS_BOTTLE)
                    .unlockedBy("has_jar", has(family.jar().get()))
                    .save(out, family.bottle().getId().withPrefix("bottle/"));
        }
    }

    private void bowl(Consumer<FinishedRecipe> out, FluidRegistryHelper.Family family, Item contents) {
        Item bottle = family.bottle().get();
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, contents)
                .requires(bottle).requires(Items.BOWL).unlockedBy("has_bottle", has(bottle))
                .save(out, family.source().getId().withPrefix("bowl/"));
        if (new ItemStack(contents).getCraftingRemainingItem().is(Items.BOWL)) {
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, bottle)
                    .requires(contents).requires(Items.GLASS_BOTTLE).unlockedBy("has_bowl", has(contents))
                    .save(out, family.source().getId().withPrefix("from_bowl/"));
        }
    }

    private void skewer(Consumer<FinishedRecipe> out, Item result, Item meat) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, result)
                .requires(meat).requires(Items.STICK)
                .unlockedBy("has_meat", has(meat)).save(out);
    }

    private void curtain(Consumer<FinishedRecipe> out, Block result, Item dye) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, result)
                .requires(ModBlocks.PLAIN_DOOR_CURTAIN.get()).requires(dye)
                .unlockedBy("has_curtain", has(ModBlocks.PLAIN_DOOR_CURTAIN.get())).save(out);
    }
}
