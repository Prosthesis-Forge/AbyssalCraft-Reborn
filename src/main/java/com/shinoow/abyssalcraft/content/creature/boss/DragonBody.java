package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.move.Moves;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.platform.entity.EntityPartCompat;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;

/** The seven parts of Asorah that somebody can hit, and the course that her neck and her tail follow. */
final class DragonBody {

    private static final int REMEMBERED = 64;
    /** How many ticks the body is behind the head. The look has the same number. */
    static final int BEHIND = 7;
    /** How much neck and tail swing after the body when she stands on the ground. In the air it is 1. */
    private static final float STIFF = 0.12F;
    private static final float LOOSENING = 0.04F;

    private static final double STEEPEST = 45.0D;
    private static final double STEEPEST_GROUND = 18.0D;
    private static final double FEET = 3.5D;

    private static final double WING = 6.5D;
    private static final double FOLDED_WING = 4.5D;
    private static final double TAIL = 1.5D;
    private static final double TAIL_STEP = 3.0D;

    private final DragonBoss dragon;
    /** The course of the last ticks. The entry of the current tick is at {@link #now}. */
    private final float[] yaws = new float[REMEMBERED];
    private final double[] heights = new double[REMEMBERED];
    private int now = -1;
    private float loose = 1.0F;
    private float looseBefore = 1.0F;
    private float pitch;
    private float pitchBefore;
    /** How fast she has moved lately, in blocks per tick. */
    private double pace;
    private Vec3 before = Vec3.ZERO;

    private final EntityPartCompat.Part<DragonBoss> head;
    private final EntityPartCompat.Part<DragonBoss> body;
    private final EntityPartCompat.Part<DragonBoss> rightWing;
    private final EntityPartCompat.Part<DragonBoss> leftWing;
    private final EntityPartCompat.Part<?>[] tail;
    private final EntityPartCompat.Part<?>[] parts;

    DragonBody(DragonBoss dragon) {
        this.dragon = dragon;
        head = new EntityPartCompat.Part<>(dragon, "head", 4.5F, 4.5F);
        body = new EntityPartCompat.Part<>(dragon, "body", 7.5F, 4.5F);
        tail = new EntityPartCompat.Part<?>[] {
            new EntityPartCompat.Part<>(dragon, "tail_1", 3.0F, 3.0F),
            new EntityPartCompat.Part<>(dragon, "tail_2", 3.0F, 3.0F),
            new EntityPartCompat.Part<>(dragon, "tail_3", 3.0F, 3.0F)
        };
        rightWing = new EntityPartCompat.Part<>(dragon, "wing_1", 6.0F, 3.0F);
        leftWing = new EntityPartCompat.Part<>(dragon, "wing_2", 6.0F, 3.0F);
        parts = new EntityPartCompat.Part<?>[] {head, body, tail[0], tail[1], tail[2], rightWing, leftWing};
    }

    EntityPartCompat.Part<?>[] parts() {
        return parts;
    }

    boolean isHead(EntityPartCompat.Part<?> part) {
        return part == head;
    }

    EntityPartCompat.Part<DragonBoss> trunk() {
        return body;
    }

    void tick() {
        if (now < 0) {
            Arrays.fill(yaws, dragon.getYRot());
            Arrays.fill(heights, dragon.getY());
            before = dragon.position();
        }
        now = (now + 1) % REMEMBERED;
        yaws[now] = dragon.getYRot();
        heights[now] = dragon.getY();
        Vec3 way = dragon.position().subtract(before);
        before = dragon.position();
        pace = Mth.lerp(0.2D, pace, way.length());

        looseBefore = loose;
        loose = Mth.approach(loose, dragon.isGrounded() ? STIFF : 1.0F, LOOSENING);
        pitchBefore = pitch;
        pitch = Mth.lerp(0.35F, pitch, slope(way));
        placeParts();
    }

