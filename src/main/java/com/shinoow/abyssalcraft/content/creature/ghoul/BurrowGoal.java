package com.shinoow.abyssalcraft.content.creature.ghoul;

import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** When the night is over, a ghoul that nobody sees and nobody has named goes back into the ground. */
final class BurrowGoal extends Goal {

    private static final double UNSEEN = 10.0D;

    private final AbstractGhoul ghoul;
    /** It has seen a night. Where there is none, it stays. */
    private boolean night;

    BurrowGoal(AbstractGhoul ghoul) {
        this.ghoul = ghoul;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if ((ghoul.tickCount + ghoul.getId()) % 40 > 1) return false;
        if (LevelCompat.isNight(ghoul.level())) {
            night = true;
            return false;
        }
        return night && mayLeave() && ghoul.onGround() && ghoul.moves().current() == null && AbstractGhoul.isSoft(ghoul.level(), ghoul.blockPosition());
    }

    private boolean mayLeave() {
        return ghoul.getTarget() == null && !ghoul.isAngry() && !ghoul.hasCustomName() && !ghoul.isPersistenceRequired()
            && !ghoul.requiresCustomPersistence() && ghoul.level().getNearestPlayer(ghoul, UNSEEN) == null;
    }

    @Override
    public void start() {
        ghoul.leave();
    }

    @Override
    public boolean canContinueToUse() {
        return ghoul.moves().is(AbstractGhoul.BURROW) && mayLeave();
    }

    @Override
    public void stop() {
        if (ghoul.isAlive()) ghoul.stay();
    }
}
