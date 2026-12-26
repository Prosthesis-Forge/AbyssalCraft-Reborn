package com.shinoow.abyssalcraft.content.creature.move;

import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/** How a creature moves its whole body in a move. */
public final class Body {

    /** What the air leaves of a speed in each tick. */
    private static final double DRAG = 0.91D;
    /** The speed that a falling body gains in each tick. */
    private static final double GRAVITY = 0.08D;

    private Body() {}

    /** Turns a creature to a target, by so many degrees at most. */
    public static void turn(Mob creature, Entity target, float most) {
        double dx = target.getX() - creature.getX();
        double dz = target.getZ() - creature.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (most <= 0.0F || distance < 0.01D) return;
        float yaw = approach(creature.getYRot(), (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F, most);
        float pitch = (float) (-Mth.atan2(target.getEyeY() - creature.getEyeY(), distance) * Mth.RAD_TO_DEG);
        creature.setYRot(yaw);
        creature.setYHeadRot(yaw);
        creature.setXRot(approach(creature.getXRot(), pitch, most));
    }

    static float approach(float angle, float wanted, float most) {
        return angle + Mth.clamp(Mth.wrapDegrees(wanted - angle), -most, most);
    }

    /** The direction in which the body faces, level with the ground. */
    public static Vec3 facing(Entity creature) {
        return Vec3.directionFromRotation(0.0F, creature.getYRot());
    }

    /** Throws the creature forwards, in the direction it faces. The speeds are in blocks per tick. */
    public static void lunge(Mob creature, double forward, double up) {
        Vec3 way = facing(creature).scale(forward);
        EntityCompat.push(creature, way.x, up, way.z);
    }

    /** Throws the creature so that it comes down where its target is now, on the same height. */
    public static void leap(Mob creature, Entity target, double up, double fastest) {
        leap(creature, target.position(), up, fastest);
    }

    /**
     * Throws the creature so that it comes down at a place on its own height.
     *
     * @param up      the speed at the start, which decides how high and how long it flies
     * @param fastest the greatest speed over the ground
     */
    public static void leap(Mob creature, Vec3 place, double up, double fastest) {
        Vec3 way = place.subtract(creature.position()).multiply(1.0D, 0.0D, 1.0D);
        double speed = Math.min(way.length() * (1.0D - DRAG) / (1.0D - Math.pow(DRAG, flight(up))), fastest);
        way = way.normalize().scale(speed);
        // Its feet are off the ground at once, which would slow it down.
        creature.setOnGround(false);
        EntityCompat.push(creature, way.x, up, way.z);
    }

    /** How many ticks somebody is in the air who leaps with such a speed. */
    public static int flight(double up) {
        return (int) Math.ceil(up * 2.0D / GRAVITY);
    }

    /** Pushes a victim away from a place, and up. */
    public static void knock(LivingEntity victim, Vec3 from, double strength, double up) {
        double share = 1.0D - Mth.clamp(victim.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE), 0.0D, 1.0D);
        Vec3 way = victim.position().subtract(from).multiply(1.0D, 0.0D, 1.0D).normalize().scale(strength * share);
        Vec3 speed = victim.getDeltaMovement();
        EntityCompat.push(victim, speed.x * 0.5D + way.x, Math.max(speed.y, up * share), speed.z * 0.5D + way.z);
    }
}
