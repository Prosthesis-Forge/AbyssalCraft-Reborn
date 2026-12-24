package com.shinoow.abyssalcraft.platform.data;

import java.util.function.Consumer;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;

import net.minecraft.world.level.block.entity.BlockEntity;

/** Data that this mod keeps with block entities of any mod. */
public final class BlockDataCompat {

    private BlockDataCompat() {}

    public static DataReader read(BlockEntity blockEntity, String key) {
        return DataCompat.reader(blockEntity.getPersistentData().getCompound(key), blockEntity.getLevel().registryAccess());
    }

    public static void write(BlockEntity blockEntity, String key, Consumer<DataWriter> body) {
        blockEntity.getPersistentData().put(key, DataCompat.write(blockEntity.getLevel().registryAccess(), body));
        blockEntity.setChanged();
    }

    public static void remove(BlockEntity blockEntity, String key) {
        blockEntity.getPersistentData().remove(key);
        blockEntity.setChanged();
    }
}
