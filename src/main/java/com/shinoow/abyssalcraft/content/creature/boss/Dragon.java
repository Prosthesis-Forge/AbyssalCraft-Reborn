package com.shinoow.abyssalcraft.content.creature.boss;

/** A dragon that remembers its course for a few seconds, so that neck and tail can follow it. */
public interface Dragon {

    /** The direction it flew in some ticks ago, in degrees. At 0 it flies north. */
    float pastYaw(int ticks, float partialTick);

    double pastY(int ticks, float partialTick);
}
