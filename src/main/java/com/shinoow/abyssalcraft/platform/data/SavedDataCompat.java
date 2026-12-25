package com.shinoow.abyssalcraft.platform.data;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.function.Supplier;

//? if >=1.21 {
/*import net.minecraft.core.HolderLookup;
*///?}
//? if >=26.1 {
/*import net.minecraft.world.level.saveddata.SavedDataType;
*///?}

/** Data saved with a level. */
public abstract class SavedDataCompat extends SavedData {

    public abstract void saveData(DataWriter out);

    public abstract void loadData(DataReader in);

    /** The data of {@code level} saved under {@code name}, or a new one made by {@code create}. */
    public static <T extends SavedDataCompat> T getOrCreate(ServerLevel level, String name, Supplier<T> create) {
        ResourceLocation id = ACRef.id(name);
        //? if >=26.1 {
        /*HolderLookup.Provider registries = level.registryAccess();
        return level.getDataStorage().computeIfAbsent(new SavedDataType<>(id, create, CompoundTag.CODEC.xmap(
            tag -> loaded(create, DataCompat.read(tag, registries)), data -> DataCompat.write(registries, data::saveData)), null));
        *///?} else if >=1.21 {
        /*return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(create,
            (tag, registries) -> loaded(create, DataCompat.read(tag, registries))), id.toDebugFileName());
        *///?} else {
        return level.getDataStorage().computeIfAbsent(
            tag -> loaded(create, DataCompat.read(tag, null)), create, id.toDebugFileName());
        //?}
    }

    private static <T extends SavedDataCompat> T loaded(Supplier<T> create, DataReader in) {
        T data = create.get();
        data.loadData(in);
        return data;
    }

    //? if >=1.21 && <26.1 {
    /*@Override
    public final CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        saveData(DataCompat.writer(tag, registries));
        return tag;
    }
    *///?}
    //? if <1.21 {
    @Override
    public final CompoundTag save(CompoundTag tag) {
        saveData(DataCompat.writer(tag, null));
        return tag;
    }
    //?}
}
