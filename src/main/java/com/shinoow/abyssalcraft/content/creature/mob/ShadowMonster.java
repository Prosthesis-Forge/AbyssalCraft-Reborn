package com.shinoow.abyssalcraft.content.creature.mob;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Grip;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * A tall shadow without a face. Its arms grow as long as it wants, to seize somebody and pull them close. While no player
 * looks at it, it is sometimes somewhere else.
 */
public final class ShadowMonster extends ShadowMob {

    private static final double LONGEST_ARM = 5.0D;
    /** How long it holds a victim at most, and how much damage makes it let go. */
    private static final int HOLD = 50;
    private static final float LOOSENING = 6.0F;
    /** For so many ticks it pulls the victim close. */
    private static final double PULLING = 9.0D;
    /** The ticks between two jumps through the dark, for one that hunts and for one that only roams. */
    private static final int HUNTING_JUMPS = 120;
    private static final int ROAMING_JUMPS = 400;
    private static final double NEAREST_JUMP = 4.0D;
    private static final double FARTHEST_JUMP = 9.0D;
    private static final double SEEN_FROM = 40.0D;

    private final Grip grip = new Grip(this, this::holdingPlace);
    private Vec3 seizedAt = Vec3.ZERO;
    private int seizedSince;
    private int nextJump = HUNTING_JUMPS;

    public ShadowMonster(EntityType<? extends Monster> type, Level level) {
        super(type, level, 20);
        moves().add("attack.claw").lasts(11, 2, 10).reach(1.8D).turning(22.0F, 0.0F)
            .windingUp(tick -> {
                if (tick == 5) Blows.sound(this, "entity.phantom.flap", 0.8F, 0.7F);
            })
            .hits(() -> {
                Blows.sound(this, "entity.player.attack.sweep", 0.8F, 0.6F);
                Blows.strikeTarget(this, 2.3D, strength(1.0F));
            });
        moves().add("attack.grasp").lasts(18, 4, 18).cooldown(140).reach(1.8D, LONGEST_ARM).weight(20).turning(12.0F, 0.0F)
            .windingUp(tick -> {
                if (tick == 0) Blows.sound(this, "entity.warden.tendril_clicks", 1.2F, 0.5F);
                if (tick == 10) Blows.sound(this, "entity.vex.charge", 1.0F, 0.4F);
                if (tick % 4 == 0) Blows.cloud(this, ParticleTypes.SQUID_INK, position(), 4, 0.4D, 0.02D);
            })
            .hits(this::grasp);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createAttributes(40.0D, 8.0D, 0.25D).add(Attributes.FOLLOW_RANGE, 42.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D);
    }

    private void grasp() {
        Blows.sound(this, "entity.fishing_bobber.throw", 1.0F, 0.5F);
        LivingEntity target = getTarget();
        if (target == null || !Blows.strikeTarget(this, LONGEST_ARM + 0.5D, strength(0.6F)) || !target.isAlive()) return;
        Blows.sound(this, "entity.warden.attack_impact", 0.8F, 1.3F);
        seizedAt = target.position();
        seizedSince = tickCount;
        grip.seize(target, HOLD, LOOSENING);
    }

    /** Where the feet of the victim are held: from where it was seized to right before the shadow. */
    private Vec3 holdingPlace() {
        return seizedAt.lerp(Reach.before(this, 1.1D), Math.min((tickCount - seizedSince) / PULLING, 1.0D));
    }

    @Override
    protected double rises() {
        return LONGEST_ARM - 1.0D;
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        grip.tick();
        if (tickCount >= nextJump && (tickCount + getId()) % 20 == 0) jumpUnseen();
    }

    /** Sinks into the ground and rises from another dark place, near its victim if it has one. */
    private void jumpUnseen() {
        LivingEntity target = getTarget();
        if (isLit() || moves().current() != null || isPassenger() || grip.victim() != null || isWatched()
            || target != null && Reach.gap(this, target) < NEAREST_JUMP) return;
        nextJump = tickCount + (target == null ? ROAMING_JUMPS : HUNTING_JUMPS) + getRandom().nextInt(80);
        Vec3 middle = target == null ? position() : target.position();
        for (int tries = 0; tries < 8; tries++) {
            double angle = getRandom().nextDouble() * Math.PI * 2.0D;
            double distance = NEAREST_JUMP + getRandom().nextDouble() * (FARTHEST_JUMP - NEAREST_JUMP);
            Vec3 place = Reach.onGround(level(), middle.add(Math.cos(angle) * distance, 0.0D, Math.sin(angle) * distance));
            if (isBright(BlockPos.containing(place)) || isAnyoneAt(place)) continue;
            Vec3 left = position();
            if (!EntityCompat.blink(this, place.x, place.y, place.z)) continue;
            Blows.cloud(this, ParticleTypes.LARGE_SMOKE, left.add(0.0D, 0.8D, 0.0D), 12, 0.3D, 0.01D);
            Blows.sound(this, "entity.illusioner.mirror_move", 1.0F, 0.5F);
            if (target != null) Body.turn(this, target, 360.0F);
            moves().start(RestGoal.RISE);
            return;
        }
    }

    private boolean isAnyoneAt(Vec3 place) {
        return level().getNearestPlayer(place.x, place.y, place.z, NEAREST_JUMP - 0.5D, false) != null;
    }

    /** Whether a player has it before their eyes. */
    private boolean isWatched() {
        for (Player player : level().players()) {
            if (player.isSpectator() || player.distanceToSqr(this) > SEEN_FROM * SEEN_FROM) continue;
            Vec3 way = getEyePosition().subtract(player.getEyePosition()).normalize();
            if (way.dot(player.getViewVector(1.0F)) > 0.3D && player.hasLineOfSight(this)) return true;
        }
        return false;
    }

    @Override
    protected boolean takeDamage(DamageSource source, float amount) {
        boolean hurt = super.takeDamage(source, amount);
        if (hurt) grip.hurt(amount);
        return hurt;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.8F;
    }
}
