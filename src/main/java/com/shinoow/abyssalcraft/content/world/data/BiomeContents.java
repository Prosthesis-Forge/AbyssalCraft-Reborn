package com.shinoow.abyssalcraft.content.world.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.shinoow.abyssalcraft.core.datagen.Json;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

import java.util.Arrays;

/** What grows, lies and spawns in the biomes. */
public final class BiomeContents {

    private static final String[] DARKLANDS =
        {"darklands", "darklands_forest", "darklands_plains", "darklands_hills", "darklands_mountains"};
    private static final String[] WASTELAND = {"abyssal_wastelands", "abyssal_desert", "abyssal_plateau"};
    private static final String[] WASTELAND_AND_SWAMP = {"abyssal_wastelands", "abyssal_desert", "abyssal_plateau", "abyssal_swamp"};
    private static final String[] DREADLANDS = {"dreadlands", "dreadlands_forest", "dreadlands_mountains"};
    private static final String[] DREADLANDS_AND_OCEAN = {"dreadlands", "dreadlands_forest", "dreadlands_mountains", "dreadlands_ocean"};
    private static final String[] OMOTHOL = {"omothol", "omothol_fields", "omothol_shards"};

    private static final String ORES = "underground_ores";
    private static final String LAKES = "lakes";
    private static final String ROCKS = "local_modifications";
    private static final String CAVES = "underground_decoration";
    private static final String STRUCTURES = "surface_structures";
    private static final String PLANTS = "vegetal_decoration";

    private final Datagen.Sink sink;

    private BiomeContents(Datagen.Sink sink) {
        this.sink = sink;
    }

    public static void write(Datagen.Sink sink) {
        BiomeContents contents = new BiomeContents(sink);
        contents.ores();
        contents.landscape();
        contents.creatures();
    }

    private void ores() {
        features("overworld_ores", biomes("#minecraft:is_overworld"), ORES, "ore_nitre", "ore_abyssalnite");
        for (String place : new String[] {"swamp", "ocean", "deep_ocean"}) {
            features("coralium_ore_" + place, biomes("#has_coralium_ore_" + place), ORES, "ore_coralium_" + place);
        }
        features("coralium_infested_swamp_ores", biomes("coralium_infested_swamp"), ORES, "coralium_swamp_ores");
        features("darkstone", biomes(DARKLANDS), ORES, "ore_darkstone");
        features("abyssal_ores", biomes(WASTELAND_AND_SWAMP), ORES, "ore_abyssal_coralium", "ore_abyssal_iron",
            "ore_abyssal_copper", "ore_abyssal_tin", "ore_abyssal_gold", "ore_abyssal_diamond", "ore_abyssal_nitre", "ore_pearlescent_coralium",
            "ore_liquified_coralium");
        features("dreadlands_ores", biomes(DREADLANDS_AND_OCEAN), ORES, "ore_dreadlands_abyssalnite",
            "ore_dreaded_abyssalnite", "ore_elysian_stone");
    }

    private void landscape() {
        features("antimatter_lakes", biomes("coralium_infested_swamp"), LAKES, "lake_liquid_antimatter", "antimatter_crater");
        features("darkstone_outcrops", biomes("darklands", "darklands_forest", "darklands_plains"), ROCKS, "darkstone_outcrop");
        features("darkstone_hills", biomes("darklands_hills"), ROCKS, "darkstone_outcrop_common");
        features("coralium_lakes", biomes("abyssal_swamp"), LAKES, "lake_liquid_coralium");
        features("abyssal_stalagmites", biomes(WASTELAND), STRUCTURES, "abyssal_stalagmite");
        features("abyssal_rock_arches", biomes(WASTELAND_AND_SWAMP), ROCKS, "abyssal_rock_arch");
        features("abyssal_caves", biomes("abyssal_wastelands", "abyssal_desert", "abyssal_plateau", "abyssal_swamp", "coralium_lake"), CAVES,
            "abyssal_cave_stalagmite", "abyssal_cave_stalactite");
        features("abyssal_wasteland_pillars", biomes(WASTELAND), STRUCTURES, "abyssal_wasteland_pillars");
        features("dreadlands_stalagmites", biomes(DREADLANDS_AND_OCEAN), STRUCTURES, "dreadlands_stalagmite", "dreadlands_bone_heap");
        features("dreadlands_ribs", biomes("dreadlands", "dreadlands_ocean"), STRUCTURES, "dreadlands_ribs");
        features("dreadlands_rock_arches", biomes(DREADLANDS), ROCKS, "dreadlands_rock_arch");
        features("dreadlands_pits", biomes("dreadlands", "dreadlands_forest"), LAKES, "dreadlands_muck_pit");
        features("dreadlands_lava_pools", biomes("dreadlands", "dreadlands_ocean"), LAKES, "dreadlands_lava_pool");
        features("dreadlands_caves", biomes(DREADLANDS_AND_OCEAN), CAVES, "dreadlands_cave_stalagmite", "dreadlands_cave_stalactite");
        features("shoggoth_monoliths", biomes("omothol_fields"), STRUCTURES, "shoggoth_monolith");
        features("omothol_shards_monoliths", biomes("omothol_shards"), STRUCTURES, "shoggoth_monolith_rare");
        features("omothol_columns", biomes("omothol", "omothol_fields"), STRUCTURES, "omothol_columns");
        features("dark_realm_rocks", biomes("dark_realm"), ROCKS, "dark_realm_fissure");
        features("dark_realm_relics", biomes("dark_realm"), STRUCTURES, "dark_realm_stalagmite", "dark_realm_columns", "dark_realm_ribs",
            "dark_realm_bone_heap");
        features("dark_realm_caves", biomes("dark_realm"), CAVES, "dark_realm_cave_stalagmite", "dark_realm_cave_stalactite");
        features("abyssal_wasteland_plants", biomes("abyssal_wastelands", "abyssal_swamp"), PLANTS,
            "patch_luminous_thistle", "patch_wastelands_thorn");
        features("dead_corals", biomes("abyssal_swamp"), PLANTS, "patch_dead_coral");
        features("dead_trees", biomes("abyssal_swamp"), PLANTS, "dead_tree");
        features("darklands_trees", biomes("darklands"), PLANTS, "darklands_tree_base");
        features("darklands_forest_trees", biomes("darklands_forest"), PLANTS, "darklands_tree_forest");
        features("darklands_sparse_trees", biomes("darklands_plains", "darklands_hills"), PLANTS, "darklands_tree_sparse");
        features("dreadlands_trees", biomes("dreadlands_forest"), PLANTS, "dreadlands_woods", "patch_crimson_roots");
    }

