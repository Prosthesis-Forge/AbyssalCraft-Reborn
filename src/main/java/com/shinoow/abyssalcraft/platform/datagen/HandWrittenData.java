package com.shinoow.abyssalcraft.platform.datagen;

//? if >=26.1 {
/*import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonParser;
import com.shinoow.abyssalcraft.core.datagen.Json;
import org.joml.Vector3f;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

/^*
 * Converts the hand-written data, which have the form of 1.21.1, for the running version:
 * <ul>
 *   <li>dimension types and biomes describe rules, sounds and colours as attributes;</li>
 *   <li>a biome lists its carvers without their step, and pumpkins before sugar cane, as vanilla's biomes do: all biomes
 *   must agree on the order;</li>
 *   <li>a tree has a rule for the ground below it;</li>
 *   <li>the first guess of the surface is a height, no longer the density that ends there;</li>
 *   <li>temperature and vegetation are the noises of the Nether. Up to 1.21.1 the game takes these by itself in every
 *   dimension with the old source of random numbers, whatever the file says.</li>
 * </ul>
 * What changes from 26.4 on is up to {@link WorldgenFormat} and {@link LootFormat}.
 ^/
final class HandWrittenData {

    private static final String DATA = "data/abyssalcraft/";
    private static final Map<String, UnaryOperator<JsonObject>> CHANGED = Map.of(
        "dimension_type", HandWrittenData::dimensionType,
        "loot_table", table -> LootFormat.json(table).getAsJsonObject(),
        "worldgen/biome", HandWrittenData::biome,
        "worldgen/configured_carver", UnaryOperator.identity(),
        "worldgen/configured_feature", HandWrittenData::feature,
        "worldgen/density_function", UnaryOperator.identity(),
        "worldgen/noise", UnaryOperator.identity(),
        "worldgen/noise_settings", HandWrittenData::noiseSettings,
        "worldgen/placed_feature", UnaryOperator.identity());
    /^* The surface was where the first guess of the density rose above this. ^/
    private static final double SURFACE_DENSITY = 0.390625D;
    private static final List<String> BIOME_COLORS = List.of("sky_color", "fog_color", "water_fog_color");

    private HandWrittenData() {}

    static void write(Datagen.Sink sink) {
        CHANGED.forEach((folder, form) -> {
            for (Path file : files(folder)) {
                JsonObject json = read(file);
                String path = Datagen.resources().relativize(file).toString().replace('\\', '/');
                JsonElement converted = WorldgenFormat.json(path, form.apply(json.deepCopy()));
                if (!converted.equals(json)) sink.converted(WorldgenFormat.path(path), converted);
            }
        });
    }

    private static List<Path> files(String folder) {
        try (Stream<Path> files = Files.walk(Datagen.resources().resolve(DATA + folder))) {
            return files.filter(Files::isRegularFile).sorted().toList();
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static JsonObject read(Path file) {
        try (Reader reader = Files.newBufferedReader(file)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static JsonObject dimensionType(JsonObject type) {
        boolean night = type.has("fixed_time");
        JsonObject attributes = Json.object(
            "minecraft:audio/background_music", Json.object("default", music("music.game"), "creative", music("music.creative")),
            "minecraft:gameplay/bed_rule", Json.object("can_set_spawn", "never", "can_sleep", "never", "explodes", true),
            "minecraft:gameplay/can_start_raid", type.remove("has_raids"),
            "minecraft:gameplay/nether_portal_spawns_piglin", type.remove("natural"),
            "minecraft:gameplay/respawn_anchor_works", type.remove("respawn_anchor_works"),
            "minecraft:visual/ambient_light_color", color(ambientLight(type.get("ambient_light").getAsFloat())),
            "neoforge:custom_skybox", type.remove("effects"));
        if (night) {
            // The values of vanilla's night.
            attributes.addProperty("minecraft:gameplay/sky_light_level", 4.0F);
            attributes.addProperty("minecraft:visual/sky_light_color", "#7a7aff");
            attributes.addProperty("minecraft:visual/sky_light_factor", 0.24F);
        }
        for (String old : List.of("fixed_time", "ultrawarm", "piglin_safe", "bed_works")) type.remove(old);
        type.addProperty("has_fixed_time", night);
        type.addProperty("has_ender_dragon_fight", false);
        type.addProperty("default_clock", "minecraft:overworld");
        type.addProperty("timelines", "#minecraft:universal");
        type.add("attributes", attributes);
        return type;
    }

    private static JsonObject music(String event) {
        return Json.object("sound", "minecraft:" + event, "min_delay", 12000, "max_delay", 24000);
    }

    /^* The light in a dark place at night, as the light map of 1.21.1 mixes it. ^/
    private static Vector3f ambientLight(float ambient) {
        float block = ambient * 1.5F;
        float sky = ambient * 0.24F;
        return new Vector3f(block, block * ((block * 0.6F + 0.4F) * 0.6F + 0.4F), block * (block * block * 0.6F + 0.4F))
            .add(sky * 0.48F, sky * 0.48F, sky)
            .lerp(new Vector3f(0.75F), 0.04F)
            .lerp(new Vector3f(0.75F), 0.04F);
    }

    private static String color(Vector3f color) {
        return "#%02x%02x%02x".formatted(Math.round(color.x * 255.0F), Math.round(color.y * 255.0F), Math.round(color.z * 255.0F));
    }

    private static JsonObject biome(JsonObject biome) {
        JsonObject effects = biome.getAsJsonObject("effects");
        JsonObject attributes = new JsonObject();
        for (String color : BIOME_COLORS) attributes.add("minecraft:visual/" + color, effects.remove(color));
        attributes.add("minecraft:audio/ambient_sounds", Json.object("mood", effects.remove("mood_sound")));
        biome.add("attributes", attributes);

        JsonArray carvers = new JsonArray();
        biome.getAsJsonObject("carvers").entrySet().forEach(step -> carvers.addAll(step.getValue().getAsJsonArray()));
        biome.add("carvers", carvers);
        biome.getAsJsonArray("features").forEach(step -> swap(step.getAsJsonArray(), "minecraft:patch_sugar_cane", "minecraft:patch_pumpkin"));
        return biome;
    }

    /^* Brings the second feature before the first, where a step has both. ^/
    private static void swap(JsonArray step, String first, String second) {
        List<String> features = step.asList().stream().map(JsonElement::getAsString).toList();
        int from = features.indexOf(first);
        int to = features.indexOf(second);
        if (from < 0 || to < from) return;
        step.set(from, new JsonPrimitive(second));
        step.set(to, new JsonPrimitive(first));
    }

    private static JsonObject feature(JsonObject feature) {
        JsonObject config = feature.getAsJsonObject("config");
        if (!feature.get("type").getAsString().equals("minecraft:tree")) return feature;
        config.remove("force_dirt");
        JsonElement ground = config.remove("dirt_provider");
        JsonObject soil = Json.object("type", "minecraft:matching_block_tag", "tag", "minecraft:cannot_replace_below_tree_trunk");
        config.add("below_trunk_provider", Json.object("type", "minecraft:rule_based_state_provider", "rules", Json.array(
            Json.object("if_true", Json.object("type", "minecraft:not", "predicate", soil), "then", ground))));
        return feature;
    }

    private static JsonObject noiseSettings(JsonObject settings) {
        JsonObject router = settings.getAsJsonObject("noise_router");
        if (settings.get("legacy_random_source").getAsBoolean()) {
            for (String climate : List.of("temperature", "vegetation")) router.add(climate, netherNoise(router.get(climate)));
        }
        JsonObject noise = settings.getAsJsonObject("noise");
        JsonElement density = router.remove("initial_density_without_jaggedness");
        int bottom = noise.get("min_y").getAsInt();
        router.add("preliminary_surface_level", density.isJsonPrimitive() ? density : Json.object(
            "type", "minecraft:find_top_surface",
            "density", Json.object("type", "minecraft:add", "argument1", density, "argument2", -SURFACE_DENSITY),
            "lower_bound", bottom, "upper_bound", bottom + noise.get("height").getAsInt(), "cell_height", 8));
        return settings;
    }

    private static JsonElement netherNoise(JsonElement function) {
        if (!function.isJsonObject()) return function;
        JsonObject changed = new JsonObject();
        function.getAsJsonObject().entrySet().forEach(member -> changed.add(member.getKey(), netherNoise(member.getValue())));
        if (!changed.has("noise")) return changed;
        switch (changed.get("noise").getAsString()) {
            case "minecraft:temperature" -> changed.addProperty("noise", "minecraft:nether/temperature");
            case "minecraft:vegetation" -> changed.addProperty("noise", "minecraft:nether/vegetation");
            default -> { }
        }
        return changed;
    }
}
*///?}
