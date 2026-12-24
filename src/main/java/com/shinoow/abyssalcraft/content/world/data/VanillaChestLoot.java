package com.shinoow.abyssalcraft.content.world.data;

import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import com.shinoow.abyssalcraft.core.datagen.Json;
import com.shinoow.abyssalcraft.core.datagen.Loot;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;
import com.shinoow.abyssalcraft.platform.world.content.AddedLoot;

/** Writes what the mod adds to the chests of vanilla structures. */
public final class VanillaChestLoot {

    private static final String FOLDER = "chests/vanilla/";

    private final Datagen.Sink sink;
    private final List<String> modifiers = new ArrayList<>();

    private VanillaChestLoot(Datagen.Sink sink) {
        this.sink = sink;
    }

    public static void write(Datagen.Sink sink) {
        VanillaChestLoot loot = new VanillaChestLoot(sink);
        loot.add("spawn_bonus_chest", stack("darklands_oak_log", 10, 3), stack("darkstone_axe", 3, 1),
            stack("darkstone_pickaxe", 3, 1), stack("darkstone_shovel", 2, 1), stack("darkstone_sword", 2, 1),
            stack("cobblestone_upgrade_kit", 2, 2));
        loot.add("simple_dungeon", with(materials(), with(shadows(), stack("coralium_gem", 8, 5), stack("mre", 5, 1))));
        for (String chest : List.of("abandoned_mineshaft", "desert_pyramid", "stronghold_corridor")) {
            loot.add(chest, with(materials(), shadows()));
        }
        loot.add("village/village_weaponsmith", with(materials(), stack("cobblestone_upgrade_kit", 10, 2),
            stack("iron_upgrade_kit", 7, 2), stack("gold_upgrade_kit", 4, 2), stack("diamond_upgrade_kit", 1, 2),
            stack("abyssalnite_pickaxe", 2, 1), stack("abyssalnite_helmet", 2, 1), stack("abyssalnite_chestplate", 2, 1),
            stack("abyssalnite_leggings", 2, 1), stack("abyssalnite_boots", 2, 1),
            stack("refined_coralium_pickaxe", 1, 1), stack("oblivion_catalyst", 1, 1)));
        sink.json(Datagen.Kind.LOOT_MODIFIER, Datagen.loader("global_loot_modifiers"),
            Json.object("replace", false, "entries", Json.strings(loot.modifiers)));
    }

    private void add(String chest, JsonObject... stacks) {
        String table = FOLDER + chest;
        JsonObject pool = Loot.pool(stacks);
        pool.add("rolls", Loot.between(1, 3));
        sink.json(Datagen.Kind.LOOT_TABLE, table, Loot.table("minecraft:chest", pool));
        JsonObject inChest = Json.object("condition", Datagen.loader("loot_table_id"), "loot_table_id", "minecraft:chests/" + chest);
        sink.json(Datagen.Kind.LOOT_MODIFIER, table, Json.object("type", Datagen.id(AddedLoot.TYPE),
            "conditions", Json.array(inChest), "table", Datagen.id(table)));
        modifiers.add(Datagen.id(table));
    }

    private static JsonObject[] materials() {
        return new JsonObject[] {stack("crystal_zinc", 8, 5), stack("minecraft:copper_ingot", 7, 5), stack("tin_ingot", 7, 5),
            stack("abyssalnite_ingot", 3, 3), stack("refined_coralium_ingot", 1, 1)};
    }

    private static JsonObject[] shadows() {
        return new JsonObject[] {stack("shadow_fragment", 8, 10), stack("shadow_shard", 5, 6), stack("shadow_gem", 3, 3)};
    }

    private static JsonObject[] with(JsonObject[] stacks, JsonObject... more) {
        return Stream.of(stacks, more).flatMap(Arrays::stream).toArray(JsonObject[]::new);
    }

    private static JsonObject stack(String item, int weight, int max) {
        JsonObject stack = max == 1 ? Loot.item(item) : Loot.item(item, Loot.count(1, max));
        stack.addProperty("weight", weight);
        return stack;
    }
}
