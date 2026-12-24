package com.shinoow.abyssalcraft.dev.validation;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import com.shinoow.abyssalcraft.content.world.WorldgenConfigGate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import com.shinoow.abyssalcraft.platform.ACRef;

/** Fail-closed resource, registry and placement fixture for config-owned world generation. */
public final class WorldgenResourceAudit {

    private static final Map<String, String> NATURAL_FEATURES = Map.ofEntries(
        Map.entry("abyssal_stalagmite", "abyssal_stalagmite"),
        Map.entry("abyssal_wasteland_pillars", "abyssal_wasteland_pillars"),
        Map.entry("abyssal_wasteland_plants", "abyssal_wasteland_plants"),
        Map.entry("coralium_swamp_ores", "coralium_swamp_ores"),
        Map.entry("darklands_tree_base", "darklands_tree"),
        Map.entry("darklands_tree_forest", "darklands_tree"),
        Map.entry("darklands_tree_sparse", "darklands_tree"),
        Map.entry("dead_tree", "dead_tree"),
        Map.entry("dreadlands_stalagmite", "dreadlands_stalagmite"),
        Map.entry("dreadlands_tree", "dreadlands_tree"),
        Map.entry("lake_liquid_antimatter", "lake_liquid_antimatter"),
        Map.entry("lake_liquid_coralium", "lake_liquid_coralium"),
        Map.entry("mini_pillar", "mini_pillar"),
        Map.entry("ore_coralium_deep_ocean", "ore_coralium_deep_ocean"),
        Map.entry("ore_coralium_ocean", "ore_coralium_ocean"),
        Map.entry("ore_coralium_swamp", "ore_coralium_swamp"),
        Map.entry("ore_abyssal_coralium", "ore_abyssal_coralium"),
        Map.entry("ore_abyssal_diamond", "ore_abyssal_diamond"),
        Map.entry("ore_abyssal_gold", "ore_abyssal_gold"),
        Map.entry("ore_abyssal_iron", "ore_abyssal_iron"),
        Map.entry("ore_abyssal_nitre", "ore_abyssal_nitre"),
        Map.entry("ore_abyssalnite", "ore_abyssalnite"),
        Map.entry("ore_dreaded_abyssalnite", "ore_dreaded_abyssalnite"),
        Map.entry("ore_dreadlands_abyssalnite", "ore_dreadlands_abyssalnite"),
        Map.entry("ore_elysian_stone", "ore_elysian_stone"),
        Map.entry("ore_liquified_coralium", "ore_liquified_coralium"),
        Map.entry("ore_nitre", "ore_nitre"),
        Map.entry("ore_pearlescent_coralium", "ore_pearlescent_coralium"),
        Map.entry("shoggoth_monolith", "shoggoth_monolith"));
    private static final Map<String, String> ORES = Map.ofEntries(
        Map.entry("ore_nitre", "nitre_ore"),
        Map.entry("ore_abyssalnite", "abyssalnite_ore"),
        Map.entry("ore_abyssal_coralium", "abyssal_coralium_ore"),
        Map.entry("ore_dreadlands_abyssalnite", "dreadlands_abyssalnite_ore"),
        Map.entry("ore_dreaded_abyssalnite", "dreaded_abyssalnite_ore"),
        Map.entry("ore_abyssal_iron", "abyssal_iron_ore"),
        Map.entry("ore_abyssal_gold", "abyssal_gold_ore"),
        Map.entry("ore_abyssal_diamond", "abyssal_diamond_ore"),
        Map.entry("ore_abyssal_nitre", "abyssal_nitre_ore"),
        Map.entry("ore_pearlescent_coralium", "pearlescent_coralium_ore"),
        Map.entry("ore_liquified_coralium", "liquified_coralium_ore"),
        Map.entry("ore_elysian_stone", "elysian_stone"));
    private static final List<String> MODIFIERS = List.of(
        "feature_abyssal_ores", "feature_abyssal_stalagmite", "feature_abyssal_wasteland_pillars",
        "feature_abyssal_wasteland_plants", "feature_coralium_infested_swamp_antimatter",
        "feature_coralium_infested_swamp_ores", "feature_darklands_tree_base",
        "feature_darklands_tree_forest", "feature_darklands_tree_sparse", "feature_dead_tree",
        "feature_dreadlands_ores", "feature_dreadlands_stalagmite", "feature_dreadlands_tree",
        "feature_lake_liquid_coralium", "feature_overworld_coralium_deep_ocean",
        "feature_overworld_coralium_ocean", "feature_overworld_coralium_swamp",
        "feature_shoggoth_monolith", "feature_world_ores");
    private static final Set<String> BIOME_OWNED_FEATURES = Set.of("mini_pillar");
    private static final Map<String, String> CARVERS = Map.of(
        "abyssal_cave", "minecraft:cave",
        "abyssal_ravine", "minecraft:canyon",
        "dreadlands_cave", "minecraft:nether_cave",
        "dreadlands_overworld_cave", "minecraft:cave",
        "dreadlands_ravine", "minecraft:canyon");
    private static final List<String> BIOMES = List.of(
        "abyssal_desert", "abyssal_plateau", "abyssal_swamp", "abyssal_wastelands",
        "coralium_infested_swamp", "coralium_lake", "dark_realm", "darklands",
        "darklands_forest", "darklands_hills", "darklands_mountains", "darklands_plains",
        "dreadlands", "dreadlands_forest", "dreadlands_mountains", "dreadlands_ocean",
        "mini", "omothol", "purged");
    private static final List<String> DIMENSIONS = List.of(
        "abyssal_wasteland", "dark_realm", "dreadlands", "mini", "omothol");
    private static final Map<String, String> NATURAL_STRUCTURES = Map.ofEntries(
        Map.entry("abyruin", "abyruin"),
        Map.entry("abyssal_stronghold", "abyssal_stronghold"),
        Map.entry("chagaroth_lair", "chagaroth_lair"),
        Map.entry("dark_ritual_grounds", "dark_ritual_grounds"),
        Map.entry("dark_shrine", "dark_shrine"),
        Map.entry("dreadlands_mineshaft", "dreadlands_mineshaft"),
        Map.entry("graveyard", "graveyard"),
        Map.entry("omothol_city", "omothol"),
        Map.entry("omothol_storage", "omothol"),
        Map.entry("omothol_temple", "omothol"),
        Map.entry("omothol_tower", "omothol"),
        Map.entry("shoggoth_pit", "shoggoth_pit"),
        Map.entry("shoggoth_pit_river", "shoggoth_pit_river"));
    private static final List<String> ABYSSAL_WASTELAND_BIOMES = List.of(
        "abyssal_wastelands", "abyssal_swamp", "abyssal_desert", "abyssal_plateau", "coralium_lake");
    private static final List<String> ABYSSAL_WASTELAND_MONSTERS = List.of(
        "minecraft:zombie", "minecraft:skeleton", "abyssalcraft:depths_ghoul",
        "abyssalcraft:abyssalzombie", "abyssalcraft:gskeleton", "abyssalcraft:dragonminion",
        "abyssalcraft:lesser_shoggoth", "abyssalcraft:shoggoth", "abyssalcraft:greater_shoggoth");
    private static final Set<String> DARK_SHRINE_BIOMES = Set.of(
        "abyssalcraft:darklands", "abyssalcraft:darklands_forest",
        "abyssalcraft:darklands_plains", "abyssalcraft:darklands_hills",
        "abyssalcraft:darklands_mountains",
        "abyssalcraft:dark_realm", "minecraft:plains", "minecraft:forest", "minecraft:swamp",
        "minecraft:desert", "minecraft:snowy_slopes", "minecraft:snowy_plains",
        "minecraft:dark_forest", "minecraft:birch_forest", "minecraft:taiga");

