package com.gunmu.northeast_china_delight.api.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraftforge.items.wrapper.RecipeWrapper;

import java.util.List;

public interface IGrillRecipe extends Recipe<RecipeWrapper> {
    enum MountType {
        SKEWER("skewer"),
        CLAMP("clamp"),
        ANY("any");

        private final String serializedName;

        MountType(String serializedName) {
            this.serializedName = serializedName;
        }

        public String getSerializedName() {
            return serializedName;
        }

        public boolean supportsSkewer() {
            return this == SKEWER || this == ANY;
        }

        public boolean supportsClamp() {
            return this == CLAMP || this == ANY;
        }

        public static MountType byName(String name) {
            for (MountType type : values()) {
                if (type.serializedName.equalsIgnoreCase(name)) {
                    return type;
                }
            }
            return CLAMP;
        }
    }

    enum CookVisual {
        CROSSFADE("crossfade"),
        TINT("tint");

        private final String serializedName;

        CookVisual(String serializedName) {
            this.serializedName = serializedName;
        }

        public String getSerializedName() {
            return serializedName;
        }

        public static CookVisual byName(String name, CookVisual fallback) {
            for (CookVisual visual : values()) {
                if (visual.serializedName.equalsIgnoreCase(name)) {
                    return visual;
                }
            }
            return fallback;
        }
    }

    Ingredient getInput();

    List<Ingredient> getSteps();

    boolean isOrdered();

    boolean acceptsPrefix(ItemStack base, List<ItemStack> applied);

    int getCookingTicks();

    default float getExperience() {
        return 0.0F;
    }

    default MountType getMount() {
        return MountType.CLAMP;
    }

    default boolean allowsSeasoning() {
        return true;
    }

    default CookVisual getCookVisual() {
        return getMount() == MountType.SKEWER ? CookVisual.CROSSFADE : CookVisual.TINT;
    }
}
