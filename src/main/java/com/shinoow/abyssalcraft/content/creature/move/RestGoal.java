package com.shinoow.abyssalcraft.content.creature.move;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.function.BooleanSupplier;

/**
 * Lets a creature lie still, as a statue, a heap of bones or a dead tree, until somebody comes close or hurts it. It
 * needs the moves {@link #REST}, a state, and {@link #RISE}. The goal needs a higher priority than those of walking.
 */
public final class RestGoal<T extends Mob & Performer> extends Goal {

    public static final String REST = "misc.rest";
    public static final String RISE = "misc.rise";

    private final T creature;
    private final double waking;
    private final int calm;
    private final BooleanSupplier place;
    private int since;

    /**
     * @param waking how close a player wakes the creature, 0 if only blows do
     * @param calm   how many ticks it has been without a target before it lies down
     * @param place  whether it would lie down here and now
     */
    public RestGoal(T creature, double waking, int calm, BooleanSupplier place) {
        this.creature = creature;
        this.waking = waking;
        this.calm = calm;
        this.place = place;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        // Asked every other tick.
        since = creature.getTarget() != null || creature.moves().current() != null || creature.hurtTime > 0 ? 0 : since + 2;
        return since >= calm && intruder() == null && place.getAsBoolean();
    }

    @Override
    public boolean canContinueToUse() {
        return creature.moves().is(REST) && creature.hurtTime == 0 && creature.getTarget() == null && intruder() == null
            && place.getAsBoolean();
    }

    @Override
    public void start() {
        creature.moves().start(REST);
        creature.targetSelector.setControlFlag(Flag.TARGET, false);
    }

    @Override
    public void stop() {
        since = 0;
        creature.targetSelector.setControlFlag(Flag.TARGET, true);
        if (!creature.isAlive()) return;
        if (creature.moves().is(REST)) creature.moves().start(RISE);
        LivingEntity waker = creature.hurtTime > 0 ? creature.getLastHurtByMob() : intruder();
        if (waker != null && creature.canAttack(waker)) creature.setTarget(waker);
    }

    @Nullable
    private Player intruder() {
        Player player = creature.level().getNearestPlayer(creature, waking);
        return player != null && creature.canAttack(player) ? player : null;
    }
}
