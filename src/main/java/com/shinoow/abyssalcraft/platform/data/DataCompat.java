package com.shinoow.abyssalcraft.platform.data;

import com.mojang.serialization.Codec;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

//? if >=1.21 && <26.1 {
/*import com.mojang.serialization.DynamicOps;
import net.minecraft.resources.RegistryOps;
*///?}
//? if >=26.1 {
/*import com.mojang.serialization.MapCodec;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?} else {
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
//?}

/** Implements {@link DataWriter} and {@link DataReader} on the data format of each Minecraft version. */
public final class DataCompat {

    private DataCompat() {}

    /** Collects what {@code body} writes. {@code registries} is needed for item stacks from 1.21 on. */
    public static CompoundTag write(HolderLookup.Provider registries, Consumer<DataWriter> body) {
        //? if >=26.1 {
        /*TagValueOutput output = registries == null ? TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING)
            : TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        body.accept(writer(output));
        return output.buildResult();
        *///?} else {
        CompoundTag tag = new CompoundTag();
        body.accept(writer(tag, registries));
        return tag;
        //?}
    }

    /** Adds what {@code body} writes to the data in {@code tag}. */
    public static void add(CompoundTag tag, HolderLookup.Provider registries, Consumer<DataWriter> body) {
        CompoundTag added = write(registries, body);
        for (String key : /*? if >=26.1 {*//*added.keySet()*//*?} else {*/added.getAllKeys()/*?}*/) tag.put(key, added.get(key));
    }

    public static DataReader read(CompoundTag tag, HolderLookup.Provider registries) {
        //? if >=26.1 {
        /*return reader(TagValueInput.create(ProblemReporter.DISCARDING, registries == null ? RegistryAccess.EMPTY : registries, tag));
        *///?} else {
        return reader(tag, registries);
        //?}
    }

    /** What a reader sees of the data {@code body} writes. */
    public static DataReader written(HolderLookup.Provider registries, Consumer<DataWriter> body) {
        return read(write(registries, body), registries);
    }

    //? if >=26.1 {
    /*public static DataWriter writer(ValueOutput output) {
        return new ValueWriter(output);
    }

    public static DataReader reader(ValueInput input) {
        return new ValueReader(input);
    }

    private record ValueWriter(ValueOutput out) implements DataWriter {

        @Override public void putBoolean(String key, boolean value) { out.putBoolean(key, value); }
        @Override public void putByte(String key, byte value) { out.putByte(key, value); }
        @Override public void putShort(String key, short value) { out.putShort(key, value); }
        @Override public void putInt(String key, int value) { out.putInt(key, value); }
        @Override public void putLong(String key, long value) { out.putLong(key, value); }
        @Override public void putFloat(String key, float value) { out.putFloat(key, value); }
        @Override public void putDouble(String key, double value) { out.putDouble(key, value); }
        @Override public void putString(String key, String value) { out.putString(key, value); }
        @Override public <T> void put(String key, Codec<T> codec, T value) { out.store(key, codec, value); }
        @Override public void putItems(NonNullList<ItemStack> items) { ContainerHelper.saveAllItems(out, items); }
        @Override public DataWriter child(String key) { return new ValueWriter(out.child(key)); }

        @Override
        public void putItem(String key, ItemStack stack) {
            if (!stack.isEmpty()) out.store(key, ItemStack.CODEC, stack);
        }

        @Override
        public ListWriter list(String key) {
            ValueOutput.ValueOutputList list = out.childrenList(key);
            return () -> new ValueWriter(list.addChild());
        }
    }

    private record ValueReader(ValueInput in) implements DataReader {

        @Override public boolean getBoolean(String key, boolean fallback) { return in.getBooleanOr(key, fallback); }
        @Override public byte getByte(String key, byte fallback) { return in.getByteOr(key, fallback); }
        @Override public short getShort(String key, short fallback) { return (short) in.getShortOr(key, fallback); }
        @Override public int getInt(String key, int fallback) { return in.getIntOr(key, fallback); }
        @Override public long getLong(String key, long fallback) { return in.getLongOr(key, fallback); }
        @Override public float getFloat(String key, float fallback) { return in.getFloatOr(key, fallback); }
        @Override public double getDouble(String key, double fallback) { return in.getDoubleOr(key, fallback); }
        @Override public String getString(String key, String fallback) { return in.getStringOr(key, fallback); }
        @Override public <T> Optional<T> get(String key, Codec<T> codec) { return in.read(key, codec); }
        @Override public ItemStack getItem(String key) { return in.read(key, ItemStack.CODEC).orElse(ItemStack.EMPTY); }
        @Override public DataReader child(String key) { return new ValueReader(in.childOrEmpty(key)); }
        @Override public boolean has(String key) { return in.read(key, ExtraCodecs.NBT).isPresent(); }

        @Override
        public void getItems(NonNullList<ItemStack> items) {
            items.clear();
            ContainerHelper.loadAllItems(in, items);
        }

        @Override
        public List<DataReader> list(String key) {
            List<DataReader> result = new ArrayList<>();
            for (ValueInput child : in.childrenListOrEmpty(key)) result.add(new ValueReader(child));
            return result;
        }

        @Override
        public Set<String> keys() {
            return in.read(MapCodec.assumeMapUnsafe(CompoundTag.CODEC)).map(CompoundTag::keySet).orElse(Set.of());
        }
    }
    *///?} else {
    public static DataWriter writer(CompoundTag tag, HolderLookup.Provider registries) {
        return new TagWriter(tag, registries);
    }

