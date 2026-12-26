package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;

/** Runs after the target as in melee, but leaves the blows to somebody else. */
public final class ChaseGoal extends MeleeAttackGoal {

    public ChaseGoal(PathfinderMob creature, double speed) {
        super(creature, speed, true);
    }

    @Override
    protected void checkAndPerformAttack(LivingEntity target/*? if <1.21 {*/, double distance/*?}*/) {}
}
