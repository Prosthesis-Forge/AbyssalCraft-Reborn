package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.world.entity.Entity;

/** A creature whose blows do more than deal damage. Applies to every {@code Mob} that implements it. */
public interface StrikingMob {

    /** The creature is about to strike. */
    default void beforeBlow(Entity target) {}

    /** The blow hurt its target. */
    default void afterBlow(Entity target) {}
}
