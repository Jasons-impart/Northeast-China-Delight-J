package com.gunmu.northeast_china_delight.integration.jade;

import com.gunmu.northeast_china_delight.api.recipe.IGrillRecipe;
import com.gunmu.northeast_china_delight.common.blockentity.GrillStoveBlockEntity;
import com.gunmu.northeast_china_delight.common.crafting.StationRecipes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.client.event.RecipesUpdatedEvent;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public enum GrillComponentProvider implements IBlockComponentProvider {
    INSTANCE;
    private static final String KEY = "jade.northeast_china_delight.grill.";

    private WeakReference<GrillStoveBlockEntity> last = new WeakReference<>(null);
    private int revision;
    private final List<Component> lines = new ArrayList<>();

    void recipesUpdated(RecipesUpdatedEvent event) {
        last.clear();
        lines.clear();
    }

    @Override
    public ResourceLocation getUid() {
        return NortheastJadePlugin.GRILL_STOVE_UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof GrillStoveBlockEntity grill)) {
            return;
        }
        if (last.get() != grill || revision != grill.getDisplayRevision()) {
            lines.clear();
            describe(accessor, grill);
            last = new WeakReference<>(grill);
            revision = grill.getDisplayRevision();
        }
        lines.forEach(tooltip::add);
    }

    private void describe(BlockAccessor accessor, GrillStoveBlockEntity grill) {
        var level = accessor.getLevel();
        var recipes = level.getRecipeManager().getAllRecipesFor(StationRecipes.GRILL.get());
        for (int slot = 0; slot < 4; slot++) {
            var base = grill.getDisplayItem(slot);
            if (base.isEmpty()) {
                continue;
            }
            lines.add(Component.translatable(KEY + "slot", slot + 1, base.getHoverName()));
            if (grill.isFinished(slot)) {
                lines.add(Component.translatable(KEY + "done"));
                continue;
            }
            var applied = grill.getAppliedSeasonings(slot);
            boolean matched = false;
            for (IGrillRecipe recipe : recipes) {
                if (!recipe.acceptsPrefix(base, applied)) {
                    continue;
                }
                matched = true;
                if (recipe.getSteps().isEmpty()) {
                    lines.add(Component.translatable(KEY + "plain"));
                    continue;
                }
                var mode = Component.translatable("message.northeast_china_delight.grill."
                        + (recipe.isOrdered() ? "ordered" : "unordered"));
                lines.add(Component.translatable(KEY + "steps", applied.size(), recipe.getSteps().size(), mode));
                if (applied.size() < recipe.getSteps().size()) {
                    var choices = next(recipe, base, applied);
                    if (!choices.isEmpty()) {
                        lines.add(Component.translatable(KEY + "next",
                            ComponentUtils.formatList(choices, Component.literal(" / "))));
                    }
                }
            }
            if (!matched) {
                boolean plain = applied.isEmpty() && level.getRecipeManager().getRecipeFor(
                        RecipeType.CAMPFIRE_COOKING, new SimpleContainer(base), level).isPresent();
                lines.add(Component.translatable(KEY + (plain ? "plain" : "invalid")));
            }
        }
    }

    // Try the actual prefix matcher so overlapping tags and repeated ingredients remain valid.
    private static List<Component> next(IGrillRecipe recipe, ItemStack base, List<ItemStack> applied) {
        var names = new LinkedHashSet<Component>();
        var trial = new ArrayList<>(applied);
        trial.add(ItemStack.EMPTY);
        var steps = recipe.isOrdered() ? List.of(recipe.getSteps().get(applied.size())) : recipe.getSteps();
        for (var step : steps) {
            for (var candidate : step.getItems()) {
                trial.set(applied.size(), candidate);
                if (recipe.isOrdered() || applied.isEmpty() || recipe.acceptsPrefix(base, trial)) {
                    names.add(candidate.getHoverName());
                    break;
                }
            }
        }
        return List.copyOf(names);
    }
}
