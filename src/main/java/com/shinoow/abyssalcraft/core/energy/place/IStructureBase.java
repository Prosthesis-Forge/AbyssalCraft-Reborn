package com.shinoow.abyssalcraft.core.energy.place;

import com.shinoow.abyssalcraft.core.energy.AmplifierType;

/** The core of a Place of Power. */
public interface IStructureBase {

    /** What it adds to the statues that belong to it. */
    float getAmplifier(AmplifierType type);
}
