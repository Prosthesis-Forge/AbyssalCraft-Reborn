package com.shinoow.abyssalcraft.content.creature.ghoul;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Badly wounded, a ghoul runs away once, and howls for others when it is out of reach. */
final class RetreatGoal extends Goal {

    private static final float BADLY = 0.3F;
    private static final double SPEED = 1.5D;
    private static final int SHORTEST = 30;
    private static final int LONGEST = 80;
    private static final double SAFE = 10.0D;

    private final Ghoul ghoul;
    private LivingEntity enemy;
    private int ticks;
    private boolean done;

    RetreatGoal(Ghoul ghoul) {
        this.ghoul = ghoul;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (done || ghoul.getHealth() > ghoul.getMaxHealth() * BADLY || ghoul.moves().current() != null) return false;
        enemy = ghoul.getTarget() != null ? ghoul.getTarget() : ghoul.getLastHurtByMob();
        return enemy != null && enemy.isAlive();
    }

    @Override
    public void start() {
        done = true;
        ticks = 0;
        ghoul.setTarget(null);
        ghoul.targetSelector.setControlFlag(Flag.TARGET, false);
        run();
    }

    @Override
    public boolean canContinueToUse() {
        return ticks < LONGEST && enemy.isAlive() && (ticks < SHORTEST || ghoul.distanceToSqr(enemy) < SAFE * SAFE);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (++ticks % 10 == 0 && ghoul.getNavigation().isDone()) run();
    }

    private void run() {
        Vec3 place = DefaultRandomPos.getPosAway(ghoul, 14, 5, enemy.position());
        if (place != null) ghoul.getNavigation().moveTo(place.x, place.y, place.z, SPEED);
    }

    @Override
    public void stop() {
        ghoul.targetSelector.setControlFlag(Flag.TARGET, true);
        ghoul.getNavigation().stop();
        if (!ghoul.isAlive() || !enemy.isAlive() || !ghoul.canAttack(enemy)) return;
        ghoul.setTarget(enemy);
        ghoul.moves().start(AbstractGhoul.HOWL);
    }
}