    private WorldgenResourceAudit() {}

    public static void validate() {
        for (Map.Entry<String, String> feature : NATURAL_FEATURES.entrySet()) {
            readJson("worldgen/configured_feature/" + feature.getValue() + ".json");
            JsonObject placed = readJson("worldgen/placed_feature/" + feature.getKey() + ".json");
            require(ACRef.id(feature.getValue()).toString().equals(placed.get("feature").getAsString()),
                "placed feature does not reference its configured feature: " + feature.getKey());
        }
        for (String block : ORES.values()) {
            ResourceLocation id = ACRef.id(block);
            require(BuiltInRegistries.BLOCK.containsKey(id), "worldgen references unregistered block " + id);
        }
        validateOres();
        validateBiomeOwnedFeaturesAndCarvers();
        validateDimensions();
        validateLoaderPlacement("forge");
        validateLoaderPlacement("neoforge");
        validateLoaderParity();
        validateAbyssalWastelandSpawns();
        validateLegacyEcology();
        validateTerrainDensityGuards();
        for (Map.Entry<String, String> structure : NATURAL_STRUCTURES.entrySet()) {
            validateStructure(structure.getKey(), structure.getValue());
        }
        readJson("worldgen/structure/ethaxium_house.json");
        readJson("worldgen/structure/jzahar_temple.json");
        requireMissingResource("worldgen/structure_set/ethaxium_house.json");
        requireMissingResource("worldgen/structure_set/jzahar_temple.json");
        validateDarkShrinePlacement();
        validateDarklandsCompanionPlacement();
        validateShoggothPlacement("shoggoth_pit");
        validateShoggothPlacement("shoggoth_pit_river");
        System.out.printf("RR_WORLD_RESOURCE_AUDIT_OK naturalFeatures=%d ores=%d modifiers=%d loaders=2 carvers=%d biomes=%d dimensions=%d naturalStructures=%d biomeSpawns=5x10 legacyEcology=3 terrainBounds=2%n",
            NATURAL_FEATURES.size(), ORES.size(), MODIFIERS.size(), CARVERS.size(), BIOMES.size(),
            DIMENSIONS.size(), NATURAL_STRUCTURES.size());
    }

