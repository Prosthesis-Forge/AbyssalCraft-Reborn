package com.shinoow.abyssalcraft.platform.entity;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.data.DataCompat;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;

//? if >=26.1 {
/*import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
*///?} else {
import net.minecraft.nbt.CompoundTag;
//?}

/** A dropped item with saved data of its own. */
public abstract class ItemEntityCompat extends ItemEntity {

    protected ItemEntityCompat(EntityType<? extends ItemEntity> type, Level level) {
        super(type, level);
    }

    protected abstract void saveData(DataWriter out);

    protected abstract void loadData(DataReader in);

    //? if >=26.1 {
    /*@Override
    public final void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        saveData(DataCompat.writer(output));
    }

    @Override
    public final void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        loadData(DataCompat.reader(input));
    }
    *///?} else {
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
    //?}
}
