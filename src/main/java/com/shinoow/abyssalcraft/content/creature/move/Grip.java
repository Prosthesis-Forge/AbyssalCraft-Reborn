package com.shinoow.abyssalcraft.content.creature.move;

import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/**
 * The grip of a creature on a victim. The victim is pulled to a place and not carried, so that it can still turn around
 * and defend itself. Enough damage to the creature loosens the grip.
 */
public final class Grip {

    /** A victim that is farther from its place than this has got away. */
    private static final double LOST = 6.0D;

    private final Mob creature;
    private final Supplier<Vec3> place;
    @Nullable
    private LivingEntity victim;
    private int ticks;
    private float strength;

    /** @param place where the feet of the victim are held */
    public Grip(Mob creature, Supplier<Vec3> place) {
        this.creature = creature;
        this.place = place;
    }

    /**
     * @param ticks    how long the creature holds the victim at most
     * @param strength how much damage it takes to loosen the grip
     */
    public void seize(LivingEntity victim, int ticks, float strength) {
        this.victim = victim;
        this.ticks = ticks;
        this.strength = strength;
    }

    @Nullable
    public LivingEntity victim() {
        return victim;
    }

    /** Has to run in every tick on the server. */
    public void tick() {
        if (victim == null) return;
        if (--ticks < 0 || !creature.isAlive() || !victim.isAlive() || victim.level() != creature.level()
            || !creature.canAttack(victim) || victim.distanceToSqr(place.get()) > LOST * LOST) {
            release();
            return;
        }
        Vec3 way = place.get().subtract(victim.position()).scale(0.5D);
        EntityCompat.push(victim, way.x, way.y + 0.04D, way.z);
        victim.fallDistance = 0.0F;
    }

    /** The creature has lost health. */
    public void hurt(float amount) {
        strength -= amount;
        if (strength <= 0.0F) release();
    }

    public void release() {
        victim = null;
    }
}