    private static void validateLoaderPlacement(String loader) {
        Map<String, Integer> placements = new HashMap<>();
        for (String modifier : MODIFIERS) {
            JsonObject json = readJson(loader + "/biome_modifier/" + modifier + ".json");
            require((loader + ":add_features").equals(json.get("type").getAsString()),
                loader + " biome modifier has a non-data feature type: " + modifier);
            require(json.has("biomes") && json.has("step"),
                loader + " biome modifier is missing its biome or generation step: " + modifier);
            JsonElement features = json.get("features");
            require(features != null, loader + " biome modifier has no placed features: " + modifier);
            if (features.isJsonArray()) {
                for (JsonElement feature : features.getAsJsonArray()) {
                    placements.merge(feature.getAsString(), 1, Integer::sum);
                }
            } else {
                placements.merge(features.getAsString(), 1, Integer::sum);
            }
        }
        Set<String> expected = new HashSet<>();
        for (String id : NATURAL_FEATURES.keySet()) {
            if (!BIOME_OWNED_FEATURES.contains(id)) expected.add(ACRef.id(id).toString());
        }
        require(placements.keySet().equals(expected),
            loader + " natural feature closure changed: " + placements.keySet());
        for (Map.Entry<String, Integer> placement : placements.entrySet()) {
            require(placement.getValue() == 1,
                loader + " placed feature is injected more than once: " + placement.getKey());
        }
    }

    private static void validateLoaderParity() {
        for (String modifier : MODIFIERS) {
            JsonObject forge = readJson("forge/biome_modifier/" + modifier + ".json");
            JsonObject neoforge = readJson("neoforge/biome_modifier/" + modifier + ".json");
            for (String field : List.of("biomes", "features", "step")) {
                require(forge.get(field).equals(neoforge.get(field)),
                    "loader biome modifier mismatch for " + modifier + " field " + field);
            }
        }
    }

