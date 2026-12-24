package com.shinoow.abyssalcraft.platform.entity;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.data.DataCompat;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;

/** A dropped item with saved data of its own. */
public abstract class ItemEntityCompat extends ItemEntity {

    protected ItemEntityCompat(EntityType<? extends ItemEntity> type, Level level) {
        super(type, level);
    }

    protected abstract void saveData(DataWriter out);

    protected abstract void loadData(DataReader in);

    @Override
    public final void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        saveData(DataCompat.writer(tag, level().registryAccess()));
    }

    @Override
    public final void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        loadData(DataCompat.reader(tag, level().registryAccess()));
    }
}
