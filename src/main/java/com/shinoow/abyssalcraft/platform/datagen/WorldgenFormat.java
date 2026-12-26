package com.shinoow.abyssalcraft.platform.datagen;

import com.google.gson.JsonElement;

//? if >=26.4 {
/*import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.shinoow.abyssalcraft.core.datagen.Json;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
*///?}

/**
 * World generation files in the form of the running version. All of them are written in the form that vanilla has up to
 * 26.1. From 26.4 on:
 * <ul>
 *   <li>features and carvers are files in {@code worldgen/feature} and {@code worldgen/carver}, with their settings beside
 *   the {@code type};</li>
 *   <li>a block state has an {@code id}, and stands for the provider that always gives it;</li>
 *   <li>a spawner has one {@code count}, and the spawners of a biome are an attribute;</li>
 *   <li>a dimension has a rule for its material that also names its plain stone, density functions have other names,
 *   and noises other numbers.</li>
 * </ul>
 */
final class WorldgenFormat {

    private WorldgenFormat() {}

    //? if >=26.4 {
    /*private static final String FEATURES = "worldgen/configured_feature/";
    private static final String CARVERS = "worldgen/configured_carver/";

    static String path(String path) {
        return path.replace(FEATURES, "worldgen/feature/").replace(CARVERS, "worldgen/carver/");
    }

    /^* A file with the path that it has up to 26.1. ^/
    static JsonElement json(String path, JsonElement json) {
        if (path.contains("worldgen/noise_settings/")) return noiseSettings(json.getAsJsonObject());
        if (path.contains("worldgen/density_function/")) return density(json, 0, 0);
        if (path.contains("worldgen/noise/")) return noise(json.getAsJsonObject());
        JsonElement converted = json(json);
        if (path.contains(CARVERS)) return carver(converted.getAsJsonObject());
        if (path.contains(FEATURES)) return feature(converted.getAsJsonObject());
        if (path.contains("worldgen/biome/")) return biome(converted.getAsJsonObject());
        if (path.contains("dimension_type/")) return dimensionType(converted.getAsJsonObject());
        return converted;
    }

    static JsonElement json(JsonElement json) {
        if (json.isJsonArray()) {
            JsonArray list = new JsonArray();
            json.getAsJsonArray().forEach(element -> list.add(json(element)));
            return list;
        }
        if (!json.isJsonObject()) return json;
        JsonObject object = new JsonObject();
        json.getAsJsonObject().entrySet().forEach(member -> object.add(member.getKey(), json(member.getValue())));
        if (object.has("config") && object.get("config").isJsonObject()) {
            object.remove("config").getAsJsonObject().entrySet().forEach(member -> object.add(member.getKey(), member.getValue()));
        }
        rename(object, "Name", "id");
        rename(object, "Properties", "properties");
        if (object.has("minCount")) object.add("count", count(object.remove("minCount"), object.remove("maxCount")));
        if (!object.has("type")) return object;
        switch (object.get("type").getAsString()) {
            case "minecraft:simple_state_provider" -> {
                return object.get("state");
            }
            case "minecraft:weighted_state_provider" -> object.addProperty("type", "minecraft:weighted");
            case "minecraft:rule_based_state_provider" -> object.addProperty("type", "minecraft:rule_based");
            default -> { }
        }
        return object;
    }

    private static JsonElement count(JsonElement from, JsonElement to) {
        return from.getAsInt() == to.getAsInt() ? from
            : Json.object("type", "minecraft:uniform", "min_inclusive", from, "max_inclusive", to);
    }

    private static void rename(JsonObject object, String from, String to) {
        if (object.has(from)) object.add(to, object.remove(from));
    }

    private static JsonObject biome(JsonObject biome) {
        JsonObject spawners = new JsonObject();
        biome.remove("spawners").getAsJsonObject().entrySet().forEach(category -> {
            if (!category.getValue().getAsJsonArray().isEmpty()) spawners.add(category.getKey(), category.getValue());
        });
        biome.getAsJsonObject("attributes").add("minecraft:gameplay/natural_mob_spawns", Json.object("modifier", "overlay",
            "argument", Json.object("spawn_costs", biome.remove("spawn_costs"), "spawns_by_category", spawners)));
        return biome;
    }

    /^* Straw beds follow the same rule as beds. ^/
    private static JsonObject dimensionType(JsonObject type) {
        JsonObject attributes = type.getAsJsonObject("attributes");
        rename(attributes.getAsJsonObject("minecraft:gameplay/bed_rule"), "explodes", "destroy_on_use");
        attributes.add("minecraft:gameplay/straw_bed_rule", attributes.get("minecraft:gameplay/bed_rule").deepCopy());
        return type;
    }

    /^* A lake says itself what it may replace. The values are those of vanilla's lakes. ^/
    private static JsonObject feature(JsonObject feature) {
        if (!feature.get("type").getAsString().equals("minecraft:lake")) return feature;
        feature.add("can_place_feature", Json.object("type", "minecraft:true"));
        feature.add("can_replace_with_air_or_fluid", notIn("minecraft:features_cannot_replace"));
        feature.add("can_replace_with_barrier", notIn("minecraft:lava_pool_stone_cannot_replace"));
        return feature;
    }

    private static JsonObject notIn(String tag) {
        return Json.object("type", "minecraft:not",
            "predicate", Json.object("type", "minecraft:matching_block_tag", "tag", tag));
    }

    /^* What the code of each carver decided is now part of its file. Carvers replace everything but bedrock. ^/
    private static JsonObject carver(JsonObject carver) {
        carver.remove("lava_level");
        carver.remove("replaceable");
        switch (carver.get("type").getAsString()) {
            case "minecraft:canyon" -> carver.getAsJsonObject("shape").add("y_scale", carver.remove("yScale"));
            case "minecraft:nether_cave" -> {
                carver.addProperty("type", "minecraft:cave");
                carver.addProperty("start_vertical_radius_multiplier", 5.0F);
                caves(carver, 9, 6.0F, 2.0F);
            }
            default -> {
                carver.addProperty("weird_thickness_bias", true);
                caves(carver, 14, 3.0F, 1.0F);
            }
        }
        return carver;
    }

    private static void caves(JsonObject carver, int most, float thickest, float plateau) {
        rename(carver, "yScale", "room_vertical_radius_multiplier");
        carver.add("count", Json.object("type", "minecraft:very_biased_to_bottom", "min_inclusive", 0, "max_inclusive", most));
        carver.add("thickness", Json.object("type", "minecraft:trapezoid", "min", 0.0F, "max", thickest, "plateau", plateau));
    }

    private static JsonObject noiseSettings(JsonObject settings) {
        JsonObject noise = settings.getAsJsonObject("noise");
        int width = noise.remove("size_horizontal").getAsInt() * 4;
        int height = noise.remove("size_vertical").getAsInt() * 4;
        JsonObject router = settings.getAsJsonObject("noise_router");
        router.entrySet().forEach(function -> function.setValue(density(function.getValue(), width, height)));
        JsonElement surface = router.remove("preliminary_surface_level");
        JsonObject aquifers = Json.object("surface_level", surface.deepCopy(), "exclusion", 0.0F);
        for (String fluid : new String[] {"barrier", "fluid_level_floodedness", "fluid_level_spread", "lava"}) aquifers.add(fluid, router.remove(fluid));
        for (String vein : new String[] {"vein_toggle", "vein_ridged", "vein_gap"}) router.remove(vein);
        if (settings.remove("aquifers_enabled").getAsBoolean()) settings.add("aquifers", aquifers);
        router.add("chunk_surface_level", upscale(surface, 16, 1));
        router.add("final_density", Json.object("type", "minecraft:add",
            "left", router.get("final_density"), "right", Json.object("type", "minecraft:beardifier")));

        settings.remove("ore_veins_enabled");
        settings.add("default_fluid", json(settings.get("default_fluid")));
        settings.add("material_rule", Json.object("type", "minecraft:sequence", "sequence", Json.array(
            json(settings.remove("surface_rule")),
            Json.object("type", "minecraft:block", "result_state", json(settings.remove("default_block"))))));
        return settings;
    }

    /^* Converts a density function for terrain that is measured at the corners of cells. ^/
    private static JsonElement density(JsonElement json, int width, int height) {
        if (json.isJsonArray()) {
            JsonArray list = new JsonArray();
            json.getAsJsonArray().forEach(element -> list.add(density(element, width, height)));
            return list;
        }
        if (!json.isJsonObject()) return json;
        JsonObject function = json.getAsJsonObject();
        function.entrySet().forEach(member -> member.setValue(density(member.getValue(), width, height)));
        rename(function, "argument", "input");
        rename(function, "argument1", "left");
        rename(function, "argument2", "right");
        // The points of a spline have no type.
        if (!function.has("type")) return function;
        switch (function.get("type").getAsString()) {
            case "minecraft:shifted_noise" -> function.addProperty("type", "minecraft:noise");
            case "minecraft:y_clamped_gradient" -> {
                function.addProperty("type", "minecraft:gradient");
                function.addProperty("axis", "y");
                rename(function, "from_y", "from_coordinate");
                rename(function, "to_y", "to_coordinate");
            }
            case "abyssalcraft:shared" -> {
                return function.get("input");
            }
            case "minecraft:interpolated" -> {
                return upscale(function.get("input"), width, height);
            }
            case "minecraft:flat_cache", "minecraft:cache_2d", "minecraft:cache_once" -> function.addProperty("type", "minecraft:cache");
            default -> { }
        }
        return function;
    }

    /^* Measures a function at the corners of cells only. A file of its own does not know the cells of its dimension. ^/
    private static JsonObject upscale(JsonElement function, int width, int height) {
        if (width == 0) throw new IllegalArgumentException("Interpolate in the noise settings: " + function);
        return Json.object("type", "minecraft:upscale", "input", function, "x", cell(width), "y", cell(height), "z", cell(width));
    }

    /^* The strength of the octaves is spelled out differently; the noise stays the same. ^/
    private static JsonElement noise(JsonObject noise) {
        double[] amplitudes = noise.getAsJsonArray("amplitudes").asList().stream().mapToDouble(JsonElement::getAsDouble).toArray();
        return NormalNoise.DIRECT_CODEC.encodeStart(JsonOps.INSTANCE, NormalNoise.createParity(noise.get("firstOctave").getAsInt(), amplitudes)).getOrThrow();
    }

    private static JsonObject cell(int size) {
        return Json.object("cell_size", size, "mode", "interpolate_linear");
    }
    *///?} else {
    static String path(String path) {
        return path;
    }

    static JsonElement json(String path, JsonElement json) {
        return json;
    }

    static JsonElement json(JsonElement json) {
        return json;
    }
    //?}
}