    private static void validateOres() {
        for (Map.Entry<String, String> ore : ORES.entrySet()) {
            JsonObject configured = readJson("worldgen/configured_feature/" + ore.getKey() + ".json");
            require("minecraft:ore".equals(configured.get("type").getAsString()),
                ore.getKey() + " must use the vanilla data-driven ore feature");
            JsonArray targets = configured.getAsJsonObject("config").getAsJsonArray("targets");
            require(targets != null && !targets.isEmpty(), ore.getKey() + " has no replacement target");
            boolean producesExpectedBlock = false;
            for (JsonElement target : targets) {
                JsonObject state = target.getAsJsonObject().getAsJsonObject("state");
                producesExpectedBlock |= state != null
                    && ACRef.id(ore.getValue()).toString().equals(state.get("Name").getAsString());
            }
            require(producesExpectedBlock,
                ore.getKey() + " does not produce " + ACRef.id(ore.getValue()));

            JsonArray placement = readJson("worldgen/placed_feature/" + ore.getKey() + ".json")
                .getAsJsonArray("placement");
            Set<String> placementTypes = new HashSet<>();
            for (JsonElement element : placement) {
                placementTypes.add(element.getAsJsonObject().get("type").getAsString());
            }
            require(placementTypes.containsAll(Set.of("minecraft:count", "minecraft:in_square",
                    "minecraft:height_range", "minecraft:biome")),
                ore.getKey() + " is missing a modern placed-feature modifier: " + placementTypes);
        }
        validateConfiguredCoraliumPass("coralium_swamp_ores", 1, 0, true);
        validateConfiguredCoraliumPass("ore_coralium_swamp", 2, 0, false);
        validateConfiguredCoraliumPass("ore_coralium_ocean", 1, 0, false);
        validateConfiguredCoraliumPass("ore_coralium_deep_ocean", 1, -20, false);
    }

    private static void validateConfiguredCoraliumPass(String id, int attemptDivisor,
                                                         int yOffset, boolean replaceExistingOres) {
        JsonObject configured = readJson("worldgen/configured_feature/" + id + ".json");
        require("abyssalcraft:coralium_swamp_ores".equals(configured.get("type").getAsString()),
            id + " must use the configurable Coralium ore feature");
        JsonObject config = configured.getAsJsonObject("config");
        require(config.get("attempt_divisor").getAsInt() == attemptDivisor
                && config.get("y_offset").getAsInt() == yOffset
                && config.get("replace_existing_ores").getAsBoolean() == replaceExistingOres,
            id + " Coralium ore parameters changed");
        JsonArray placement = readJson("worldgen/placed_feature/" + id + ".json")
            .getAsJsonArray("placement");
        require(placement.size() == 1
                && "minecraft:biome".equals(placement.get(0).getAsJsonObject().get("type").getAsString()),
            id + " must remain a biome-checked placed feature");
    }

    private static void validateBiomeOwnedFeaturesAndCarvers() {
        StringBuilder biomeData = new StringBuilder();
        for (String biome : BIOMES) {
            JsonObject json = readJson("worldgen/biome/" + biome + ".json");
            require(json.has("carvers") && json.has("features"),
                "worldgen biome is missing carvers or features: " + biome);
            biomeData.append(json);
        }
        for (String feature : BIOME_OWNED_FEATURES) {
            require(biomeData.indexOf(ACRef.id(feature).toString()) >= 0,
                "biome-owned placed feature is not referenced: " + feature);
        }
        for (Map.Entry<String, String> carver : CARVERS.entrySet()) {
            JsonObject configured = readJson("worldgen/configured_carver/" + carver.getKey() + ".json");
            require(carver.getValue().equals(configured.get("type").getAsString()),
                "configured carver type changed: " + carver.getKey());
            require(biomeData.indexOf(ACRef.id(carver.getKey()).toString()) >= 0,
                "configured carver is not referenced by a biome: " + carver.getKey());
        }
    }

    private static void validateDimensions() {
        for (String dimension : DIMENSIONS) {
            readJson("dimension_type/" + dimension + ".json");
            readJson("worldgen/noise_settings/" + dimension + ".json");
            JsonObject generator = readJson("dimension/" + dimension + ".json").getAsJsonObject("generator");
            require("minecraft:noise".equals(generator.get("type").getAsString()),
                "dimension does not use the data-driven noise generator: " + dimension);
            require(ACRef.id(dimension).toString().equals(generator.get("settings").getAsString()),
                "dimension does not reference its noise settings: " + dimension);
        }
    }

