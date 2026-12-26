package com.shinoow.abyssalcraft.content.creature.mob;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** The smallest shadow. It hunts in groups, and springs at its victim out of the ground. */
public final class ShadowCreature extends ShadowMob {

    private static final String LEAP = "attack.leap";
    private static final double FARTHEST_LEAP = 5.0D;
    /** How far a creature hears from another one that it has found somebody. */
    private static final double CALL = 10.0D;

    private boolean hasHit;

    public ShadowCreature(EntityType<? extends Monster> type, Level level) {
        super(type, level, 14);
        moves().add("attack.scratch").lasts(8, 2, 7).reach(1.4D).turning(25.0F, 0.0F)
            .hits(() -> {
                Blows.sound(this, "entity.phantom.bite", 0.7F, 0.7F);
                Blows.strikeTarget(this, 1.9D, strength(0.85F));
            });
        moves().add(LEAP).lasts(11, 10, 11).cooldown(80).reach(2.0D, FARTHEST_LEAP).when(target -> !isLit()).turning(20.0F, 0.0F)
            .windingUp(tick -> {
                if (tick == 0) Blows.sound(this, "block.sculk_catalyst.bloom", 1.0F, 0.8F);
                if (tick == 7) Blows.sound(this, "entity.vex.charge", 0.8F, 0.5F);
                if (tick % 3 == 0) Blows.cloud(this, ParticleTypes.LARGE_SMOKE, position(), 3, 0.3D, 0.02D);
            })
            .acting(tick -> {
                if (tick == 0) leap();
                else if (!hasHit) hasHit = Blows.strikeTarget(this, 0.6D, strength(1.2F));
            });
    }

    private void leap() {
        hasHit = false;
        if (getTarget() != null) Body.leap(this, getTarget(), 0.36D, 0.95D);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createAttributes(20.0D, 6.0D, 0.25D).add(Attributes.FOLLOW_RANGE, 16.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D);
    }

    @Override
    protected double rises() {
        return FARTHEST_LEAP - 1.0D;
    }

    @Override
    protected void rise(LivingEntity target) {
        if (target != null && !isLit() && Reach.gap(this, target) <= FARTHEST_LEAP && hasLineOfSight(target)) moves().start(LEAP);
        else super.rise(target);
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        if ((tickCount + getId()) % 20 == 0 && getTarget() != null) callOthers(getTarget());
    }

    private void callOthers(LivingEntity target) {
        for (ShadowCreature other : level().getEntitiesOfClass(ShadowCreature.class, getBoundingBox().inflate(CALL))) {
            if (other.getTarget() == null && other.canAttack(target)) other.setTarget(target);
        }
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.3F;
    }
}
