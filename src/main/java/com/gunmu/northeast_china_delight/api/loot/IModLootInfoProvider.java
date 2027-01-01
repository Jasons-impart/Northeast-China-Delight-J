package com.gunmu.northeast_china_delight.api.loot;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/** Immutable descriptions, evaluated after item registration. Each roll is independent. */
public interface IModLootInfoProvider {
    List<LootItemCondition> conditions();

    /** A filter contributes a removal rule instead of a synthetic item pool. */
    default Optional<Predicate<ItemStack>> chestRemoval() {
        return Optional.empty();
    }

    default List<Table> tables() {
        return List.of();
    }

    enum Mode { WEIGHTED, REPLACE_FISH, SHUFFLED_PER_ITEM }

    record Entry(Item item, int weight, int min, int max) {
        public Entry(Item item, int weight) {
            this(item, weight, 1, 1);
        }
    }

    /** REPLACE_FISH selects one habitat. SHUFFLED_PER_ITEM rolls per candidate until the cap. */
    record Table(String name, List<Entry> entries, List<Float> rolls, Mode mode, float lootingBonus,
                 int maxKinds, Map<Item, Item> whenBurning) {
        public Table {
            entries = List.copyOf(entries);
            rolls = List.copyOf(rolls);
            whenBurning = Map.copyOf(whenBurning);
        }

        public Table(String name, List<Entry> entries) {
            this(name, entries, List.of(1.0F));
        }

        public Table(String name, List<Entry> entries, List<Float> rolls) {
            this(name, entries, rolls, Mode.WEIGHTED, 0, 1, Map.of());
        }

        public int total() {
            return entries.stream().mapToInt(Entry::weight).sum();
        }
    }
}
