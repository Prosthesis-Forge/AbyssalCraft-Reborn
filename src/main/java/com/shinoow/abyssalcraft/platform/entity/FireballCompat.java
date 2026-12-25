package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.phys.Vec3;

/** Large fireballs that nobody has thrown. */
public final class FireballCompat {

    private static final double PULL = 0.1D;

    private FireballCompat() {}

    /** Lets a large fireball fall from {@code start}. */
    public static LargeFireball drop(ServerLevel level, Vec3 start) {
        LargeFireball fireball = MobSpawnCompat.create(EntityType.FIREBALL, level);
        fireball.setPos(start);
        fireball.setDeltaMovement(0.0D, -PULL, 0.0D);
        //? if <1.21 {
        fireball.yPower = -PULL;
        //?} else {
        /*fireball.accelerationPower = PULL;
        *///?}
        level.addFreshEntity(fireball);
        return fireball;
    }
}
