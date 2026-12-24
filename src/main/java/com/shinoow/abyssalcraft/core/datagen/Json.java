package com.shinoow.abyssalcraft.core.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** Small pieces of JSON. */
public final class Json {

    private Json() {}

    /** An object from pairs of a key and a string, number, boolean or element. */
    public static JsonObject object(Object... pairs) {
        JsonObject json = new JsonObject();
        for (int index = 0; index < pairs.length; index += 2) {
            String key = (String) pairs[index];
            Object value = pairs[index + 1];
            if (value instanceof JsonElement element) json.add(key, element);
            else if (value instanceof Number number) json.addProperty(key, number);
            else if (value instanceof Boolean flag) json.addProperty(key, flag);
            else json.addProperty(key, (String) value);
        }
        return json;
    }

    public static JsonArray array(JsonElement... elements) {
        JsonArray json = new JsonArray();
        for (JsonElement element : elements) json.add(element);
        return json;
    }

    public static JsonArray strings(Iterable<String> values) {
        JsonArray json = new JsonArray();
        for (String value : values) json.add(value);
        return json;
    }
}
