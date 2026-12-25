package com.shinoow.abyssalcraft.dev.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** Checks that every block, item, particle, sound and font of the mod has all the files that it shows or plays. */
final class AssetCheck {

    private static final String OWN = ModInfo.MOD_ID + ":";

    private final ResourceFiles files;
    private final Problems problems = new Problems();
    private final Set<String> models = new HashSet<>();
    private final Set<String> textures = new HashSet<>();
    /** The files of the pictures that stand on the block atlas under another name. */
    private final Map<String, String> atlas = new HashMap<>();

    private AssetCheck(ResourceFiles files) {
        this.files = files;
        for (JsonElement source : ResourceFiles.blockAtlas().getAsJsonArray("sources")) {
            JsonObject picture = source.getAsJsonObject();
            atlas.put(picture.get("sprite").getAsString(), picture.get("resource").getAsString());
        }
    }

    static void run(ResourceFiles files) {
        AssetCheck check = new AssetCheck(files);
        each(BuiltInRegistries.BLOCK, check::block);
        each(BuiltInRegistries.ITEM, item -> check.model(OWN + "item/" + item, "the item " + item));
        each(BuiltInRegistries.PARTICLE_TYPE, check::particle);
        check.sounds();
        check.font();
        check.problems.finish("The asset check");
    }

    /** Runs {@code action} on the names of the entries of the mod. */
    private static void each(Registry<?> registry, Consumer<String> action) {
        for (ResourceLocation id : registry.keySet()) {
            if (id.getNamespace().equals(ModInfo.MOD_ID)) action.accept(id.getPath());
        }
    }

    private void block(String block) {
        if (!files.exists(Datagen.Kind.BLOCKSTATE, block)) {
            problems.require(false, "The block " + block + " has no block states");
            return;
        }
        forEach(files.json(Datagen.Kind.BLOCKSTATE, block), "model",
            model -> model(model.getAsString(), "the block " + block));
    }

    /** Follows a model of the mod through its parents to its textures. */
    private void model(String model, String owner) {
        if (!model.startsWith(OWN) || !models.add(model)) return;
        if (!files.exists(Datagen.Kind.MODEL, model)) {
            problems.require(false, "Missing model " + model + " of " + owner);
            return;
        }
        JsonObject json = files.json(Datagen.Kind.MODEL, model);
        if (json.has("parent")) model(json.get("parent").getAsString(), model);
        forEach(json, "model", part -> {
            if (part.isJsonPrimitive()) model(part.getAsString(), model);
        });
        if (!json.has("textures")) return;
        for (Map.Entry<String, JsonElement> slot : json.getAsJsonObject("textures").entrySet()) {
            if (!slot.getValue().getAsString().startsWith("#")) texture(slot.getValue().getAsString(), model);
        }
    }

    private void texture(String texture, String owner) {
        if (!texture.startsWith(OWN) || !textures.add(texture)) return;
        String path = atlas.getOrDefault(texture, texture).substring(OWN.length());
        image("textures/" + (path.endsWith(".png") ? path : path + ".png"), owner);
    }

    private void image(String path, String owner) {
        Path file = ResourceFiles.asset(path);
        try {
            BufferedImage image = Files.isRegularFile(file) ? ImageIO.read(file.toFile()) : null;
            problems.require(image != null, "Missing or unreadable " + path + " of " + owner);
        } catch (IOException exception) {
            problems.require(false, "Unreadable " + path + " of " + owner);
        }
    }

    private void particle(String particle) {
        for (JsonElement sprite : ResourceFiles.assetJson("particles/" + particle + ".json").getAsJsonArray("textures")) {
            String name = sprite.getAsString();
            if (name.startsWith(OWN)) {
                image("textures/particle/" + name.substring(OWN.length()) + ".png", "the particle " + particle);
            }
        }
    }

    private void sounds() {
        JsonObject definitions = ResourceFiles.assetJson("sounds.json");
        each(BuiltInRegistries.SOUND_EVENT, sound ->
            problems.require(definitions.has(sound), "The sound " + sound + " is not in sounds.json"));
        for (Map.Entry<String, JsonElement> definition : definitions.entrySet()) {
            for (JsonElement variant : definition.getValue().getAsJsonObject().getAsJsonArray("sounds")) {
                String name = variant.isJsonObject() ? variant.getAsJsonObject().get("name").getAsString() : variant.getAsString();
                if (name.startsWith(OWN)) {
                    problems.require(Files.isRegularFile(ResourceFiles.asset("sounds/" + name.substring(OWN.length()) + ".ogg")),
                        "Missing file " + name + " of the sound " + definition.getKey());
                }
            }
        }
    }

    /** The runes of Aklo must cover every letter that a text in it may use. */
    private void font() {
        Set<Integer> glyphs = new HashSet<>();
        for (JsonElement provider : ResourceFiles.assetJson("font/aklo.json").getAsJsonArray("providers")) {
            JsonObject bitmap = provider.getAsJsonObject();
            if (bitmap.has("file")) texture(bitmap.get("file").getAsString(), "the font");
            if (bitmap.has("chars")) {
                bitmap.getAsJsonArray("chars").forEach(row -> row.getAsString().codePoints().forEach(glyphs::add));
            }
        }
        for (int letter = ' ' + 1; letter <= '~'; letter++) {
            problems.require(glyphs.contains(letter), "The font has no rune for " + (char) letter);
        }
    }

    /** Runs {@code action} on every value with this key, at any depth. */
    private static void forEach(JsonElement json, String key, Consumer<JsonElement> action) {
        if (json.isJsonArray()) {
            json.getAsJsonArray().forEach(value -> forEach(value, key, action));
        } else if (json.isJsonObject()) {
            json.getAsJsonObject().entrySet().forEach(entry -> {
                if (entry.getKey().equals(key)) action.accept(entry.getValue());
                forEach(entry.getValue(), key, action);
            });
        }
    }
}
