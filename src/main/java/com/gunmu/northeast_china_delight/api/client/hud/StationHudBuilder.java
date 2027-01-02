package com.gunmu.northeast_china_delight.api.client.hud;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * 零 GC 单实例复用的准星 HUD 内容构建器。每帧渲染前调用 {@link #reset()}。
 */
public final class StationHudBuilder {
    public enum EntryType {
        HEADER,
        STATUS_LINE,
        PROGRESS_BAR,
        CYCLING_ICON_ROW,
        ICON_STRIP
    }

    public static final class Entry {
        public EntryType type;
        public ItemStack icon = ItemStack.EMPTY;
        @Nullable
        public Component text;
        public int color;
        public float progress;
        public List<ItemStack> cyclingIcons = List.of();
        public List<List<ItemStack>> iconGroups = List.of();

        void clear() {
            type = null;
            icon = ItemStack.EMPTY;
            text = null;
            color = 0xFFFFFFFF;
            progress = 0.0F;
            cyclingIcons = List.of();
            iconGroups = List.of();
        }
    }

    private final List<Entry> entries = new ArrayList<>(8);
    private int count;

    public void reset() {
        for (int i = 0; i < count; i++) {
            entries.get(i).clear();
        }
        count = 0;
    }

    public boolean isEmpty() {
        return count == 0;
    }

    public int size() {
        return count;
    }

    public Entry get(int index) {
        return entries.get(index);
    }

    public StationHudBuilder header(ItemStack icon, Component title) {
        Entry e = next();
        e.type = EntryType.HEADER;
        e.icon = icon;
        e.text = title;
        e.color = 0xFFFFFFFF;
        return this;
    }

    public StationHudBuilder statusLine(Component text, int argb) {
        Entry e = next();
        e.type = EntryType.STATUS_LINE;
        e.text = text;
        e.color = argb;
        return this;
    }

    public StationHudBuilder progressBar(float progress, int argb) {
        Entry e = next();
        e.type = EntryType.PROGRESS_BAR;
        e.progress = progress;
        e.color = argb;
        return this;
    }

    public StationHudBuilder cyclingIconRow(@Nullable Component label, List<ItemStack> candidates) {
        if (candidates == null || candidates.isEmpty()) {
            return this;
        }
        Entry e = next();
        e.type = EntryType.CYCLING_ICON_ROW;
        e.text = label;
        e.color = 0xFFE6DDD2;
        e.cyclingIcons = candidates;
        return this;
    }

    public StationHudBuilder iconStrip(@Nullable Component label, List<List<ItemStack>> groups) {
        if (groups == null || groups.isEmpty()) {
            return this;
        }
        Entry e = next();
        e.type = EntryType.ICON_STRIP;
        e.text = label;
        e.color = 0xFFD6CBBF;
        e.iconGroups = groups;
        return this;
    }

    private Entry next() {
        if (count >= entries.size()) {
            entries.add(new Entry());
        }
        Entry e = entries.get(count++);
        e.clear();
        return e;
    }
}
