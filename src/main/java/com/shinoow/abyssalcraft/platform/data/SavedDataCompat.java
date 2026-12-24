package com.shinoow.abyssalcraft.platform.data;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.function.Supplier;

//? if >=1.21 {
/*import net.minecraft.core.HolderLookup;
*///?}

/** Data saved with a level. */
public abstract class SavedDataCompat extends SavedData {

    //? if >=1.21 {
    /*@Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        saveData(DataCompat.writer(tag, registries));
        return tag;
    }
    *///?} else {
    @Override
    public CompoundTag save(CompoundTag tag) {
        saveData(DataCompat.writer(tag, null));
        return tag;
    }
    //?}

    public abstract void saveData(DataWriter out);

    public abstract void loadData(DataReader in);

    /** The data of {@code level} saved under {@code name}, or a new one made by {@code create}. */
    public static <T extends SavedDataCompat> T getOrCreate(ServerLevel level, String name, Supplier<T> create) {
        //? if >=1.21 {
        /*return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(create,
            (tag, registries) -> loaded(create, DataCompat.reader(tag, registries))), name);
        *///?} else {
        return level.getDataStorage().computeIfAbsent(
            tag -> loaded(create, DataCompat.reader(tag, null)), create, name);
        //?}
    }

    private static <T extends SavedDataCompat> T loaded(Supplier<T> create, DataReader in) {
        T data = create.get();
        data.loadData(in);
        return data;
    }
}
