package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.move.Reach;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * How J'zahar moves in a fight. As a scholar he keeps some blocks between himself and his target, but he does not run
 * away for long. As the gate he runs after it.
 */
final class JzaharPaceGoal extends Goal {

    private static final int THINKING = 10;
    /** He comes closer from this distance on, stops at the second one, and steps back at the third. */
    private static final double FAR = 11.0D;
    private static final double ENOUGH = 7.0D;
    private static final double CLOSE = 3.0D;
    /** The pause between two retreats. */
    private static final int STANDING_HIS_GROUND = 120;
    private static final double RUNNING = 1.35D;

    private final JzaharBoss master;
    private int wait;
    private int retreatAt;
    private boolean retreating;

    JzaharPaceGoal(JzaharBoss master) {
        this.master = master;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = master.getTarget();
        return target != null && target.isAlive() && master.moves().current() == null;
    }

    @Override
    public void start() {
        wait = 0;
    }

    @Override
    public void stop() {
        retreating = false;
        master.getNavigation().stop();
    }

    @Override
    public void tick() {
        LivingEntity target = master.getTarget();
        if (target == null) return;
        master.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (--wait > 0) return;
        wait = adjustedTickDelay(THINKING);
        double distance = Reach.gap(master, target);
        if (master.phase() == 3) {
            if (distance > 1.0D) master.getNavigation().moveTo(target, RUNNING);
            else master.getNavigation().stop();
        } else if (distance > FAR || !master.hasLineOfSight(target)) {
            retreating = false;
            master.getNavigation().moveTo(target, 1.0D);
        } else if (distance < CLOSE && master.tickCount >= retreatAt) {
            retreat(target);
        } else if (!retreating && distance < ENOUGH || master.getNavigation().isDone()) {
            retreating = false;
            master.getNavigation().stop();
        }
    }

    private void retreat(LivingEntity target) {
        Vec3 place = DefaultRandomPos.getPosAway(master, 9, 4, target.position());
        retreatAt = master.tickCount + STANDING_HIS_GROUND;
        retreating = place != null && master.getNavigation().moveTo(place.x, place.y, place.z, 1.2D);
    }
}
