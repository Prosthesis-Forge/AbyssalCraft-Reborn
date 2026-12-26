package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

/**
 * The staff of J'zahar after he has let go of it. It circles him upright. Now and then it lies down, which is the sign,
 * and then sweeps once around him: one can jump over it, or stand closer to him or farther away than it reaches.
 */
final class JzaharStaff {

    /** The ticks in which it lies down, goes around, and stands up again. */
    private static final int LOWERING = 30;
    private static final int SWEEPING = 80;
    private static final int RISING = 16;
    private static final int LENGTH = LOWERING + SWEEPING + RISING;
    private static final int PAUSE = 170;
    /** The degrees that it goes on in a tick while it stands. */
    private static final float CIRCLING = 1.5F;
    /** Where it begins and ends when it lies, in blocks from the middle of its master. */
    private static final double INNER = 2.1D;
    private static final double OUTER = 6.5D;
    /** How high above the ground it goes. */
    private static final double HEIGHT = 0.6D;
    private static final float SHARE = 0.5F;
    /** The synced number is the angle at which a sweep begins, and above it a count of the sweeps. */
    private static final int ANGLES = 360;
    private static final int COUNTS = 1000;

    private final JzaharBoss master;
    private final Set<LivingEntity> hit = new HashSet<>();
    private int pause = PAUSE / 2;
    /** The last sweep that a client knows of, or less than 0 before the first tick. */
    private int seen = -1;
    /** The ticks since the last sweep began. */
    private int time = LENGTH;
    /** Where it is, in degrees like those of the body of a creature. */
    private float angle;
    private float angleBefore;
    private float start;

    JzaharStaff(JzaharBoss master) {
        this.master = master;
    }

    /** Runs in every tick on both sides while the staff is free. */
    void tick() {
        angleBefore = angle;
        if (time < LENGTH) time++;
        if (master.level().isClientSide()) follow();
        else if (time >= LENGTH && --pause <= 0 && master.getTarget() != null && master.canSweep()) begin();
        if (time >= LENGTH) angle += CIRCLING;
        else if (time <= LOWERING) angle += Mth.wrapDegrees(start - angle) / (LOWERING - time + 1);
        else angle = start + 360.0F * round((time - LOWERING) / (float) SWEEPING);
        if (time > LOWERING && time <= LOWERING + SWEEPING && !master.level().isClientSide()) strike();
    }

    /** Slow at the beginning and at the end. */
    private static float round(float progress) {
        float share = Mth.clamp(progress, 0.0F, 1.0F);
        return share * share * (3.0F - 2.0F * share);
    }

    private void begin() {
        int degrees = Mth.floor(Mth.positiveModulo(angle, ANGLES));
        master.showSweep(degrees + (master.sweep() / ANGLES + 1) % COUNTS * ANGLES);
        pause = PAUSE;
        lieDown(degrees);
        Blows.sound(master, "block.respawn_anchor.deplete", 2.0F, 0.6F);
        Blows.sound(master, "item.trident.return", 2.0F, 0.5F);
    }

    private void follow() {
        int told = master.sweep();
        // Whoever comes later does not see a sweep that is long over.
        if (seen >= 0 && told != seen) lieDown(told % ANGLES);
        seen = told;
    }

    private void lieDown(int degrees) {
        hit.clear();
        start = degrees;
        time = 0;
    }

    private void strike() {
        if ((time - LOWERING) % 20 == 1) Blows.sound(master, "entity.player.attack.sweep", 1.5F, 0.4F);
        for (LivingEntity victim : Reach.around(master, OUTER)) {
            if (!isTouched(victim) || !hit.add(victim) || !Blows.strike(master, victim, SHARE)) continue;
            Vec3 behind = victim.position().subtract(Vec3.directionFromRotation(0.0F, angle + 90.0F));
            Body.knock(victim, behind, 0.6D, 0.3D);
        }
    }

    private boolean isTouched(LivingEntity victim) {
        double half = victim.getBbWidth() * 0.5D;
        Vec3 way = victim.position().subtract(master.position());
        double distance = way.horizontalDistance();
        if (distance + half < INNER || distance - half > OUTER || way.y > HEIGHT
            || way.y + victim.getBbHeight() < 0.0D) return false;
        float yaw = (float) (Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG) - 90.0F;
        float width = (float) (Math.atan2(half, distance) * Mth.RAD_TO_DEG);
        float passed = Mth.wrapDegrees(angle - yaw);
        return passed > -width && passed < angle - angleBefore + width;
    }

    float angle(float partialTick) {
        return angleBefore + Mth.wrapDegrees(angle - angleBefore) * partialTick;
    }

    /** How far it lies down, from 0 to 1. */
    float lying(float partialTick) {
        float now = time + partialTick;
        return round(Math.min(now / LOWERING, (LENGTH - now) / RISING));
    }
}