    public static DataReader reader(CompoundTag tag, HolderLookup.Provider registries) {
        return new TagReader(tag, registries);
    }

    private record TagWriter(CompoundTag tag, HolderLookup.Provider registries) implements DataWriter {

        @Override public void putBoolean(String key, boolean value) { tag.putBoolean(key, value); }
        @Override public void putByte(String key, byte value) { tag.putByte(key, value); }
        @Override public void putShort(String key, short value) { tag.putShort(key, value); }
        @Override public void putInt(String key, int value) { tag.putInt(key, value); }
        @Override public void putLong(String key, long value) { tag.putLong(key, value); }
        @Override public void putFloat(String key, float value) { tag.putFloat(key, value); }
        @Override public void putDouble(String key, double value) { tag.putDouble(key, value); }
        @Override public void putString(String key, String value) { tag.putString(key, value); }

        @Override
        public <T> void put(String key, Codec<T> codec, T value) {
            //? if >=1.21 {
            /*codec.encodeStart(ops(registries), value).result().ifPresent(encoded -> tag.put(key, encoded));
            *///?} else {
            codec.encodeStart(NbtOps.INSTANCE, value).result().ifPresent(encoded -> tag.put(key, encoded));
            //?}
        }

        @Override
        public void putItem(String key, ItemStack stack) {
            if (stack.isEmpty()) return;
            //? if >=1.21 {
            /*tag.put(key, stack.save(registries));
            *///?} else {
            tag.put(key, stack.save(new CompoundTag()));
            //?}
        }

        @Override
        public void putItems(NonNullList<ItemStack> items) {
            //? if >=1.21 {
            /*ContainerHelper.saveAllItems(tag, items, registries);
            *///?} else {
            ContainerHelper.saveAllItems(tag, items);
            //?}
        }

        @Override
        public DataWriter child(String key) {
            CompoundTag child = new CompoundTag();
            tag.put(key, child);
            return new TagWriter(child, registries);
        }

        @Override
        public ListWriter list(String key) {
            ListTag list = new ListTag();
            tag.put(key, list);
            return () -> {
                CompoundTag child = new CompoundTag();
                list.add(child);
                return new TagWriter(child, registries);
            };
        }
    }

    private record TagReader(CompoundTag tag, HolderLookup.Provider registries) implements DataReader {

        private boolean number(String key) {
            return tag.contains(key, Tag.TAG_ANY_NUMERIC);
        }

        @Override public boolean getBoolean(String key, boolean fallback) { return number(key) ? tag.getBoolean(key) : fallback; }
        @Override public byte getByte(String key, byte fallback) { return number(key) ? tag.getByte(key) : fallback; }
        @Override public short getShort(String key, short fallback) { return number(key) ? tag.getShort(key) : fallback; }
        @Override public int getInt(String key, int fallback) { return number(key) ? tag.getInt(key) : fallback; }
        @Override public long getLong(String key, long fallback) { return number(key) ? tag.getLong(key) : fallback; }
        @Override public float getFloat(String key, float fallback) { return number(key) ? tag.getFloat(key) : fallback; }
        @Override public double getDouble(String key, double fallback) { return number(key) ? tag.getDouble(key) : fallback; }

        @Override
        public String getString(String key, String fallback) {
            return tag.contains(key, Tag.TAG_STRING) ? tag.getString(key) : fallback;
        }

        @Override
        public <T> Optional<T> get(String key, Codec<T> codec) {
            Tag value = tag.get(key);
            if (value == null) return Optional.empty();
            //? if >=1.21 {
            /*return codec.parse(ops(registries), value).result();
            *///?} else {
            return codec.parse(NbtOps.INSTANCE, value).result();
            //?}
        }

        @Override
        public ItemStack getItem(String key) {
            CompoundTag stack = tag.getCompound(key);
            if (stack.isEmpty()) return ItemStack.EMPTY;
            //? if >=1.21 {
            /*return ItemStack.parseOptional(registries, stack);
            *///?} else {
            return ItemStack.of(stack);
            //?}
        }

        @Override
        public void getItems(NonNullList<ItemStack> items) {
            items.clear();
            //? if >=1.21 {
            /*ContainerHelper.loadAllItems(tag, items, registries);
            *///?} else {
            ContainerHelper.loadAllItems(tag, items);
            //?}
        }

        @Override
        public DataReader child(String key) {
            return new TagReader(tag.getCompound(key), registries);
        }

        @Override
        public List<DataReader> list(String key) {
            ListTag list = tag.getList(key, Tag.TAG_COMPOUND);
            List<DataReader> result = new ArrayList<>(list.size());
            for (int index = 0; index < list.size(); index++) {
                result.add(new TagReader(list.getCompound(index), registries));
            }
            return result;
        }

        @Override
        public boolean has(String key) {
            return tag.contains(key);
        }

        @Override
        public Set<String> keys() {
            return tag.getAllKeys();
        }
    }
    //?}

    //? if >=1.21 && <26.1 {
    /*private static DynamicOps<Tag> ops(HolderLookup.Provider registries) {
        return registries == null ? NbtOps.INSTANCE : RegistryOps.create(NbtOps.INSTANCE, registries);
    }
    *///?}
}
