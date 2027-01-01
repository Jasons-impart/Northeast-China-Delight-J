package com.gunmu.northeast_china_delight.api.mechanic;

import com.gunmu.northeast_china_delight.api.NcdTags;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/** Thread-safe extension point for vat seals. Predicates must be side-effect free and thread-safe. */
public final class VatSealRegistry {
    public enum SealKind {
        STONE,
        CLOTH
    }

    private record Rule(SealKind kind, Predicate<ItemStack> predicate) {
    }

    private static final ConcurrentHashMap<ResourceLocation, Rule> RULES = new ConcurrentHashMap<>();

    private VatSealRegistry() {
    }

    /** Registers or replaces a stone-seal rule under {@code id}. Always returns true for reload compatibility. */
    public static boolean register(ResourceLocation id, Predicate<ItemStack> predicate) {
        return register(id, SealKind.STONE, predicate);
    }

    /** Registers or replaces a seal rule with an explicit {@link SealKind}. */
    public static boolean register(ResourceLocation id, SealKind kind, Predicate<ItemStack> predicate) {
        RULES.put(Objects.requireNonNull(id), new Rule(Objects.requireNonNull(kind), Objects.requireNonNull(predicate)));
        return true;
    }

    public static boolean unregister(ResourceLocation id) {
        return id != null && RULES.remove(id) != null;
    }

    public static Optional<SealKind> findKind(ItemStack stack) {
        if (stack.isEmpty()) {
            return Optional.empty();
        }
        for (Rule rule : RULES.values()) {
            if (rule.predicate().test(stack)) {
                return Optional.of(rule.kind());
            }
        }
        return Optional.empty();
    }

    public static boolean isSeal(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return findKind(stack).isPresent() || stack.is(NcdTags.VAT_SEALS);
    }
}
