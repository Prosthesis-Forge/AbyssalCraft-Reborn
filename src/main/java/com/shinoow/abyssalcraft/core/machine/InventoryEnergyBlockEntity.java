package com.shinoow.abyssalcraft.core.machine;

import com.shinoow.abyssalcraft.core.energy.IEnergyContainer;
import com.shinoow.abyssalcraft.core.machine.InventoryBlockEntity;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Shared persistent PE storage for energy block entities that also own an inventory. */
public abstract class InventoryEnergyBlockEntity extends InventoryBlockEntity implements IEnergyContainer {

    private final int maxEnergy;
    private float energy;

    protected InventoryEnergyBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state,
                                         int inventorySize, int maxEnergy) {
        super(type, pos, state, inventorySize);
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
        super.saveData(out);
        out.putFloat("PotEnergy", energy);
        saveEnergyData(out);
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        energy = Mth.clamp(in.getFloat("PotEnergy"), 0.0F, maxEnergy);
        loadEnergyData(in);
    }

    protected void saveEnergyData(DataWriter out) {}

    protected void loadEnergyData(DataReader in) {}
}
