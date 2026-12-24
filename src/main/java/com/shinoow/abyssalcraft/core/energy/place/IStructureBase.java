package com.shinoow.abyssalcraft.core.energy.place;

import com.shinoow.abyssalcraft.core.energy.AmplifierType;

/** The block entity that holds a Place of Power together. */
public interface IStructureBase {

    IPlaceOfPower getMultiblock();

    void setMultiblock(IPlaceOfPower multiblock);

    /** Bridge to {@link IPlaceOfPower#getAmplifier(AmplifierType)}. */
    float getAmplifier(AmplifierType type);
}
