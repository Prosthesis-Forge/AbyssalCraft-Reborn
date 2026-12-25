package com.shinoow.abyssalcraft.dev.data;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.platform.data.DataCompat;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;
import com.shinoow.abyssalcraft.platform.world.content.StructureNbtCompat;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

/** The hand-written resources of the mod together with the generated ones. */
public final class ResourceFiles {

    private static final String JSON = ".json";

    private final Path generated;

    ResourceFiles(Path generated) {
        this.generated = generated;
    }

    /** Whether the mod, the game or the loader has the file. */
    boolean exists(Datagen.Kind kind, String id) {
        return find(kind, id) != null || ResourceFiles.class.getClassLoader().getResource(kind.path(id)) != null;
    }

    /** A file of the mod. */
    JsonObject json(Datagen.Kind kind, String id) {
        Path file = find(kind, id);
        if (file == null) throw new IllegalStateException("Missing " + kind.path(id));
        return read(file);
    }

    private Path find(Datagen.Kind kind, String id) {
        if (Datagen.isWritten(kind.path(id))) return generated.resolve(kind.path(id));
        Path source = Datagen.resources().resolve(kind.sourcePath(id));
        return Files.isRegularFile(source) ? source : null;
    }

    /** Every file of a kind in the namespace of the mod, by its name. */
    Map<String, JsonObject> all(Datagen.Kind kind) {
        Map<String, JsonObject> files = new TreeMap<>();
        collect(generated.resolve(kind.path("any")).getParent(), files);
        collect(Datagen.resources().resolve(kind.sourcePath("any")).getParent(), files);
        return files;
    }

    /** The hand-written files in a folder of the mod's data, by their names. */
    Map<String, JsonObject> data(String folder) {
        Map<String, JsonObject> files = new TreeMap<>();
        collect(Datagen.resources().resolve("data/" + ModInfo.MOD_ID + "/" + folder), files);
        return files;
    }

    /** The structure templates, by their names. */
    Map<String, DataReader> templates() {
        Path folder = Datagen.resources().resolve(Datagen.Kind.STRUCTURE.sourcePath("any")).getParent();
        Map<String, DataReader> templates = new TreeMap<>();
        try (Stream<Path> paths = Files.walk(folder)) {
            for (Path path : (Iterable<Path>) paths.filter(Files::isRegularFile)::iterator) {
                try (InputStream stream = Files.newInputStream(path)) {
                    templates.put(name(folder, path), DataCompat.read(StructureNbtCompat.readCompressed(stream), null));
                }
            }
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
        return templates;
    }

    /** The entries of every Necronomicon, by book and by name. */
    Map<String, Map<String, JsonObject>> bookEntries() {
        Path books = generated.resolve("assets/" + ModInfo.MOD_ID + "/patchouli_books");
        Map<String, Map<String, JsonObject>> entries = new TreeMap<>();
        try (Stream<Path> paths = Files.list(books)) {
            paths.forEach(book -> collect(book.resolve("en_us/entries"),
                entries.computeIfAbsent(book.getFileName().toString(), name -> new TreeMap<>())));
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
        return entries;
    }

    private void collect(Path folder, Map<String, JsonObject> files) {
        if (!Files.isDirectory(folder)) return;
        try (Stream<Path> paths = Files.walk(folder)) {
            paths.filter(path -> path.toString().endsWith(JSON) && !isLeftOver(path)).forEach(path -> {
                String name = name(folder, path);
                files.put(name.substring(0, name.length() - JSON.length()), read(path));
            });
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    /** Whether an earlier run wrote the file and this one did not; the game deletes it at the end. */
    private boolean isLeftOver(Path file) {
        return file.startsWith(generated) && !Datagen.isWritten(name(generated, file));
    }

    private static String name(Path folder, Path file) {
        return folder.relativize(file).toString().replace('\\', '/');
    }

    /** A hand-written file in the assets of the mod. */
    static Path asset(String path) {
        return Datagen.resources().resolve("assets/" + ModInfo.MOD_ID + "/" + path);
    }

    /** What the mod adds to the pictures that blocks may show. */
    static JsonObject blockAtlas() {
        return read(Datagen.resources().resolve("assets/minecraft/atlases/blocks.json"));
    }

    public static JsonObject assetJson(String path) {
        return read(asset(path));
    }

    private static JsonObject read(Path file) {
        try (InputStream stream = Files.newInputStream(file)) {
            return JsonParser.parseString(new String(stream.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Not a JSON object: " + file, exception);
        }
    }
}
