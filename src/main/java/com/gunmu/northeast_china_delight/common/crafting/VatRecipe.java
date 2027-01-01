package com.gunmu.northeast_china_delight.common.crafting;

import com.google.gson.JsonObject;
import com.gunmu.northeast_china_delight.api.NcdTags;
import com.gunmu.northeast_china_delight.api.mechanic.VatSealRegistry;
import com.gunmu.northeast_china_delight.api.recipe.FluidInput;
import com.gunmu.northeast_china_delight.api.recipe.IVatRecipe;
import com.gunmu.northeast_china_delight.api.recipe.StationInput;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.items.wrapper.RecipeWrapper;

import java.util.List;
import java.util.Locale;

import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.input;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.item;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.list;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.output;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.positive;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.readStack;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.writeInput;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.writeList;
import static com.gunmu.northeast_china_delight.common.crafting.RecipeFields.writeStack;

public final class VatRecipe extends StationRecipe implements IVatRecipe {
    private final Seal seal;
    private final TagKey<Block> sealTag;

    private VatRecipe(ResourceLocation id,
            List<Ingredient> ingredients, FluidInput fluid, Seal seal, TagKey<Block> sealTag,
            int duration, ItemStack result, FluidStack output) {
        super(id, ingredients, fluid, duration, result, output);
        this.seal = seal;
        this.sealTag = sealTag;
    }

    public boolean accepts(BlockState cover) {
        if (sealTag != null) {
            return cover.is(sealTag);
        }
        if (seal == Seal.NONE) {
            return cover.isAir();
        }
        boolean cloth = cover.is(NcdTags.Blocks.CLOTH_SEALS);
        var registered = VatSealRegistry.findKind(new ItemStack(cover.getBlock()));
        if (!cover.is(NcdTags.Blocks.VAT_SEALS) && registered.isEmpty()) {
            return false;
        }
        boolean isCloth = cloth || registered.filter(k -> k == VatSealRegistry.SealKind.CLOTH).isPresent();
        return switch (seal) {
            case ANY -> true;
            case CLOTH -> isCloth;
            case STONE -> !isCloth;
            default -> false;
        };
    }

    @Override
    public int getFermentationTicks() {
        return duration;
    }

    @Override
    public TagKey<Block> getSealTag() {
        return sealTag;
    }

    @Override
    public Seal getSeal() {
        return seal;
    }

    @Override
    public boolean matches(RecipeWrapper input, Level level) {
        if (!(input instanceof StationInput view)) {
            return seal == Seal.NONE && super.matches(input, level);
        }
        return accepts(view.getCover()) && super.matches(input, level);
    }

    @Override
    public RecipeType<?> getType() {
        return StationRecipes.VAT.get();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return StationRecipes.VAT_SERIALIZER.get();
    }

    static final class Serializer implements RecipeSerializer<VatRecipe> {
        @Override
        public VatRecipe fromJson(ResourceLocation id, JsonObject json) {
            String name = GsonHelper.getAsString(json, "seal", "any");
            TagKey<Block> tag = name.startsWith("#")
                    ? TagKey.create(Registries.BLOCK, new ResourceLocation(name.substring(1))) : null;
            return new VatRecipe(id, list(json, "ingredients", 1, 4), input(json),
                    tag == null ? Seal.valueOf(name.toUpperCase(Locale.ROOT)) : Seal.ANY, tag,
                    positive(json, "ferment_time"), item(json, "result_item"), output(json));
        }

        @Override
        public VatRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            return new VatRecipe(id, list(buf, 1, 4), input(buf), buf.readEnum(Seal.class),
                    buf.readBoolean() ? TagKey.create(Registries.BLOCK, buf.readResourceLocation()) : null,
                    buf.readVarInt(), readStack(buf), buf.readFluidStack());
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, VatRecipe recipe) {
            writeList(buf, recipe.getIngredients());
            writeInput(buf, recipe.fluid);
            buf.writeEnum(recipe.seal);
            buf.writeBoolean(recipe.sealTag != null);
            if (recipe.sealTag != null) {
                buf.writeResourceLocation(recipe.sealTag.location());
            }
            buf.writeVarInt(recipe.duration);
            writeStack(buf, recipe.result);
            buf.writeFluidStack(recipe.liquid);
        }
    }
}
