package com.gunmu.northeast_china_delight.api.mechanic;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/** Fixed-volume seasoning containers. Register after Forge has resolved the item and fluid suppliers. */
public final class SeasoningFluidRegistry {
    public static final int BOTTLE_MB = 250;
    public static final int JAR_MB = 50;
    private static final CopyOnWriteArrayList<Entry> ENTRIES = new CopyOnWriteArrayList<>();

    private SeasoningFluidRegistry() {
    }

    /**
     * Registers a seasoning fluid mapping. Re-registering the exact same triple is idempotent
     * so script reloads do not fail; conflicting mappings are rejected.
     */
    public static synchronized void register(Fluid fluid, Item bottle, Item jar) {
        Entry entry = new Entry(Objects.requireNonNull(fluid),
                Objects.requireNonNull(bottle), Objects.requireNonNull(jar));
        if (fluid == Fluids.EMPTY || bottle == jar) {
            throw new IllegalArgumentException("Invalid seasoning " + entry);
        }
        Optional<Entry> existing = findByFluid(fluid);
        if (existing.isPresent() && existing.get().matches(entry)) {
            return;
        }
        if (existing.isPresent() || findByItem(bottle).isPresent() || findByItem(jar).isPresent()) {
            throw new IllegalArgumentException("Duplicate seasoning " + entry);
        }
        ENTRIES.add(entry);
    }

    /** Replaces any existing mapping for the given fluid or items. Safe for reloadable scripts. */
    public static synchronized void registerOrReplace(Fluid fluid, Item bottle, Item jar) {
        Entry entry = new Entry(Objects.requireNonNull(fluid),
                Objects.requireNonNull(bottle), Objects.requireNonNull(jar));
        if (fluid == Fluids.EMPTY || bottle == jar) {
            throw new IllegalArgumentException("Invalid seasoning " + entry);
        }
        ENTRIES.removeIf(e -> e.fluid().isSame(fluid) || e.getCapacity(bottle) != 0 || e.getCapacity(jar) != 0);
        ENTRIES.add(entry);
    }

    public static synchronized boolean unregister(Fluid fluid) {
        return fluid != null && ENTRIES.removeIf(e -> e.fluid().isSame(fluid));
    }

    public static List<Entry> all() {
        return List.copyOf(ENTRIES);
    }

    public static Optional<Entry> findByFluid(Fluid fluid) {
        return ENTRIES.stream().filter(e -> e.fluid().isSame(fluid)).findFirst();
    }

    public static Optional<Entry> findByItem(Item item) {
        return ENTRIES.stream().filter(e -> e.getCapacity(item) != 0).findFirst();
    }

    /** A source and its two filled items. Flowing variants resolve to the same entry. */
    public record Entry(Fluid fluid, Item bottle, Item jar) {
        public int getCapacity(Item item) {
            return item == bottle ? BOTTLE_MB : item == jar ? JAR_MB : 0;
        }

        private boolean matches(Entry other) {
            return fluid.isSame(other.fluid) && bottle == other.bottle && jar == other.jar;
        }
    }
}