    private static void validateStructure(String id, String biomeTag) {
        JsonObject structure = readJson("worldgen/structure/" + id + ".json");
        require(("#" + ACRef.id("has_structure/" + biomeTag)).equals(structure.get("biomes").getAsString()),
            "structure does not reference its biome tag: " + id);
        JsonArray structures = readJson("worldgen/structure_set/" + id + ".json")
            .getAsJsonArray("structures");
        require(structures.size() == 1
                && ACRef.id(id).toString().equals(structures.get(0).getAsJsonObject()
                    .get("structure").getAsString()),
            "structure set does not reference exactly its structure: " + id);
        readJson("tags/worldgen/biome/has_structure/" + biomeTag + ".json");
    }

    private static void validateDarkShrinePlacement() {
        JsonObject structure = readJson("worldgen/structure/dark_shrine.json");
        JsonObject placement = readJson("worldgen/structure_set/dark_shrine.json")
            .getAsJsonObject("placement");
        require("none".equals(structure.get("terrain_adaptation").getAsString()),
            "Dark Shrine must preserve the template terrain without beard adaptation");
        require(placement.get("spacing").getAsInt() == 1
            && placement.get("separation").getAsInt() == 0,
            "Dark Shrine must expose every chunk to its legacy probability gate");

        Set<String> actualBiomes = new HashSet<>();
        for (JsonElement value : readJson("tags/worldgen/biome/has_structure/dark_shrine.json")
            .getAsJsonArray("values")) {
            actualBiomes.add(value.isJsonPrimitive() ? value.getAsString()
                : value.getAsJsonObject().get("id").getAsString());
        }
        require(actualBiomes.equals(DARK_SHRINE_BIOMES),
            "Dark Shrine legacy biome mapping changed: " + actualBiomes);

        require(WorldgenConfigGate.passesDarklandsRate(10, () -> 0)
            && WorldgenConfigGate.passesDarklandsRate(10, () -> 10)
            && !WorldgenConfigGate.passesDarklandsRate(10, () -> 9)
            && !WorldgenConfigGate.passesDarklandsRate(0, () -> 0),
            "Darklands configured-rate gate changed");
        require(WorldgenConfigGate.passesLegacyStructureChance(() -> 0.0D)
            && WorldgenConfigGate.passesLegacyStructureChance(() -> 0.029999D)
            && !WorldgenConfigGate.passesLegacyStructureChance(() -> 0.03D),
            "Darklands structure chance must remain the legacy strict 3 percent gate");
    }

    private static void validateDarklandsCompanionPlacement() {
        JsonObject structure = readJson("worldgen/structure/dark_ritual_grounds.json");
        JsonObject placement = readJson("worldgen/structure_set/dark_ritual_grounds.json")
            .getAsJsonObject("placement");
        require("none".equals(structure.get("terrain_adaptation").getAsString())
            && placement.get("spacing").getAsInt() == 1
            && placement.get("separation").getAsInt() == 0,
            "Darklands companion structures must use per-chunk legacy placement without terrain adaptation");
        require(com.shinoow.abyssalcraft.content.world.structure.LegacyStructureLayout.ALL_DARKLANDS_STRUCTURES.size() == 11
            && com.shinoow.abyssalcraft.content.world.structure.LegacyStructureLayout.DARKLANDS_SHRINES.size() == 5
            && com.shinoow.abyssalcraft.content.world.structure.LegacyStructureLayout.DARKLANDS_RITUAL_GROUNDS.size() == 2
            && com.shinoow.abyssalcraft.content.world.structure.LegacyStructureLayout.DARKLANDS_HOUSES.size() == 2
            && com.shinoow.abyssalcraft.content.world.structure.LegacyStructureLayout.DARKLANDS_MISC.size() == 2,
            "Darklands legacy structure pools no longer match the 1.12.2 generator");
    }

