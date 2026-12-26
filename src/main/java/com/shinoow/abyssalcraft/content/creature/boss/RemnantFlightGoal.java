package com.shinoow.abyssalcraft.content.creature.boss;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Remnants that know no weapon run away from what the others fight. From afar they watch it. */
final class RemnantFlightGoal extends Goal {

    private static final double SPEED = 1.5D;
    private static final double SAFE = 16.0D;

    private final RemnantMob remnant;

    RemnantFlightGoal(RemnantMob remnant) {
        this.remnant = remnant;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        LivingEntity enemy = remnant.getTarget();
        return enemy != null && enemy.isAlive() && !remnant.fights() && remnant.moves().current() == null;
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity enemy = remnant.getTarget();
        return enemy != null && enemy.isAlive() && !remnant.fights();
    }

    @Override
    public void start() {
        run(remnant.getTarget());
    }

    @Override
    public void tick() {
        LivingEntity enemy = remnant.getTarget();
        if (enemy == null || !remnant.getNavigation().isDone()) return;
        if (remnant.distanceToSqr(enemy) < SAFE * SAFE) run(enemy);
        else remnant.getLookControl().setLookAt(enemy, 30.0F, 30.0F);
    }

    private void run(LivingEntity enemy) {
        Vec3 place = DefaultRandomPos.getPosAway(remnant, 16, 6, enemy.position());
        if (place != null) remnant.getNavigation().moveTo(place.x, place.y, place.z, SPEED);
    }

    @Override
    public void stop() {
        remnant.getNavigation().stop();
    }
}
