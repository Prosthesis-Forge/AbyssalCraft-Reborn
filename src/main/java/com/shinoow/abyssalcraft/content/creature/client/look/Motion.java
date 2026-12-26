package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/**
 * What a creature does in this frame, and the motions that several creatures share. All angles are in radians.
 *
 * @param steps  how far the creature has walked
 * @param stride how fast it walks, from 0 to 1
 * @param age    its age in ticks
 * @param blow   how far a melee attack has come, from 0 to 1
 * @param phase  a number of its own that keeps creatures out of step with each other
 * @param dying  how far its death has come, from 0 to 1
 */
record Motion(float steps, float stride, float age, float headYaw, float headPitch, float blow, float phase, float dying) {

    static final float DEGREE = Mth.DEG_TO_RAD;

    static Motion of(LivingEntity creature, float partialTick) {
        boolean walks = creature.isAlive() && !creature.isPassenger();
        float bodyYaw = Mth.rotLerp(partialTick, creature.yBodyRotO, creature.yBodyRot);
        float headYaw = Mth.rotLerp(partialTick, creature.yHeadRotO, creature.yHeadRot);
        return new Motion(
            walks ? creature.walkAnimation.position(partialTick) : 0.0F,
            walks ? Math.min(creature.walkAnimation.speed(partialTick), 1.0F) : 0.0F,
            creature.tickCount + partialTick,
            Mth.wrapDegrees(headYaw - bodyYaw) * DEGREE,
            Mth.lerp(partialTick, creature.xRotO, creature.getXRot()) * DEGREE,
            EntityCompat.swingProgress(creature, partialTick),
            creature.getId() % 10,
            creature.deathTime == 0 ? 0.0F : Mth.clamp((creature.deathTime + partialTick) / 20.0F, 0.0F, 1.0F));
    }

    /** The swing of the left arm and right leg while walking. The other limbs swing the opposite way. */
    float swing(float amplitude) {
        return Mth.cos(steps * 0.6662F) * amplitude * stride;
    }

    /** A slow wave for idle parts, from -1 to 1. */
    float wave(float speed, float offset) {
        return Mth.sin(age * speed + phase + offset);
    }

    /** Rises and falls once during a blow, fast at the start. */
    float hit() {
        float rest = 1.0F - blow;
        return Mth.sin((1.0F - rest * rest * rest * rest) * Mth.PI);
    }

    void look(Bones bones, String head) {
        bones.turn(head, headPitch, headYaw, 0.0F);
    }

    void swingArms(Bones bones, String right, String left) {
        bones.turnX(right, -swing(1.0F));
        bones.turnX(left, swing(1.0F));
    }

    void swingLegs(Bones bones, String right, String left, float amplitude) {
        bones.turnX(right, swing(amplitude));
        bones.turnX(left, -swing(amplitude));
    }

    /** Swings the right arm down on the target, like a vanilla attack. */
    void strikeRight(Bones bones, String arm) {
        strike(bones, arm, 1.0F);
    }

    void strikeLeft(Bones bones, String arm) {
        strike(bones, arm, -1.0F);
    }

    void strikeBoth(Bones bones, String right, String left) {
        strikeRight(bones, right);
        strikeLeft(bones, left);
    }

    private void strike(Bones bones, String arm, float side) {
        if (blow <= 0.0F) return;
        float swing = Mth.sin(blow * Mth.PI);
        float twist = Mth.sin(Mth.sqrt(blow) * Mth.TWO_PI) * 0.2F;
        bones.turn(arm, -hit() * 1.2F + swing * (headPitch - 0.7F) * 0.75F, twist * 2.0F * side,
            swing * -0.4F * side);
    }

    /** Lets a part hang loosely: it waves forwards and backwards and a little to the sides. */
    void sway(Bones bones, String part, float speed, float offset, float forward, float aside) {
        bones.turn(part, wave(speed, offset) * forward * DEGREE, 0.0F,
            wave(speed, offset + Mth.HALF_PI) * aside * DEGREE);
    }
}
