package com.shinoow.abyssalcraft.content.creature.ai;

import java.util.EnumSet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

/** Swells like a creeper: starts close to the target and stops when the target gets away. */
public class SwellGoal<T extends Mob & SwellingMob> extends Goal {

    private final T swellingMob;
    private LivingEntity target;

    public SwellGoal(T swellingMob) {
        this.swellingMob = swellingMob;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        LivingEntity current = swellingMob.getTarget();
        return swellingMob.getSwellState() > 0
            || (current != null && swellingMob.distanceToSqr(current) < 9.0D);
    }

    @Override
    public void start() {
        swellingMob.getNavigation().stop();
        this.target = swellingMob.getTarget();
    }

    @Override
    public void stop() {
        this.target = null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (target == null
            || swellingMob.distanceToSqr(target) > 49.0D
            || !swellingMob.getSensing().hasLineOfSight(target)) {
            swellingMob.setSwellState(-1);
        } else {
            swellingMob.setSwellState(1);
        }
    }
}
