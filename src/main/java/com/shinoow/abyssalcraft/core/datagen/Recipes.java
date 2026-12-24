package com.shinoow.abyssalcraft.core.datagen;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/**
 * Writes the recipes of the crafting table and the furnace. An ingredient is an item or a {@code #tag}. A recipe has the
 * id of its result; another recipe for the same result is written with {@link #from}.
 */
public final class Recipes {

    private static final int SMELTING_TICKS = 200;

    private final Datagen.Sink sink;
    private String source = "";
    private String upgraded = "";

    public Recipes(Datagen.Sink sink) {
        this.sink = sink;
    }

    /** Gives the next recipe the id {@code <result>_from_<source>}. */
    public Recipes from(String source) {
        this.source = source;
        return this;
    }

    /** Lets the result of the next crafting recipe keep the data of this ingredient, such as enchantments and energy. */
    public Recipes upgrading(String ingredient) {
        this.upgraded = ingredient;
        return this;
    }

    private void craft(String shape, String result, JsonObject recipe) {
        recipe.addProperty("type", upgraded.isEmpty() ? "minecraft:crafting_" + shape : Datagen.id(shape + "_upgrade"));
        if (!upgraded.isEmpty()) recipe.add("upgraded", Datagen.ingredient(upgraded));
        upgraded = "";
        write(result, recipe);
    }

    private void write(String result, JsonObject recipe) {
        String id = result.substring(result.indexOf(':') + 1) + (source.isEmpty() ? "" : "_from_" + source);
        source = "";
        sink.json(Datagen.Kind.RECIPE, id, recipe);
    }

    /** The ingredients of a pattern, from pairs of a symbol and an ingredient. */
    public static Map<Character, String> keys(Object... pairs) {
        Map<Character, String> keys = new LinkedHashMap<>();
        for (int index = 0; index < pairs.length; index += 2) {
            keys.put((Character) pairs[index], (String) pairs[index + 1]);
        }
        return keys;
    }

    public void shaped(String result, Map<Character, String> keys, String... pattern) {
        shaped(result, 1, keys, pattern);
    }

    public void shaped(String result, int count, Map<Character, String> keys, String... pattern) {
        JsonObject key = new JsonObject();
        keys.forEach((symbol, ingredient) -> key.add(String.valueOf(symbol), Datagen.ingredient(ingredient)));
        craft("shaped", result, Json.object("category", "misc", "key", key,
            "pattern", Json.strings(List.of(pattern)), "result", Datagen.result(result, count)));
    }

    /** Nine items for one. */
    public void packed(String result, String ingredient) {
        shaped(result, keys('#', ingredient), "###", "###", "###");
    }

    /** One item, placed anywhere, for several. */
    public void split(String result, int count, String ingredient) {
        shaped(result, count, keys('#', ingredient), "#");
    }

    /** Four items in a square. */
    public void square(String result, int count, String ingredient) {
        shaped(result, count, keys('#', ingredient), "##", "##");
    }

    /** Eight items around another. */
    public void around(String result, String outer, String center) {
        shaped(result, keys('#', outer, '%', center), "###", "#%#", "###");
    }

    /** Four items around another, without the corners. */
    public void cross(String result, String outer, String center) {
        shaped(result, keys('#', outer, '%', center), " # ", "#%#", " # ");
    }

    public void slab(String result, String ingredient) {
        shaped(result, 6, keys('#', ingredient), "###");
    }

    public void stairs(String result, String ingredient) {
        shaped(result, 4, keys('#', ingredient), "#  ", "## ", "###");
    }

    /** A wall, or a fence of stone. */
    public void wall(String result, String ingredient) {
        shaped(result, 6, keys('#', ingredient), "###", "###");
    }

    /** A chiseled block from two slabs. */
    public void chiseled(String result, String slab) {
        shaped(result, keys('#', slab), "#", "#");
    }

    public void pressurePlate(String result, String ingredient) {
        shaped(result, keys('#', ingredient), "##");
    }

    public void door(String result, String ingredient) {
        shaped(result, keys('#', ingredient), "##", "##", "##");
    }

    public void shapeless(String result, int count, String... ingredients) {
        JsonArray list = new JsonArray();
        for (String ingredient : ingredients) list.add(Datagen.ingredient(ingredient));
        craft("shapeless", result, Json.object("category", "misc", "ingredients", list,
            "result", Datagen.result(result, count)));
    }

    public void smelting(String ingredient, String result, float experience) {
        smelting(ingredient, result, 1, experience);
    }

    public void smelting(String ingredient, String result, int count, float experience) {
        write(result, Json.object("type", "minecraft:smelting", "category", "misc", "cookingtime", SMELTING_TICKS,
            "experience", experience, "ingredient", Datagen.ingredient(ingredient),
            "result", Datagen.cookingResult(result, count)));
    }
}
