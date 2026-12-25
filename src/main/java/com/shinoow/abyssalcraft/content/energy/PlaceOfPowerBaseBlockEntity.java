package com.shinoow.abyssalcraft.content.energy;

import com.shinoow.abyssalcraft.content.energy.place.PlaceOfPower;
import com.shinoow.abyssalcraft.content.energy.place.PlacesOfPower;
import com.shinoow.abyssalcraft.core.energy.AmplifierType;
import com.shinoow.abyssalcraft.core.energy.place.IStructureBase;
import com.shinoow.abyssalcraft.core.machine.ACBlockEntity;
import com.shinoow.abyssalcraft.core.machine.TickingBlockEntity;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** The core of a Place of Power. Its statues belong to it as long as the whole structure stands. */
public final class PlaceOfPowerBaseBlockEntity extends ACBlockEntity implements IStructureBase, TickingBlockEntity {

    private static final int CHECK_INTERVAL = 100;

    private PlaceOfPower place;

    public PlaceOfPowerBaseBlockEntity(BlockPos pos, BlockState state) {
        super(EnergyBlocks.PLACE_OF_POWER_BASE_BE.get(), pos, state);
    }

    public void form(PlaceOfPower place) {
        this.place = place;
        place.own(level, worldPosition, worldPosition);
        setChanged();
    }

    @Override
    public void serverTick() {
        if (place != null && level.getGameTime() % CHECK_INTERVAL == 0) {
            place.own(level, worldPosition, place.stands(level, worldPosition) ? worldPosition : null);
        }
    }

    @Override
    protected void onBroken(ServerLevel level) {
        if (place != null) place.own(level, worldPosition, null);
    }

    @Override
    public float getAmplifier(AmplifierType type) {
        return place != null && type == AmplifierType.RANGE ? place.range() : 0.0F;
    }

    @Override
    protected void saveData(DataWriter out) {
        if (place != null) out.putString("Structure", place.id());
    }

    @Override
    protected void loadData(DataReader in) {
        place = PlacesOfPower.get(in.getString("Structure"));
    }
}
