package com.shinoow.abyssalcraft.core.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

import java.util.List;

/** Writes the models of items. Textures are those of the mod, under {@code item/}. */
public final class ItemModels {

    private static final String FLAT = "minecraft:item/generated";
    private static final String HELD = "minecraft:item/handheld";
    /** A texture with this ending replaces the usual one while the item is in a hand. */
    private static final String IN_HAND = "_in_hand";
    private static final List<String> HAND_VIEWS = List.of(
        "thirdperson_righthand", "thirdperson_lefthand", "firstperson_righthand", "firstperson_lefthand");
    private static final List<String> TOOLS = List.of("_pickaxe", "_axe", "_shovel", "_hoe", "_sword");

    private final Datagen.Sink sink;

    public ItemModels(Datagen.Sink sink) {
        this.sink = sink;
    }

    /** A flat item of one or more textures. */
    public void flat(String item, String... textures) {
        write(item, view(FLAT, textures));
    }

    /**
     * A flat item that shows other models as a property of it grows: the first one from {@code from} on, and each
     * further one from {@code step} later on.
     */
    public void changing(String item, String property, float from, float step, List<String> models) {
        JsonObject model = view(FLAT, item);
        JsonArray overrides = new JsonArray();
        for (int i = 0; i < models.size(); i++) {
            overrides.add(Json.object("predicate", Json.object(Datagen.id(property), Math.round((from + i * step) * 100) / 100.0D),
                "model", Datagen.id("item/" + models.get(i))));
        }
        model.add("overrides", overrides);
        write(item, model);
    }

    /** An item that lies like a tool in the hand, where it may show a texture of its own. */
    public void held(String item, String texture, String textureInHand) {
        JsonObject flat = view(HELD, texture);
        if (!textureInHand.equals(texture)) {
            JsonObject views = new JsonObject();
            for (String name : HAND_VIEWS) views.add(name, view(HELD, textureInHand));
            flat = Json.object("loader", Datagen.loader("separate_transforms"), "base", flat, "perspectives", views);
        }
        write(item, flat);
    }

    /**
     * The items without a model so far. A block of the same name lends its model. Everything else is flat and shows
     * the texture of its name.
     */
    public void remaining() {
        BuiltInRegistries.ITEM.entrySet().forEach(entry -> {
            ResourceLocation id = ACRef.of(entry.getKey());
            if (id.getNamespace().equals(ModInfo.MOD_ID) && !Datagen.exists(Datagen.Kind.MODEL, "item/" + id.getPath())) {
                byName(id.getPath(), entry.getValue());
            }
        });
    }

    private void byName(String name, Item item) {
        if (item instanceof SpawnEggItem) {
            write(name, Json.object("parent", "minecraft:item/template_spawn_egg"));
        } else if (Datagen.exists(Datagen.Kind.MODEL, "block/" + name)) {
            write(name, Json.object("parent", Datagen.id("block/" + name)));
        } else if (hasTexture(name + IN_HAND)) {
            held(name, name, name + IN_HAND);
        } else if (TOOLS.stream().anyMatch(name::endsWith)) {
            held(name, name, name);
        } else {
            flat(name, name);
        }
    }

    private void write(String item, JsonObject model) {
        sink.json(Datagen.Kind.MODEL, "item/" + item, model);
    }

    private static JsonObject view(String parent, String... textures) {
        JsonObject layers = new JsonObject();
        for (String texture : textures) {
            if (!hasTexture(texture)) throw new IllegalStateException("No texture for the item " + texture);
            layers.addProperty("layer" + layers.size(), Datagen.id("item/" + texture));
        }
        return Json.object("parent", parent, "textures", layers);
    }

    private static boolean hasTexture(String name) {
        return Datagen.isHandWritten("assets/abyssalcraft/textures/item/" + name + ".png");
    }
}
