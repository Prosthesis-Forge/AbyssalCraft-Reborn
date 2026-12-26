package com.shinoow.abyssalcraft.content.creature.anti;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;

/**
 * Lets a creature look as if it was played backwards: its back goes first. Only the body and the head turn around, the
 * creature itself finds its way like any other.
 */
final class BackwardsControl extends BodyRotationControl {

    /** How far the body turns in a tick, in degrees. */
    private static final float TURN = 20.0F;
    /** The square of the way in a tick from which on the game takes a creature for moving. */
    private static final double MOVING = 2.5E-7D;

    private final Mob creature;

    BackwardsControl(Mob creature) {
        super(creature);
        this.creature = creature;
    }

    @Override
    public void clientTick() {
        double x = creature.getX() - creature.xo;
        double z = creature.getZ() - creature.zo;
        float back = creature.getYRot() + 180.0F;
        if (creature.isVehicle()) {
            creature.yBodyRot = back;
            creature.yHeadRot = back;
        } else if (x * x + z * z > MOVING) {
            creature.yBodyRot = Mth.approachDegrees(creature.yBodyRot, back, TURN);
            creature.yHeadRot = Mth.rotateIfNecessary(creature.yHeadRot, creature.yBodyRot, creature.getMaxHeadYRot());
        } else {
            super.clientTick();
        }
    }
}
