package com.shinoow.abyssalcraft.core.client;

import java.io.BufferedReader;
import java.util.HashMap;
import java.util.Map;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;

/**
 * The colours in {@code clientvars.json}, each under a path such as {@code crystals/iron}. A resource pack may replace
 * all of them or only some.
 */
public final class ClientColors {

    /** The file gives no colour for the path. */
    public static final int NONE = -1;

    private static final int WHITE = 0xFFFFFF;
    private static final ResourceLocation FILE = ACRef.id("clientvars.json");

    private static volatile ClientColors current = new ClientColors();

    private final Map<String, Integer> colors = new HashMap<>();

    private ClientColors() {}

    /** The colours of the loaded resource packs. */
    public static ClientColors current() {
        return current;
    }

    /** Reads the file of every resource pack, so that the packs above win. */
    public static void load(ResourceManager manager) {
        ClientColors loaded = new ClientColors();
        for (Resource resource : manager.getResourceStack(FILE)) {
            try (BufferedReader reader = resource.openAsReader()) {
                loaded.read("", JsonParser.parseReader(reader).getAsJsonObject());
            } catch (Exception exception) {
                ModInfo.LOGGER.error("Cannot read {} of the pack {}", FILE, resource.sourcePackId(), exception);
            }
        }
        current = loaded;
    }

    /** The colours of one file. */
    public static ClientColors of(JsonObject file) {
        ClientColors colors = new ClientColors();
        colors.read("", file);
        return colors;
    }

    private void read(String parent, JsonObject json) {
        json.entrySet().forEach(entry -> {
            String path = parent + entry.getKey();
            if (entry.getValue().isJsonObject()) read(path + "/", entry.getValue().getAsJsonObject());
            else colors.put(path, parse(path, entry.getValue().getAsString()));
        });
    }

    private static int parse(String path, String color) {
        if (!color.matches("#[0-9A-Fa-f]{6}")) throw new JsonParseException("Not a colour like #17375C: " + path + " is " + color);
        return Integer.parseInt(color.substring(1), 16);
    }

    /** The colour as {@code 0xRRGGBB}, white if the file does not give it. */
    public int get(String path) {
        return colors.getOrDefault(path, WHITE);
    }

    /** The colour as {@code 0xRRGGBB}, or {@link #NONE}. */
    public int find(String path) {
        return colors.getOrDefault(path, NONE);
    }
}
