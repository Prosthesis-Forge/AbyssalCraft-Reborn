package com.shinoow.abyssalcraft.core.energy;

/** A container that passes energy on. */
public interface IEnergyTransporter extends IEnergyContainer {

    /** Transfer range (in blocks) this transporter reaches. */
    int getTransferRange();

    /** PE pulled from the block directly behind the relay every collection cycle. */
    float getDrainQuanta();

    /** PE offered to the first visible container in front every transfer cycle. */
    float getTransferQuanta();
}
