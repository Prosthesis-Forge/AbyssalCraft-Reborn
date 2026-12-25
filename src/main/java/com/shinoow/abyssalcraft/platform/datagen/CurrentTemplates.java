package com.shinoow.abyssalcraft.platform.datagen;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

//? if >=1.21 {
/*import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
*///?}

/**
 * Brings the structure templates, which have the form of 1.20.1, to the running version. Otherwise the game does it each
 * time it first needs a template, and the first one after a start stops the server for almost half a second.
 */
public final class CurrentTemplates {

    /** The key under which the palette of a template names a block. */
    public static final String BLOCK = /*? if >=26.4 {*//*"id"*//*?} else {*/"Name"/*?}*/;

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
        try (InputStream stream = Files.newInputStream(template)) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            NbtIo.writeCompressed(read(stream), bytes);
            return bytes.toByteArray();
        }
    }

    /** Reads a hand-written template in the form of the running version. */
    public static CompoundTag read(InputStream stream) throws IOException {
        //? if >=1.21 {
        /*CompoundTag old = NbtIo.readCompressed(stream, NbtAccounter.unlimitedHeap());
        CompoundTag current = DataFixTypes.STRUCTURE.updateToCurrentVersion(DataFixers.getDataFixer(), old, NbtUtils.getDataVersion(old, 0));
        NbtUtils.addCurrentDataVersion(current);
        return current;
        *///?} else {
        return NbtIo.readCompressed(stream);
        //?}
    }
}