    /** How steeply she flies, or how steep the ground under her is, in degrees. In most moves the animation says it. */
    private float slope(Vec3 way) {
        if (dragon.isGrounded()) {
            // Only in the look.
            if (!dragon.level().isClientSide() || !dragon.isAlive()) return 0.0F;
            Vec3 ahead = direction(dragon.getYRot()).scale(FEET);
            double rise = Reach.onGround(dragon.level(), dragon.position().add(ahead)).y
                - Reach.onGround(dragon.level(), dragon.position().subtract(ahead)).y;
            return (float) Mth.clamp(Math.toDegrees(Math.atan2(rise, FEET * 2.0D)), -STEEPEST_GROUND, STEEPEST_GROUND);
        }
        Moves moves = dragon.moves();
        if (!dragon.isAlive() || moves.current() != null && !moves.is(DragonFlying.DIVE)) return 0.0F;
        double angle = Math.toDegrees(Math.atan2(way.y, Math.max(way.horizontalDistance(), 0.6D)));
        return (float) Mth.clamp(angle, -STEEPEST, STEEPEST);
    }

    float pitch(float partialTick) {
        return Mth.lerp(partialTick, pitchBefore, pitch);
    }

    boolean isWalking() {
        return pace > 0.04D;
    }

    boolean isHovering() {
        return pace < 0.3D;
    }

    /** Where she faced some ticks before the last one. A partial tick of 1 leads to the tick after that. */
    float pastYaw(int ticks, float partialTick) {
        if (now < 0) return dragon.getYRot();
        float back = back(ticks, partialTick);
        int whole = (int) back;
        return Mth.rotLerp(back - whole, yaws[index(whole)], yaws[index(whole + 1)]);
    }

    double pastY(int ticks, float partialTick) {
        if (now < 0) return dragon.getY();
        float back = back(ticks, partialTick);
        int whole = (int) back;
        return Mth.lerp(back - whole, heights[index(whole)], heights[index(whole + 1)]);
    }

    private float back(int ticks, float partialTick) {
        return ticks * Mth.lerp(partialTick, looseBefore, loose) + 1.0F - partialTick;
    }

    private int index(int ticksAgo) {
        return Math.floorMod(now - ticksAgo, REMEMBERED);
    }

    private static Vec3 direction(float yaw) {
        return Vec3.directionFromRotation(0.0F, yaw);
    }

    private void placeParts() {
        Moves moves = dragon.moves();
        float time = moves.time(0.0F);
        boolean flies = !dragon.isGrounded();
        float yaw = pastYaw(BEHIND, 1.0F);
        double middle = dragon.isLying() ? 1.9D : 3.2D;
        place(body, yaw, new Vec3(0.0D, middle, 0.0D));
        double wing = flies ? WING : FOLDED_WING;
        place(rightWing, yaw, new Vec3(wing, middle + 0.5D, 0.0D));
        place(leftWing, yaw, new Vec3(-wing, middle + 0.5D, 0.0D));
        // The head has turned already when the body follows.
        place(head, moves.current() == null ? Mth.rotLerp(0.7F, yaw, dragon.getYRot()) : yaw,
            DragonPoses.head(moves.current(), time, flies));
        boolean sweeps = moves.is(DragonOnFoot.TAIL);
        for (int index = 0; index < tail.length; index++) {
            double length = TAIL + (index + 1) * TAIL_STEP;
            if (sweeps) place(tail[index], yaw, DragonPoses.sweepingTail(index, time));
            else place(tail[index], pastYaw(12 + index * 3, 1.0F), new Vec3(0.0D, middle - index * 0.4D, -length));
        }
    }

    /** Puts the middle of a part at a place that is given as in {@link DragonPoses}. */
    private void place(EntityPartCompat.Part<?> part, float yaw, Vec3 offset) {
        double slope = Math.toRadians(pitch);
        Vec3 ahead = direction(yaw);
        double forward = offset.z * Math.cos(slope) - offset.y * Math.sin(slope);
        double up = offset.z * Math.sin(slope) + offset.y * Math.cos(slope);
        part.setPos(dragon.getX() + ahead.x * forward - ahead.z * offset.x, dragon.getY() + up - part.getBbHeight() / 2.0D,
            dragon.getZ() + ahead.z * forward + ahead.x * offset.x);
        part.setYRot(dragon.getYRot());
        part.setXRot(dragon.getXRot());
    }
}
