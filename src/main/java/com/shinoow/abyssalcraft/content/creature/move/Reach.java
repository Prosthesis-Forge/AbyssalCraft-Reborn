package com.shinoow.abyssalcraft.content.creature.move;

import com.shinoow.abyssalcraft.content.plague.Faction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Predicate;

/** Whom a move meets. Distances are those between bodies, so a large creature reaches from its skin on. */
public final class Reach {

    private static final double STEP_UP = 3.0D;
    private static final int STEP_DOWN = 4;

    private Reach() {}

    /** The distance between the bodies of two entities, 0 if they touch. */
    public static double gap(Entity from, Entity to) {
        AABB a = from.getBoundingBox();
        AABB b = to.getBoundingBox();
        return new Vec3(gap(a.minX, a.maxX, b.minX, b.maxX), gap(a.minY, a.maxY, b.minY, b.maxY),
            gap(a.minZ, a.maxZ, b.minZ, b.maxZ)).length();
    }

    private static double gap(double fromA, double toA, double fromB, double toB) {
        return Math.max(0.0D, Math.max(fromA - toB, fromB - toA));
    }

    /** Whether a creature would hurt the other one: it is alive, no friend, and no player whom nothing can hurt. */
    public static boolean isFoe(Mob creature, LivingEntity other) {
        return other != creature && other.isAlive() && creature.canAttack(other) && !Faction.areFriends(creature, other);
    }

    /** All foes around a creature. */
    public static List<LivingEntity> around(Mob creature, double range) {
        return foes(creature, creature.getBoundingBox().inflate(range), other -> gap(creature, other) <= range);
    }

    /** All foes before a creature, in a fan of so many degrees. */
    public static List<LivingEntity> ahead(Mob creature, double range, double degrees) {
        return foes(creature, creature.getBoundingBox().inflate(range),
            other -> gap(creature, other) <= range && isAhead(creature, other, degrees));
    }

    /** All foes whose bodies come closer to a place than the radius, seen from above, and are at about its height. */
    public static List<LivingEntity> near(Mob creature, Vec3 place, double radius) {
        return foes(creature, new AABB(place, place).inflate(radius, 2.5D, radius), other -> {
            AABB box = other.getBoundingBox();
            double dx = place.x - Mth.clamp(place.x, box.minX, box.maxX);
            double dz = place.z - Mth.clamp(place.z, box.minZ, box.maxZ);
            return dx * dx + dz * dz <= radius * radius;
        });
    }

    /** Whether the other one stands in a fan of so many degrees before a creature. Whoever touches its middle does. */
    public static boolean isAhead(Entity creature, Entity other, double degrees) {
        AABB box = other.getBoundingBox();
        Vec3 way = new Vec3(Mth.clamp(creature.getX(), box.minX, box.maxX) - creature.getX(), 0.0D,
            Mth.clamp(creature.getZ(), box.minZ, box.maxZ) - creature.getZ());
        return way.lengthSqr() < 1.0E-4D
            || way.normalize().dot(Body.facing(creature)) >= Math.cos(Math.toRadians(degrees / 2.0D));
    }

    /** Whether a place is behind a creature: more than so many degrees away from where it faces. */
    public static boolean isBehind(Entity creature, @Nullable Vec3 place, double degrees) {
        if (place == null) return false;
        Vec3 way = place.subtract(creature.position()).multiply(1.0D, 0.0D, 1.0D).normalize();
        return way.dot(Body.facing(creature)) < Math.cos(Math.toRadians(degrees));
    }

    /** Where a blow comes from: the place of whoever has struck or shot, or null if nobody has. */
    @Nullable
    public static Vec3 origin(DamageSource source) {
        return source.getEntity() == null ? source.getSourcePosition() : source.getEntity().position();
    }

    /** A place on the ground before a creature, so many blocks from its middle. */
    public static Vec3 before(Entity creature, double distance) {
        return onGround(creature.level(), creature.position().add(Body.facing(creature).scale(distance)));
    }

    /**
     * The ground at a place, up to three blocks above and four below it, or the place itself if there is none. It lies on
     * top of what one sees: feet sink into muck, but a sign must not.
     */
    public static Vec3 onGround(Level level, Vec3 place) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (double y = place.y + STEP_UP; y > place.y - STEP_DOWN; y--) {
            pos.set(place.x, y - 0.5D, place.z);
            VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
            if (shape.isEmpty() || !level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()) continue;
            double seen = level.getBlockState(pos).getShape(level, pos).max(Direction.Axis.Y);
            return new Vec3(place.x, pos.getY() + Math.max(shape.max(Direction.Axis.Y), seen), place.z);
        }
        return place;
    }

    private static List<LivingEntity> foes(Mob creature, AABB box, Predicate<LivingEntity> test) {
        return creature.level().getEntitiesOfClass(LivingEntity.class, box, other -> isFoe(creature, other) && test.test(other));
    }
}
