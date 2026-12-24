package com.shinoow.abyssalcraft.content.world.data;

import java.util.List;

import com.google.gson.JsonObject;

import com.shinoow.abyssalcraft.core.datagen.Json;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/** Names the vanilla chests that also hold materials of the mod. */
public final class VanillaChestLoot {

    private static final String ID = "vanilla_chests";

    private VanillaChestLoot() {}

    public static void write(Datagen.Sink sink) {
        JsonObject either = Json.object("condition", "minecraft:any_of", "terms",
            Json.array(chest("simple_dungeon"), chest("abandoned_mineshaft")));
        sink.json(Datagen.Kind.LOOT_MODIFIER, ID, Json.object("type", Datagen.id(ID), "conditions", Json.array(either)));
        sink.json(Datagen.Kind.LOOT_MODIFIER, Datagen.loader("global_loot_modifiers"),
            Json.object("replace", false, "entries", Json.strings(List.of(Datagen.id(ID)))));
    }

    private static JsonObject chest(String name) {
        return Json.object("condition", Datagen.loader("loot_table_id"), "loot_table_id", "minecraft:chests/" + name);
    }
}
