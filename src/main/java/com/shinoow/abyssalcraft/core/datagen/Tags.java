package com.shinoow.abyssalcraft.core.datagen;

import com.shinoow.abyssalcraft.platform.datagen.Datagen;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Collects the tags of blocks, items, creatures and liquids. Several modules may add to one tag, so the files are written
 * at the end. An entry is an id or a {@code #tag}.
 */
public final class Tags {

    private final Map<String, Set<String>> blocks = new LinkedHashMap<>();
    private final Map<String, Set<String>> items = new LinkedHashMap<>();
    private final Map<String, Set<String>> entities = new LinkedHashMap<>();
    private final Map<String, Set<String>> fluids = new LinkedHashMap<>();

    public void block(String tag, String... entries) {
        add(blocks, tag, List.of(entries));
    }

    public void item(String tag, String... entries) {
        add(items, tag, List.of(entries));
    }

    public void entity(String tag, String... entries) {
        add(entities, tag, List.of(entries));
    }

    public void fluid(String tag, Collection<String> entries) {
        add(fluids, tag, entries);
    }

    /** The same entries for the blocks and for their items. */
    public void both(String tag, String... entries) {
        block(tag, entries);
        item(tag, entries);
    }

    /** Blocks that are mined with a pickaxe of at least the given level. */
    public void pickaxe(int level, String... entries) {
        pickaxe(level, List.of(entries));
    }

    public void pickaxe(int level, Collection<String> entries) {
        add(blocks, "minecraft:mineable/pickaxe", entries);
        if (level > 0) add(blocks, Datagen.toolLevelTag(level), entries);
    }

    private static void add(Map<String, Set<String>> tags, String tag, Collection<String> entries) {
        Set<String> values = tags.computeIfAbsent(Datagen.id(tag), id -> new LinkedHashSet<>());
        for (String entry : entries) {
            values.add(entry.startsWith("#") ? "#" + Datagen.id(entry.substring(1)) : Datagen.id(entry));
        }
    }

    public void write(Datagen.Sink sink) {
        Datagen.toolTierTags(this::block);
        blocks.forEach((tag, values) -> write(sink, Datagen.Kind.BLOCK_TAG, tag, values));
        items.forEach((tag, values) -> write(sink, Datagen.Kind.ITEM_TAG, tag, values));
        entities.forEach((tag, values) -> write(sink, Datagen.Kind.ENTITY_TAG, tag, values));
        fluids.forEach((tag, values) -> write(sink, Datagen.Kind.FLUID_TAG, tag, values));
    }

    private static void write(Datagen.Sink sink, Datagen.Kind kind, String tag, Set<String> values) {
        sink.json(kind, tag, Json.object("values", Json.strings(values)));
    }
}
