package com.shinoow.abyssalcraft.core.energy;

/** A block entity that holds energy. */
public interface IEnergyContainer {

    /** The Potential Energy currently stored. */
    float getContainedEnergy();

    /** The maximum Potential Energy this container can hold. */
    int getMaxEnergy();

    /** Set the stored Potential Energy. */
    void setEnergy(float energy);

    /** Adds energy and returns what did not fit. */
    default float addEnergy(float energy) {
        float added = Math.min(getMaxEnergy() - getContainedEnergy(), energy);
        if (added <= 0) return Math.max(0.0F, energy);
        setEnergy(getContainedEnergy() + added);
        return energy - added;
    }

    /** Takes energy out, as far as there is some, and returns how much it was. */
    default float consumeEnergy(float energy) {
        float consumed = Math.min(getContainedEnergy(), energy);
        if (consumed <= 0) return 0.0F;
        setEnergy(getContainedEnergy() - consumed);
        return consumed;
    }

    /** Whether others may put energy into it now. */
    default boolean canAcceptPE() {
        return getContainedEnergy() < getMaxEnergy();
    }

    /** Whether others may take energy out of it now. */
    default boolean canTransferPE() {
        return getContainedEnergy() > 0;
    }
}
