package com.shinoow.abyssalcraft.core.datagen;

import com.google.gson.JsonObject;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;
import com.shinoow.abyssalcraft.platform.datagen.ItemLooks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Writes the models of items. Textures are those of the mod, under {@code item/}. */
public final class ItemModels {

    private static final String FLAT = "minecraft:item/generated";
    private static final String HELD = "minecraft:item/handheld";
    private static final String BOW = "minecraft:item/bow";
    /** A texture with this ending replaces the usual one while the item is in a hand. */
    private static final String IN_HAND = "_in_hand";
    private static final List<String> TOOLS = List.of("_pickaxe", "_axe", "_shovel", "_hoe", "_sword");

    private final ItemLooks looks;

    public ItemModels(Datagen.Sink sink) {
        this.looks = new ItemLooks(sink);
    }

    /** A flat item of one or more textures. */
    public void flat(String item, String... textures) {
        looks.plain(item, view(FLAT, textures));
    }

    /** An item of a hand-written shape, whose texture {@code part} is the one with the name of the item. */
    public void shaped(String item, String shape, String part) {
        looks.plain(item, shape(item, shape, part));
    }

    /** Lets the mod colour items of one grey texture. */
    public void tinted(String... items) {
        for (String item : items) looks.tinted(item);
    }

    /**
     * A flat item that looks like other items as a property of it grows: the first one from {@code from} on, and each
     * further one from {@code step} later on. The other ones have to be written before.
     */
    public void changing(String item, String property, float from, float step, List<String> others) {
        Map<Double, String> steps = new TreeMap<>();
        for (int i = 0; i < others.size(); i++) steps.put(Math.round((from + i * step) * 100) / 100.0D, others.get(i));
        looks.changing(item, view(FLAT, item), property, steps);
    }

    /** An item of a hand-written shape that looks like another item while a property of it is 1. */
    public void shapedChanging(String item, String shape, String part, String property, String other) {
        looks.changing(item, shape(item, shape, part), property, Map.of(1.0D, other));
    }

    /** A bow with a texture for each of the three steps of being drawn. */
    public void bow(String item) {
        List<String> drawn = new ArrayList<>();
        for (int step = 0; step < 3; step++) {
            String look = item + "_pulling_" + step;
            looks.plain(look, view(BOW, look));
            drawn.add(look);
        }
        looks.bow(item, view(BOW, item), drawn);
    }

    public void bucket(String item, String fluid) {
        looks.bucket(item, fluid);
    }

    /** An item that lies like a tool in the hand, where it may show a texture of its own. */
    public void held(String item, String texture, String textureInHand) {
        if (textureInHand.equals(texture)) looks.plain(item, view(HELD, texture));
        else looks.held(item, view(HELD, texture), view(HELD, textureInHand));
    }

    /** Armor on a body, in the two textures with the name of its material. */
    public void worn(String material) {
        looks.worn(material);
    }

    /**
     * The items without a model so far. A block of the same name lends its model. Everything else is flat and shows
     * the texture of its name.
     */
    public void remaining() {
        List<String> items = new ArrayList<>();
        BuiltInRegistries.ITEM.entrySet().forEach(entry -> {
            ResourceLocation id = ACRef.of(entry.getKey());
            if (!id.getNamespace().equals(ModInfo.MOD_ID)) return;
            items.add(id.getPath());
            if (!Datagen.exists(Datagen.Kind.MODEL, "item/" + id.getPath())) byName(id.getPath(), entry.getValue());
        });
        looks.finish(items);
    }

    private void byName(String name, Item item) {
        if (item instanceof SpawnEggItem) {
            looks.spawnEgg(name);
        } else if (Datagen.exists(Datagen.Kind.MODEL, "block/" + name)) {
            looks.plain(name, Json.object("parent", Datagen.id("block/" + name)));
        } else if (hasTexture(name + IN_HAND)) {
            held(name, name, name + IN_HAND);
        } else if (TOOLS.stream().anyMatch(name::endsWith)) {
            held(name, name, name);
        } else {
            flat(name, name);
        }
    }

    private static JsonObject shape(String item, String shape, String part) {
        return Json.object("parent", Datagen.id("item/" + shape), "textures", Json.object(part, Datagen.id("item/" + item)));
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
