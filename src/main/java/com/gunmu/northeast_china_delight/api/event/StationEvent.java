package com.gunmu.northeast_china_delight.api.event;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.Event;

/** Fired on the Forge bus before a server-side completion commits its inputs. */
public abstract class StationEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final ResourceLocation recipeId;

    protected StationEvent(Level level, BlockPos pos, ResourceLocation recipeId) {
        this.level = level;
        this.pos = pos.immutable();
        this.recipeId = recipeId;
    }

    public Level getLevel() {
        return level;
    }

    public BlockPos getPos() {
        return pos;
    }

    public ResourceLocation getRecipeId() {
        return recipeId;
    }
}
