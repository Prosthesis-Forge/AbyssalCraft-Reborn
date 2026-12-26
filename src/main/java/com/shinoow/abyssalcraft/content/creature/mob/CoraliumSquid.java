package com.shinoow.abyssalcraft.content.creature.mob;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.content.creature.move.Grip;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.content.creature.projectile.InkProjectile;
import com.shinoow.abyssalcraft.content.creature.projectile.ProjectileEntities;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * A hunter of the deep. It hangs in the dark with folded arms and lets its lamp swing until somebody comes near. Then it
 * blinds them with ink, seizes them with its feelers, also from the shore, and drags them down.
 */
public final class CoraliumSquid extends ModeledSquid {

    private static final String DRAG = "misc.drag";
    private static final String STRANDED = "misc.stranded";

    private static final double SIGHT = 7.0D;
    private static final double LOST = 10.0D;
    private static final double WAKING = 4.5D;
    private static final int CALM = 200;
    /** It only lies in wait where it is darker than this. */
    private static final int DUSK = 8;

    private static final float LASH_DAMAGE = 1.5F;
    private static final float BITE_DAMAGE = 1.0F;
    private static final double FEELERS = 3.7D;
    private static final int HOLD_TICKS = 70;
    /** So much damage loosens its feelers. */
    private static final float STRENGTH = 3.0F;
    private static final double WIDEST_PREY = 1.5D;

    private static final double HUNTING = 0.16D;
    private static final double FLEEING = 0.28D;
    private static final double DRIFTING = 0.05D;
    private static final int FLIGHT_TICKS = 40;

    private final Grip grip = new Grip(this, () -> position().add(Body.facing(this).scale(1.2D)).add(0.0D, -0.5D, 0.0D));
    /** For so many ticks it still keeps away from its target. */
    private int flight;
    /** Where it pulls a victim, away from the shore. */
    private Vec3 homewards = Vec3.ZERO;

