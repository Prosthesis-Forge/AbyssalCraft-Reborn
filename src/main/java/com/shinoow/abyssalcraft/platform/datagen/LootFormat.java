package com.shinoow.abyssalcraft.platform.datagen;

import com.google.gson.JsonElement;

//? if >=26.4 {
/*import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.shinoow.abyssalcraft.core.datagen.Json;
*///?}

/**
 * Loot tables and loot modifiers in the form of the running version. All of them are written in the form that vanilla has
 * up to 26.1. From 26.4 on a condition or a function is named by its {@code type}, something has a single {@code condition}
 * and {@code modifier} instead of lists, blocks are matched by {@code match_block}, and rolls and counts are whole numbers.
 */
final class LootFormat {

    private LootFormat() {}

    //? if >=26.4 {
    /*static JsonElement json(JsonElement json) {
        if (json.isJsonArray()) {
            JsonArray list = new JsonArray();
            json.getAsJsonArray().forEach(element -> list.add(json(element)));
            return list;
        }
        if (!json.isJsonObject()) return json;
        JsonObject object = new JsonObject();
        json.getAsJsonObject().entrySet().forEach(member -> {
            JsonElement value = json(member.getValue());
            switch (member.getKey()) {
                case "condition", "function" -> object.add("type", value);
                case "conditions" -> all(object, value.getAsJsonArray());
                case "functions" -> object.add("modifier", value);
                case "rolls", "count" -> object.add(member.getKey(), whole(value));
                default -> object.add(member.getKey(), value);
            }
        });
        if (object.has("block") && "minecraft:block_state_property".equals(object.get("type").getAsString())) {
            return Json.object("type", "minecraft:match_block", "blocks", object.get("block"), "state", object.get("properties"));
        }
        return object;
    }

    private static void all(JsonObject object, JsonArray conditions) {
        if (conditions.isEmpty()) return;
        object.add("condition", conditions.size() == 1 ? conditions.get(0)
            : Json.object("type", "minecraft:all_of", "terms", conditions));
    }

    /^* A number, or the bounds of a random one, without a fraction. ^/
    private static JsonElement whole(JsonElement number) {
        if (number.isJsonPrimitive()) return new JsonPrimitive(number.getAsInt());
        JsonObject bounds = new JsonObject();
        number.getAsJsonObject().entrySet().forEach(member ->
            bounds.add(member.getKey(), member.getKey().equals("type") ? member.getValue() : whole(member.getValue())));
        return bounds;
    }
    *///?} else {
    static JsonElement json(JsonElement json) {
        return json;
    }
    //?}
}
