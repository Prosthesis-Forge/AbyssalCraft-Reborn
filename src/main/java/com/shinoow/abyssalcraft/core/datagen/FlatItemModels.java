package com.shinoow.abyssalcraft.core.datagen;

import com.google.gson.JsonObject;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.SpawnEggItem;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/** The models of the items that show the flat texture of their name. */
public final class FlatItemModels {

    private FlatItemModels() {}

    /** Writes a model for each item that has neither a model yet nor a block of its name. */
    public static void write(Datagen.Sink sink) {
        BuiltInRegistries.ITEM.entrySet().forEach(entry -> {
            ResourceLocation id = entry.getKey().location();
            if (!id.getNamespace().equals(ModInfo.MOD_ID) || BuiltInRegistries.BLOCK.containsKey(id)) return;
            String model = "item/" + id.getPath();
            if (Datagen.exists(Datagen.Kind.MODEL, model)) return;
            sink.json(Datagen.Kind.MODEL, model, entry.getValue() instanceof SpawnEggItem
                ? Json.object("parent", "minecraft:item/template_spawn_egg") : flat(model));
        });
    }

    private static JsonObject flat(String texture) {
        if (!Datagen.isHandWritten("assets/abyssalcraft/textures/" + texture + ".png")) {
            throw new IllegalStateException("Neither a model nor a texture for " + texture);
        }
        return Json.object("parent", "minecraft:item/generated", "textures", Json.object("layer0", Datagen.id(texture)));
    }
}
