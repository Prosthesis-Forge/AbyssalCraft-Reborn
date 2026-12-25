package com.shinoow.abyssalcraft.platform.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.shinoow.abyssalcraft.core.datagen.Json;

import java.util.List;
import java.util.Map;

//? if >=26.1 {
/*import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
*///?}

/**
 * Writes the models of items, also of those that change. Up to 1.21.1 a model names the other models that it changes
 * to. On later versions each item has a definition that chooses between plain models and colours them.
 */
public final class ItemLooks {

    private static final List<String> HANDS = List.of(
        "thirdperson_righthand", "thirdperson_lefthand", "firstperson_righthand", "firstperson_lefthand");
    /** How long a bow has been drawn when it shows its second and its third picture. */
    private static final double[] DRAWN = {0.65D, 0.9D};

    private final Datagen.Sink sink;

    public ItemLooks(Datagen.Sink sink) {
        this.sink = sink;
    }

    /** An item that always looks the same. */
    public void plain(String item, JsonObject model) {
        sink.json(Datagen.Kind.MODEL, "item/" + item, model);
    }

    //? if >=26.1 {
    /*/^* What the items show that do not simply have the model of their name. ^/
    private final Map<String, JsonObject> definitions = new HashMap<>();
    private final Set<String> tinted = new HashSet<>();

    /^* An item that shows other items' looks, each one from a value of the property on. ^/
    public void changing(String item, JsonObject model, String property, Map<Double, String> looks) {
        plain(item, model);
        JsonArray entries = new JsonArray();
        looks.forEach((from, look) -> entries.add(Json.object("threshold", from, "model", look(look))));
        definitions.put(item, Json.object("type", "minecraft:range_dispatch", "property", Datagen.id(property),
            "entries", entries, "fallback", model(item)));
    }

    /^* An item with another model in the hand. ^/
    public void held(String item, JsonObject model, JsonObject inHand) {
        plain(item, model);
        plain(item + "_in_hand", inHand);
        definitions.put(item, Json.object("type", "minecraft:select", "property", "minecraft:display_context",
            "cases", Json.array(Json.object("when", Json.strings(HANDS), "model", model(item + "_in_hand"))),
            "fallback", model(item)));
    }

    /^* A bow with the looks for being drawn, from the first moment on, further and all the way. ^/
    public void bow(String item, JsonObject model, List<String> looks) {
        plain(item, model);
        JsonObject drawn = Json.object("type", "minecraft:range_dispatch", "property", "minecraft:use_duration", "scale", 0.05D,
            "entries", Json.array(Json.object("threshold", DRAWN[0], "model", model(looks.get(1))),
                Json.object("threshold", DRAWN[1], "model", model(looks.get(2)))),
            "fallback", model(looks.get(0)));
        definitions.put(item, Json.object("type", "minecraft:condition", "property", "minecraft:using_item",
            "on_true", drawn, "on_false", model(item)));
    }

    /^* A bucket that shows the fluid in it. ^/
    public void bucket(String item, String fluid) {
        plain(item, Json.object("parent", "minecraft:item/bucket"));
        definitions.put(item, Json.object("type", "neoforge:fluid_container", "fluid", Datagen.id(fluid), "textures",
            Json.object("base", "minecraft:item/bucket", "fluid", "neoforge:item/mask/bucket_fluid")));
    }

    /^* A spawn egg, in the two colours of its creature. ^/
    public void spawnEgg(String item) {
        plain(item, Json.object("parent", "minecraft:item/generated", "textures", Json.object(
            "layer0", Datagen.id("item/spawn_egg"), "layer1", Datagen.id("item/spawn_egg_overlay"))));
        tinted.add(item);
    }

    /^* Lets the mod colour the first layer of an item. ^/
    public void tinted(String item) {
        tinted.add(item);
    }

    /^* Armor on a body, in the two textures with the name of its material. ^/
    public void worn(String material) {
        JsonArray texture = Json.array(Json.object("texture", Datagen.id(material)));
        sink.json(Datagen.Kind.WORN_ARMOR, material, Json.object("layers", Json.object("humanoid", texture,
            "humanoid_leggings", texture)));
    }

    /^* Describes all items of the mod, after their models. ^/
    public void finish(List<String> items) {
        for (String item : items) sink.json(Datagen.Kind.ITEM_DEFINITION, item, Json.object("model", look(item)));
    }

    private JsonObject look(String item) {
        JsonObject definition = definitions.get(item);
        return definition == null ? model(item) : definition;
    }

    private JsonObject model(String name) {
        JsonObject model = Json.object("type", "minecraft:model", "model", Datagen.id("item/" + name));
        if (tinted.contains(name)) {
            model.add("tints", Json.array(Json.object("type", "abyssalcraft:item"), Json.object("type", "abyssalcraft:item", "layer", 1)));
        }
        return model;
    }
    *///?} else {
    /** An item that shows other items' looks, each one from a value of the property on. */
    public void changing(String item, JsonObject model, String property, Map<Double, String> looks) {
        JsonArray overrides = new JsonArray();
        looks.forEach((from, look) -> overrides.add(override(look, Datagen.id(property), from)));
        model.add("overrides", overrides);
        plain(item, model);
    }

    private static JsonObject override(String look, Object... predicate) {
        return Json.object("predicate", Json.object(predicate), "model", Datagen.id("item/" + look));
    }

    /** An item with another model in the hand. */
    public void held(String item, JsonObject model, JsonObject inHand) {
        JsonObject views = new JsonObject();
        for (String hand : HANDS) views.add(hand, inHand);
        plain(item, Json.object("loader", Datagen.loader("separate_transforms"), "base", model, "perspectives", views));
    }

    /** A bow with the looks for being drawn, from the first moment on, further and all the way. */
    public void bow(String item, JsonObject model, List<String> looks) {
        model.add("overrides", Json.array(override(looks.get(0), "pulling", 1),
            override(looks.get(1), "pulling", 1, "pull", DRAWN[0]), override(looks.get(2), "pulling", 1, "pull", DRAWN[1])));
        plain(item, model);
    }

    /** A bucket that shows the fluid in it. */
    public void bucket(String item, String fluid) {
        plain(item, Json.object("parent", Datagen.loader("item/bucket"), "loader", Datagen.loader("fluid_container"),
            "fluid", Datagen.id(fluid)));
    }

    /** A spawn egg, in the two colours of its creature. */
    public void spawnEgg(String item) {
        plain(item, Json.object("parent", "minecraft:item/template_spawn_egg"));
    }

    /** Lets the mod colour the first layer of an item. */
    public void tinted(String item) {
        // The colours are registered in code.
    }

    /** Armor on a body, in the two textures with the name of its material. */
    public void worn(String material) {
        // The game finds the textures by itself.
    }

    /** Describes all items of the mod, after their models. */
    public void finish(List<String> items) {
        // The models say everything.
    }
    //?}
}
