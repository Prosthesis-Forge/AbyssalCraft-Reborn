package com.shinoow.abyssalcraft.platform.creature;

import java.util.Map;

//? if forge {
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraftforge.common.DungeonHooks;

import com.shinoow.abyssalcraft.platform.ACRef;
//?} else {
/*import com.google.gson.JsonObject;

import com.shinoow.abyssalcraft.core.ModInfo;
*///?}
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/** Adds creatures to the spawners of vanilla dungeons: in code on Forge, with a data file on NeoForge. */
public final class DungeonMobCompat {

    private DungeonMobCompat() {}

    public static void register(Map<String, Integer> weights) {
        //? if forge {
        weights.forEach((id, weight) -> DungeonHooks.addDungeonMob(BuiltInRegistries.ENTITY_TYPE.get(ACRef.id(id)), weight));
        //?}
    }

    public static void write(Datagen.Sink sink, Map<String, Integer> weights) {
        //? if neoforge {
        /*JsonObject values = new JsonObject();
        weights.forEach((id, weight) -> {
            JsonObject entry = new JsonObject();
            entry.addProperty("weight", weight);
            values.add(ModInfo.MOD_ID + ":" + id, entry);
        });
        JsonObject file = new JsonObject();
        file.add("values", values);
        sink.json(Datagen.Kind.DATA, "neoforge:data_maps/entity_type/monster_room_mobs", file);
        *///?}
    }
}