    private static void validateShoggothPlacement(String id) {
        JsonObject placement = readJson("worldgen/structure_set/" + id + ".json")
            .getAsJsonObject("placement");
        JsonArray targets = readJson("tags/worldgen/structure/" + id + ".json")
            .getAsJsonArray("values");
        require(placement.get("spacing").getAsInt() == 1
            && placement.get("separation").getAsInt() == 0,
            id + " must expose every chunk to the bounded config placement grid");
        require(targets.size() == 1 && ACRef.id(id).toString().equals(targets.get(0).getAsString()),
            id + " locator tag does not resolve exactly one structure");
        require(WorldgenConfigGate.lairChunkInterval(35, 100) == 7
            && WorldgenConfigGate.passesLairPlacement(35, 100, 14, -7)
            && !WorldgenConfigGate.passesLairPlacement(35, 100, 13, -7)
            && !WorldgenConfigGate.passesLairPlacement(0, 100, 14, -7),
            "Shoggoth Lair default placement grid changed");
    }

    private static void validateAbyssalWastelandSpawns() {
        for (String biome : ABYSSAL_WASTELAND_BIOMES) {
            JsonObject spawners = readJson("worldgen/biome/" + biome + ".json").getAsJsonObject("spawners");
            JsonArray monsters = spawners.getAsJsonArray("monster");
            JsonArray waterCreatures = spawners.getAsJsonArray("water_creature");
            require(monsters.size() == ABYSSAL_WASTELAND_MONSTERS.size(),
                biome + " monster spawner count changed: " + monsters.size());
            for (String entity : ABYSSAL_WASTELAND_MONSTERS) {
                require(hasSpawner(monsters, entity), biome + " is missing monster spawner " + entity);
            }
            require(waterCreatures.size() == 1 && hasSpawner(waterCreatures, "abyssalcraft:coraliumsquid"),
                biome + " must contain exactly one Coralium Squid spawner");
        }
        for (String loader : List.of("forge", "neoforge")) {
            String shoggothModifier = readResource(loader + "/biome_modifier/spawn_shoggoth.json");
            for (String biome : ABYSSAL_WASTELAND_BIOMES) {
                require(!shoggothModifier.contains(ACRef.id(biome).toString()),
                    loader + " Shoggoth modifier duplicates biome-owned spawns for " + biome);
            }
            requireMissingResource(loader + "/biome_modifier/spawn_abyssal_wasteland.json");
            requireMissingResource(loader + "/biome_modifier/spawn_coralium_squid.json");
            requireMissingResource(loader + "/biome_modifier/feature_chains.json");
        }
        requireMissingResource("worldgen/configured_feature/chains.json");
        requireMissingResource("worldgen/placed_feature/chains.json");
        JsonObject pillars = readJson("worldgen/configured_feature/abyssal_wasteland_pillars.json");
        require("abyssalcraft:chains".equals(pillars.get("type").getAsString()),
            "Abyssal Wasteland pillar toggle must own the sole Chains feature");
    }

    private static boolean hasSpawner(JsonArray spawners, String entity) {
        for (JsonElement element : spawners) {
            if (entity.equals(element.getAsJsonObject().get("type").getAsString())) return true;
        }
        return false;
    }

    private static void validateLegacyEcology() {
        for (String biome : List.of("darklands", "darklands_forest", "darklands_hills",
                "darklands_mountains", "darklands_plains")) {
            JsonArray creatures = readJson("worldgen/biome/" + biome + ".json")
                .getAsJsonObject("spawners").getAsJsonArray("creature");
            requireSpawner(creatures, "minecraft:sheep", 12, 4, 4, biome);
            requireSpawner(creatures, "minecraft:pig", 10, 4, 4, biome);
            requireSpawner(creatures, "minecraft:chicken", 10, 4, 4, biome);
            requireSpawner(creatures, "minecraft:cow", 8, 4, 4, biome);
        }
        JsonObject elysian = readJson("worldgen/configured_feature/ore_elysian_stone.json")
            .getAsJsonObject("config");
        require(elysian.get("size").getAsInt() == 24, "Elysian Stone vein size changed");
        JsonObject elysianPlacement = readJson("worldgen/placed_feature/ore_elysian_stone.json");
        require(elysianPlacement.getAsJsonArray("placement").get(0).getAsJsonObject()
            .get("count").getAsInt() == 7, "Elysian Stone attempts per chunk changed");
        for (String loader : List.of("forge", "neoforge")) {
            String plants = readResource(loader + "/biome_modifier/feature_abyssal_wasteland_plants.json");
            require(plants.contains("abyssalcraft:abyssal_wastelands")
                && plants.contains("abyssalcraft:abyssal_swamp")
                && !plants.contains("abyssalcraft:abyssal_desert")
                && !plants.contains("abyssalcraft:abyssal_plateau"),
                loader + " Wasteland plants do not match legacy barren biome rules");
        }
    }