    private void creatures() {
        spawns("ghouls", biomes("minecraft:plains", "minecraft:desert", "minecraft:taiga", "minecraft:savanna"),
            spawn("ghoul", 1, 1, 3));
        spawns("shoggoths", biomes("dreadlands", "dreadlands_forest", "dreadlands_mountains", "omothol", "omothol_fields",
                "omothol_shards", "dark_realm"),
            spawn("lesser_shoggoth", 3, 1, 1), spawn("shoggoth", 3, 1, 1), spawn("greater_shoggoth", 1, 1, 1));
        spawns("dreadlands_creatures", biomes(DREADLANDS),
            spawn("dreadspawn", 30, 1, 2), spawn("dreadling", 40, 1, 2), spawn("chagarothfist", 2, 1, 1),
            spawn("demon_pig", 5, 1, 2), spawn("demon_cow", 5, 1, 2), spawn("demon_chicken", 5, 1, 2),
            spawn("demon_sheep", 5, 1, 2), spawn("greaterdreadspawn", 5, 1, 1), spawn("dreadguard", 8, 1, 1),
            spawn("lesserdreadbeast", 1, 1, 1), spawn("dreaded_ghoul", 1, 1, 2));
        spawns("dreadlands_golems", biomes("dreadlands"),
            spawn("abyssalnite_golem", 60, 1, 3), spawn("dreaded_abyssalnite_golem", 60, 1, 3));
        spawns("dreadlands_forest_creatures", biomes("dreadlands_forest"),
            spawn("demon_pig", 40, 1, 3), spawn("demon_cow", 40, 1, 3), spawn("demon_chicken", 40, 1, 3),
            spawn("demon_sheep", 40, 1, 3), spawn("dreadspawn", 50, 1, 2));
        spawns("dreadlands_mountains_creatures", biomes("dreadlands_mountains"),
            spawn("dreadling", 40, 1, 3), spawn("dreadguard", 20, 1, 2), spawn("chagarothfist", 25, 1, 2),
            spawn("chagarothspawn", 30, 1, 2));
        spawns("omothol_creatures", biomes(OMOTHOL),
            spawn("remnant", 3, 2, 4), spawn("omothol_ghoul", 1, 1, 2), spawn("jzaharminion", 3, 1, 2),
            spawn("shadowcreature", 18, 1, 4), spawn("shadowmonster", 12, 1, 2), spawn("shadowbeast", 3, 1, 1));
        spawns("dark_realm_creatures", biomes("dark_realm"),
            spawn("shadowcreature", 60, 1, 5), spawn("shadowmonster", 40, 1, 3), spawn("shadowbeast", 10, 1, 1),
            spawn("shadow_ghoul", 1, 1, 1));
    }

    private void features(String id, JsonElement biomes, String step, String... features) {
        sink.json(Datagen.Kind.BIOME_MODIFIER, id, Json.object("type", Datagen.loader("add_features"),
            "biomes", biomes, "features", ids(features), "step", step));
    }

    private void spawns(String id, JsonElement biomes, JsonObject... spawners) {
        sink.json(Datagen.Kind.BIOME_MODIFIER, id, Json.object("type", Datagen.loader("add_spawns"),
            "biomes", biomes, "spawners", Json.array(spawners)));
    }

    private static JsonObject spawn(String creature, int weight, int min, int max) {
        return Json.object("type", Datagen.id(creature), "weight", weight, "minCount", min, "maxCount", max);
    }

    /** Several biomes, or one {@code #tag}. */
    private static JsonElement biomes(String... biomes) {
        return biomes[0].startsWith("#") ? new JsonPrimitive("#" + Datagen.id(biomes[0].substring(1))) : ids(biomes);
    }

    private static JsonArray ids(String... ids) {
        return Json.strings(Arrays.stream(ids).map(Datagen::id).toList());
    }
}
