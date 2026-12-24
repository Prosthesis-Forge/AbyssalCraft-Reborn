package com.shinoow.abyssalcraft.core.save;


import java.util.List;
import java.util.UUID;
import java.util.stream.LongStream;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.item.ItemStack;

/** Writes the saved data of blocks, creatures, items and levels the same way on every Minecraft version. */
public interface DataWriter {

    /** Long arrays, stored as the compact array type of the format. */
    Codec<long[]> LONGS = Codec.LONG_STREAM.xmap(LongStream::toArray, LongStream::of);

    void putBoolean(String key, boolean value);

    void putByte(String key, byte value);

    void putShort(String key, short value);

    void putInt(String key, int value);

    void putLong(String key, long value);

    void putFloat(String key, float value);

    void putDouble(String key, double value);

    void putString(String key, String value);

    /** Writes any value its codec can encode. */
    <T> void put(String key, Codec<T> codec, T value);

    /** Writes a stack; an empty one is left out. */
    void putItem(String key, ItemStack stack);

    /** Writes the filled slots of a container under {@code Items}, the way vanilla containers do. */
    void putItems(NonNullList<ItemStack> items);

    /** Opens a nested compound. */
    DataWriter child(String key);

    /** Opens a list of compounds. */
    ListWriter list(String key);

    default void putLongs(String key, long[] values) {
        put(key, LONGS, values);
    }

    default void putStrings(String key, List<String> values) {
        put(key, Codec.STRING.listOf(), values);
    }

    /** Writes an id; {@code null} is left out. */
    default void putUuid(String key, UUID value) {
        if (value != null) put(key, UUIDUtil.CODEC, value);
    }

    /** Writes a position; {@code null} is left out. */
    default void putPos(String key, BlockPos value) {
        if (value != null) putLong(key, value.asLong());
    }

    default void putEnum(String key, Enum<?> value) {
        if (value != null) putString(key, value.name());
    }

    interface ListWriter {

        /** Appends a compound to the list. */
        DataWriter add();
    }
}
