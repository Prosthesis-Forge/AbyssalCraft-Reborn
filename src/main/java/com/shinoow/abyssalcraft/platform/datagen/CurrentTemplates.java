package com.shinoow.abyssalcraft.platform.datagen;

//? if >=1.21 {
/*import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/^*
 * Brings the structure templates, which have the form of 1.20.1, to the running version. Otherwise the game does it each
 * time it first needs a template, and the first one after a start stops the server for almost half a second.
 ^/
final class CurrentTemplates {

    private static final String FOLDER = "data/abyssalcraft/structure";

    private CurrentTemplates() {}

    static void write(Datagen.Sink sink) {
        try (Stream<Path> files = Files.walk(Datagen.resources().resolve(FOLDER))) {
            List<Path> templates = files.filter(Files::isRegularFile).sorted().toList();
            for (Path template : templates) {
                sink.converted(Datagen.resources().relativize(template).toString().replace('\\', '/'), current(template));
            }
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private static byte[] current(Path template) throws IOException {
        CompoundTag old = NbtIo.readCompressed(template, NbtAccounter.unlimitedHeap());
        CompoundTag current = DataFixTypes.STRUCTURE.updateToCurrentVersion(DataFixers.getDataFixer(), old, NbtUtils.getDataVersion(old, 0));
        NbtUtils.addCurrentDataVersion(current);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        NbtIo.writeCompressed(current, bytes);
        return bytes.toByteArray();
    }
}
*///?}