    public CoraliumSquid(EntityType<? extends Squid> type, Level level) {
        super(type, level);
        moves().add("attack.lash").lasts(12, 2, 14).reach(1.1D)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(this, "entity.glow_squid.ambient", 1.0F, 0.6F);
            })
            .hits(this::lash);
        moves().add("attack.ink").lasts(14, 3, 13).cooldown(100).reach(2.5D, 8.0D)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(this, "entity.guardian.attack", 0.6F, 0.5F);
            })
            .hits(this::squirt);
        moves().add("attack.seize").lasts(16, 3, 15).cooldown(180).reach(1.2D, FEELERS - 0.2D).weight(20)
            .when(target -> target.getBbWidth() < WIDEST_PREY)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(this, "block.respawn_anchor.charge", 0.8F, 1.7F);
            })
            .acting(tick -> {
                if (tick == 0) seize();
                if (tick == 2 && grip.victim() != null) moves().start(DRAG);
            });
        moves().add(DRAG).lastsUntilStopped().windingUp(this::drag);
        moves().add(RestGoal.REST).lastsUntilStopped();
        moves().add(RestGoal.RISE).lasts(8, 6, 10).onCommand().hits(() -> Blows.sound(this, "entity.glow_squid.squirt", 1.2F, 0.5F));
        moves().add(STRANDED).lastsUntilStopped();
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new RestGoal<>(this, WAKING, CALM,
            () -> isAtHome() && level().getMaxLocalRawBrightness(blockPosition()) < DUSK));
        Fighting.stand(this, goalSelector);
        goalSelector.addGoal(2, new Swim());
    }

    private void lash() {
        Blows.sound(this, "entity.dolphin.attack", 1.0F, 0.6F);
        for (LivingEntity victim : Reach.ahead(this, 1.6D, 150.0D)) {
            if (DamageCompat.hurt(victim, damageSources().mobAttack(this), LASH_DAMAGE)) Infection.coralium(victim);
        }
    }

    private void squirt() {
        Blows.sound(this, "entity.glow_squid.squirt", 1.2F, 0.7F);
        Vec3 mouth = position().add(Body.facing(this).scale(0.6D)).add(0.0D, 0.4D, 0.0D);
        Blows.cloud(this, ParticleTypes.SQUID_INK, mouth, 12, 0.2D, 0.05D);
        // The thrust drives it backwards.
        setDeltaMovement(getDeltaMovement().subtract(Body.facing(this).scale(0.35D)));
        InkProjectile ink = MobSpawnCompat.create(ProjectileEntities.INK_PROJECTILE.get(), level());
        LivingEntity target = getTarget();
        if (ink == null || target == null) return;
        ink.setOwner(this);
        ink.absMoveTo(mouth.x, mouth.y, mouth.z, getYRot(), getXRot());
        double dx = target.getX() - mouth.x;
        double dz = target.getZ() - mouth.z;
        double dy = target.getEyeY() - mouth.y + Math.sqrt(dx * dx + dz * dz) * 0.08D;
        ink.shoot(dx, dy, dz, 1.6F, 3.0F);
        level().addFreshEntity(ink);
    }

    private void seize() {
        Blows.sound(this, "entity.player.attack.sweep", 1.0F, 1.4F);
        LivingEntity target = getTarget();
        if (target == null || Reach.gap(this, target) > FEELERS || !Reach.isAhead(this, target, 60.0D) || !hasLineOfSight(target)
            || !DamageCompat.hurt(target, damageSources().mobAttack(this), BITE_DAMAGE) || target.getBbWidth() >= WIDEST_PREY) return;
        Infection.coralium(target);
        homewards = Body.facing(this).scale(-0.1D);
        grip.seize(target, HOLD_TICKS, STRENGTH);
    }

    private void drag(int tick) {
        LivingEntity victim = grip.victim();
        if (victim == null) {
            moves().stop();
            flight = FLIGHT_TICKS;
            return;
        }
        if (tick % 8 == 0) Blows.cloud(this, ParticleTypes.BUBBLE, victim.position().add(0.0D, 1.0D, 0.0D), 8, 0.3D, 0.1D);
        if (tick % 25 != 24) return;
        Blows.sound(this, "entity.fox.bite", 1.0F, 0.6F);
        DamageCompat.hurt(victim, damageSources().mobAttack(this), BITE_DAMAGE);
    }

    @Override
    protected void onHurt(float amount) {
        grip.hurt(amount);
        if (grip.victim() == null) flight = FLIGHT_TICKS;
    }

    @Override
    protected void serverStep() {
        grip.tick();
        if (flight > 0) flight--;
        if (moves().is(STRANDED)) {
            if (isAtHome()) moves().stop();
        } else if (!isAtHome() && onGround() && moves().current() == null) {
            moves().start(STRANDED);
        }
        if ((tickCount + getId()) % 10 == 0 && !moves().is(RestGoal.REST)) watch();
    }

    /** Looks for a player, and gives up one who has got away. */
    private void watch() {
        LivingEntity target = getTarget();
        if (target == null) {
            Player player = level().getNearestPlayer(this, SIGHT);
            if (player != null && canAttack(player)) setTarget(player);
        } else if (!target.isAlive() || !canAttack(target) || distanceToSqr(target) > LOST * LOST) {
            setTarget(null);
        }
    }

    @Override
    protected Vec3 gaze() {
        if (grip.victim() != null || moves().is(STRANDED)) return Vec3.ZERO;
        LivingEntity target = getTarget();
        return target == null ? course : target.getBoundingBox().getCenter().subtract(getBoundingBox().getCenter());
    }

    @Override
    protected float agility() {
        return switch (moves().phase()) {
            case WINDING_UP -> 14.0F;
            case ACTING -> 2.0F;
            case RECOVERING -> 0.0F;
            default -> 8.0F;
        };
    }

    @Override
    public void push(Entity entity) {
        if (!level().isClientSide()) Infection.coralium(entity);
        super.push(entity);
    }

    /** Drifts about, comes up to its target with its arms ahead, and leaves it backwards. */
    private final class Swim extends Goal {

        private Vec3 drift = Vec3.ZERO;

        private Swim() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return isAtHome();
        }

        @Override
        public void tick() {
            LivingEntity target = getTarget();
            if (grip.victim() != null) course = homewards.add(0.0D, -0.12D, 0.0D);
            else if (flight > 0) course = away(target == null ? getLastHurtByMob() : target);
            else if (target != null) course = towards(target);
            else course = drift();
        }

        private Vec3 away(LivingEntity other) {
            Vec3 way = other == null ? Body.facing(CoraliumSquid.this).scale(-1.0D) : position().subtract(other.position()).multiply(1.0D, 0.0D, 1.0D);
            return way.normalize().scale(FLEEING).add(0.0D, -0.05D, 0.0D);
        }

        private Vec3 towards(LivingEntity target) {
            double gap = Reach.gap(CoraliumSquid.this, target);
            if (gap < 0.7D) return Vec3.ZERO;
            Vec3 way = target.getBoundingBox().getCenter().subtract(getBoundingBox().getCenter());
            return way.normalize().scale(Math.min(HUNTING, 0.04D + gap * 0.06D));
        }

        private Vec3 drift() {
            if (drift == Vec3.ZERO || getRandom().nextInt(40) == 0) {
                double angle = getRandom().nextDouble() * Mth.TWO_PI;
                drift = new Vec3(Math.cos(angle) * DRIFTING, (getRandom().nextDouble() - 0.6D) * DRIFTING, Math.sin(angle) * DRIFTING);
            }
            return drift;
        }

        @Override
        public void stop() {
            course = Vec3.ZERO;
        }
    }
}
