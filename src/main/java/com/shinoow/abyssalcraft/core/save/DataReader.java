package com.shinoow.abyssalcraft.core.save;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Reads what {@link DataWriter} wrote. A missing or unreadable value gives the default. */
public interface DataReader {

    boolean getBoolean(String key, boolean fallback);

    byte getByte(String key, byte fallback);

    short getShort(String key, short fallback);

    int getInt(String key, int fallback);

    long getLong(String key, long fallback);

    float getFloat(String key, float fallback);

    double getDouble(String key, double fallback);

    String getString(String key, String fallback);

    <T> Optional<T> get(String key, Codec<T> codec);

    /** The stack, or {@link ItemStack#EMPTY}. */
    ItemStack getItem(String key);

    /** Replaces {@code items} by what {@link DataWriter#putItems} wrote. */
    void getItems(NonNullList<ItemStack> items);

    /** How many filled slots {@link DataWriter#putItems} wrote, without reading them. */
    default int itemCount() {
        return list("Items").size();
    }

    /** The nested compound, or an empty one. */
    DataReader child(String key);

    /** The compounds of the list, or an empty list. */
    List<DataReader> list(String key);

    boolean has(String key);

    Set<String> keys();

    default boolean getBoolean(String key) {
        return getBoolean(key, false);
    }

    default int getInt(String key) {
        return getInt(key, 0);
    }

    default float getFloat(String key) {
        return getFloat(key, 0.0F);
    }

    default String getString(String key) {
        return getString(key, "");
    }

    default long[] getLongs(String key) {
        return get(key, DataWriter.LONGS).orElseGet(() -> new long[0]);
    }

    default List<String> getStrings(String key) {
        return get(key, Codec.STRING.listOf()).orElseGet(List::of);
    }

    /** The id, or {@code null}. */
    default UUID getUuid(String key) {
        return get(key, UUIDUtil.CODEC).orElse(null);
    }

    /** The position, or {@code null}. */
    default BlockPos getPos(String key) {
        return has(key) ? BlockPos.of(getLong(key, 0L)) : null;
    }

    /** The constant of that name, or {@code fallback}. */
    default <E extends Enum<E>> E getEnum(String key, Class<E> type, E fallback) {
        String name = getString(key);
        for (E constant : type.getEnumConstants()) {
            if (constant.name().equals(name)) return constant;
        }
        return fallback;
    }
}
