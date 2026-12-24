package com.shinoow.abyssalcraft.content.energy;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.core.machine.ACBlockEntity;
import com.shinoow.abyssalcraft.core.energy.IEnergyContainer;

/** Shared persistent PE storage for inventory-free energy block entities. */
public abstract class EnergyBlockEntity extends ACBlockEntity implements IEnergyContainer {

    private final int maxEnergy;
    private float energy;

    protected EnergyBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int maxEnergy) {
        super(type, pos, state);
        this.maxEnergy = maxEnergy;
    }

    @Override
    public final float getContainedEnergy() {
        return energy;
    }

    @Override
    public final int getMaxEnergy() {
        return maxEnergy;
    }

    @Override
    public void setEnergy(float energy) {
        float clamped = Mth.clamp(energy, 0.0F, maxEnergy);
        if (this.energy != clamped) {
            this.energy = clamped;
            setChanged();
        }
    }

    @Override
    protected void saveData(DataWriter out) {
        out.putFloat("PotEnergy", energy);
        saveEnergyData(out);
    }

    @Override
    protected void loadData(DataReader in) {
        energy = Mth.clamp(in.getFloat("PotEnergy"), 0.0F, maxEnergy);
        loadEnergyData(in);
    }

    protected void saveEnergyData(DataWriter out) {}

    protected void loadEnergyData(DataReader in) {}
}