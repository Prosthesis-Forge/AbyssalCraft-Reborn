package com.shinoow.abyssalcraft.core.datagen;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/** The parts of loot tables. */
public final class Loot {

    private Loot() {}

    /** A table of the given type; each pool gives its own drop. */
    public static JsonObject table(String type, JsonObject... pools) {
        return Json.object("type", type, "pools", Json.array(pools));
    }

    /** A pool that picks one of the entries. */
    public static JsonObject pool(JsonObject... entries) {
        return Json.object("rolls", 1, "entries", Json.array(entries));
    }

    /** The pool with the conditions under which it gives something. */
    public static JsonObject when(JsonObject pool, JsonObject... conditions) {
        pool.add("conditions", Json.array(conditions));
        return pool;
    }

    /** An item entry with its loot functions. */
    public static JsonObject item(String item, JsonObject... functions) {
        JsonObject json = Json.object("type", "minecraft:item", "name", Datagen.id(item));
        if (functions.length > 0) json.add("functions", Json.array(functions));
        return json;
    }

    public static JsonObject count(int count) {
        return Json.object("function", "minecraft:set_count", "count", count);
    }

    public static JsonObject count(int min, int max) {
        return Json.object("function", "minecraft:set_count", "count", between(min, max));
    }

    /** Up to {@code max} more items for each level of Looting. */
    public static JsonObject looting(int min, int max) {
        return Datagen.looting(between(min, max));
    }

    public static JsonObject killedByPlayer() {
        return condition("minecraft:killed_by_player");
    }

    public static JsonObject survivesExplosion() {
        return condition("minecraft:survives_explosion");
    }

    public static JsonObject condition(String type) {
        return Json.object("condition", type);
    }

    /** A number between both, each equally likely. */
    public static JsonElement between(int min, int max) {
        return min == max ? new JsonPrimitive(min)
            : Json.object("type", "minecraft:uniform", "min", min, "max", max);
    }
}
