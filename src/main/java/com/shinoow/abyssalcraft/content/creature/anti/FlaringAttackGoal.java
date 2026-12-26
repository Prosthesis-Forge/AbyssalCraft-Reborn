package com.shinoow.abyssalcraft.content.creature.anti;

import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.platform.entity.ChaseGoal;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** Melee as usual, but the creature lifts its arms and flares up before each blow. It strikes as often as before. */
final class FlaringAttackGoal<T extends PathfinderMob & AntiEntity> extends Goal {

    /** In ticks, after a blow. */
    private static final int REST = 10;
    /** In blocks between the bodies: where it begins, and how far the blow reaches. */
    private static final double NEAR = 0.6D;
    private static final double BLOW = 1.1D;

    private final T creature;
    private final ChaseGoal chase;
    /** The ticks until the next blow can begin. */
    private int time;

    FlaringAttackGoal(T creature) {
        this.creature = creature;
        this.chase = new ChaseGoal(creature, 1.0D);
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return chase.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        return chase.canContinueToUse();
    }

    @Override
    public void start() {
        chase.start();
        creature.setAggressive(false);
        time = 0;
    }

    @Override
    public void stop() {
        chase.stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        chase.tick();
        LivingEntity target = creature.getTarget();
        if (target == null || creature.annihilation().hasBegun()) return;
        if (time > 0) {
            if (--time != REST) return;
            creature.setAggressive(false);
            EntityCompat.swing(creature, InteractionHand.MAIN_HAND);
            if (reaches(target, BLOW)) DamageCompat.strike(creature, target);
        } else if (reaches(target, NEAR)) {
            time = Annihilation.FLARE_TICKS + REST;
            creature.setAggressive(true);
            creature.annihilation().flare();
        }
    }

    private boolean reaches(LivingEntity target, double range) {
        return Reach.gap(creature, target) < range && creature.getSensing().hasLineOfSight(target);
    }
}
