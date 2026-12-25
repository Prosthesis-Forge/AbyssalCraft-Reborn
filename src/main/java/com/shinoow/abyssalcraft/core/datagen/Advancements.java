package com.shinoow.abyssalcraft.core.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

import java.util.List;

/** Builds advancements. */
public final class Advancements {

    private final JsonObject json = new JsonObject();
    private final JsonObject display;
    private final JsonObject criteria = new JsonObject();

    /** An advancement with an item as its icon, and translation keys as its texts. */
    public Advancements(String icon, String title, String description) {
        display = Json.object("icon", Datagen.item(icon), "title", translated(title), "description", translated(description));
        json.add("display", display);
        json.add("criteria", criteria);
    }

    public Advancements parent(String parent) {
        json.addProperty("parent", Datagen.id(parent));
        return this;
    }

    /** The texture behind the tab that this advancement opens. */
    public Advancements background(String texture) {
        display.addProperty("background", Datagen.texture(texture));
        return this;
    }

    /** Harder to reach than others, and announced to everyone. */
    public Advancements challenge() {
        display.addProperty("frame", "challenge");
        return this;
    }

    /** Only the player hears of it. */
    public Advancements personal() {
        display.addProperty("announce_to_chat", false);
        return this;
    }

    public Advancements goal() {
        display.addProperty("frame", "goal");
        return this;
    }

    /** Neither shown before it is reached nor announced after. */
    public Advancements silent() {
        display.addProperty("hidden", true);
        display.addProperty("show_toast", false);
        display.addProperty("announce_to_chat", false);
        return this;
    }

    public Advancements description(JsonObject description) {
        display.add("description", description);
        return this;
    }

    /** Reached by having one of the items. */
    public Advancements having(String... items) {
        JsonArray names = new JsonArray();
        for (String item : items) {
            JsonObject predicate = Json.object("items", Json.strings(List.of(Datagen.id(item))));
            criteria.add(item, Json.object("trigger", "minecraft:inventory_changed",
                "conditions", Json.object("items", Json.array(predicate))));
            names.add(item);
        }
        json.add("requirements", Json.array(names));
        return this;
    }

    /** Reached when the trigger fires under the conditions. */
    public Advancements when(String trigger, JsonObject conditions) {
        criteria.add("done", Json.object("trigger", trigger, "conditions", conditions));
        return this;
    }

    /** Only given by the mod. */
    public Advancements granted() {
        criteria.add("granted", Json.object("trigger", "minecraft:impossible"));
        return this;
    }

    public void write(Datagen.Sink sink, String id) {
        sink.json(Datagen.Kind.ADVANCEMENT, id, json);
    }

    public static JsonObject translated(String key) {
        return Json.object("translate", key);
    }
}