    private static void requireSpawner(JsonArray spawners, String entity, int weight,
                                       int minimum, int maximum, String biome) {
        for (JsonElement element : spawners) {
            JsonObject spawner = element.getAsJsonObject();
            if (entity.equals(spawner.get("type").getAsString())) {
                require(spawner.get("weight").getAsInt() == weight
                    && spawner.get("minCount").getAsInt() == minimum
                    && spawner.get("maxCount").getAsInt() == maximum,
                    biome + " has incorrect inherited creature parameters for " + entity);
                return;
            }
        }
        throw new IllegalStateException(biome + " is missing inherited creature " + entity);
    }

    private static void validateTerrainDensityGuards() {
        JsonObject wasteland = readJson("worldgen/noise_settings/abyssal_wasteland.json")
            .getAsJsonObject("noise_router").getAsJsonObject("final_density");
        require("minecraft:min".equals(wasteland.get("type").getAsString()),
            "Abyssal Wasteland final density must have a top cap");
        requireGradient(wasteland.getAsJsonObject("argument2"), 128, 192, 1.0D, -4.0D,
            "Abyssal Wasteland top cap");

        JsonObject dreadlands = readJson("worldgen/noise_settings/dreadlands.json")
            .getAsJsonObject("noise_router").getAsJsonObject("final_density");
        require("minecraft:max".equals(dreadlands.get("type").getAsString()),
            "Dreadlands final density must have a solid floor");
        JsonObject cappedTerrain = dreadlands.getAsJsonObject("argument1");
        require("minecraft:min".equals(cappedTerrain.get("type").getAsString()),
            "Dreadlands terrain must have a top cap");
        requireGradient(cappedTerrain.getAsJsonObject("argument2"), 160, 224, 1.0D, -4.0D,
            "Dreadlands top cap");
        requireGradient(dreadlands.getAsJsonObject("argument2"), 55, 64, 1.0D, -64.0D,
            "Dreadlands solid floor");
    }

    private static void requireGradient(JsonObject gradient, int fromY, int toY,
                                        double fromValue, double toValue, String owner) {
        require("minecraft:y_clamped_gradient".equals(gradient.get("type").getAsString())
            && gradient.get("from_y").getAsInt() == fromY
            && gradient.get("to_y").getAsInt() == toY
            && gradient.get("from_value").getAsDouble() == fromValue
            && gradient.get("to_value").getAsDouble() == toValue,
            owner + " changed");
    }

    private static JsonObject readJson(String path) {
        try {
            return JsonParser.parseString(readResource(path)).getAsJsonObject();
        } catch (RuntimeException exception) {
            throw new IllegalStateException("invalid worldgen JSON data/abyssalcraft/" + path, exception);
        }
    }

    private static String readResource(String path) {
        String fullPath = "/data/abyssalcraft/" + path;
        try (InputStream stream = WorldgenResourceAudit.class.getResourceAsStream(fullPath)) {
            require(stream != null, "missing worldgen resource " + fullPath);
            try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                StringBuilder content = new StringBuilder();
                char[] buffer = new char[2048];
                for (int read; (read = reader.read(buffer)) >= 0;) content.append(buffer, 0, read);
                return content.toString();
            }
        } catch (IOException exception) {
            throw new IllegalStateException("unable to read worldgen resource " + fullPath, exception);
        }
    }

    private static void requireMissingResource(String path) {
        String fullPath = "/data/abyssalcraft/" + path;
        try (InputStream stream = WorldgenResourceAudit.class.getResourceAsStream(fullPath)) {
            require(stream == null, "obsolete worldgen resource still present " + fullPath);
        } catch (IOException exception) {
            throw new IllegalStateException("unable to inspect worldgen resource " + fullPath, exception);
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}