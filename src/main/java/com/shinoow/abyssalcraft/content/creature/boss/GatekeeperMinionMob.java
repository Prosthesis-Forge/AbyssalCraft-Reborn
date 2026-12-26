package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animation.AnimatableManager;

import java.util.HashSet;
import java.util.Set;

/**
 * A priest of the gate. It goes through small gates of its own, lashes out with the tentacles of its back, and when it is
 * hurt, it chants until all remnants near it turn against its attacker. Whoever hurts it enough breaks off the chant.
 */
public final class GatekeeperMinionMob extends EliteMob {

    public static final String GATE = "misc.gate";
    public static final String CHANT = "misc.chant";

    private static final int VIOLET = 0xA060FF;
    private static final double SWEEP = 4.0D;
    /** The tentacles sweep from this angle on the left to the same one on the right. */
    private static final double SIDE = 100.0D;
    private static final int SWEEPING = 6;
    /** The tick of the winding up in which the other gate shows, and that in which it is through. */
    private static final int GATE_SHOWS = 4;
    private static final int THROUGH = 14;
    private static final double FARTHEST_GATE = 8.0D;
    private static final double BESIDE = 2.4D;
    private static final int CHANTING = 60;
    /** So much damage breaks off the chant. */
    private static final float CONCENTRATION = 20.0F;
    private static final int SILENCE = 300;

    private final Set<LivingEntity> swept = new HashSet<>();
    @Nullable
    private Omen omen;
    /** Where the other gate is. */
    @Nullable
    private Vec3 exit;
    /** Against whom it calls the remnants. */
    @Nullable
    private LivingEntity offender;
    private int nextChant;

    public GatekeeperMinionMob(EntityType<? extends Monster> type, Level level) {
        super(type, level, EliteKind.GATEKEEPER_MINION);
        moves().add("attack.smite").lasts(16, 2, 14).reach(1.8D).turning(16.0F, 0.0F)
            .windingUp(tick -> {
                if (tick == 4) Blows.sound(this, "entity.evoker.prepare_attack", 1.0F, 0.6F);
            })
            .hits(() -> {
                Blows.sound(this, "entity.player.attack.strong", 1.2F, 0.5F);
                Blows.crumbs(this, Reach.before(this, 1.6D), 16);
                Blows.strikeTarget(this, 2.4D, 1.0F);
            });
        moves().add("attack.sweep").lasts(18, SWEEPING, 16).cooldown(110).reach(SWEEP).turning(12.0F, 0.0F)
            .onStart(swept::clear)
            .windingUp(tick -> {
                if (tick == 0) Blows.sound(this, "entity.elder_guardian.ambient_land", 1.2F, 0.6F);
                Vec3 place = Reach.before(this, 2.2D);
                if (tick == 4 && level() instanceof ServerLevel server) omen = Omen.mark(server, place, 2.6D, 14, VIOLET);
                if (omen != null) omen.setPos(place);
            })
            .acting(this::sweep)
            .onEnd(this::forgetOmen);
        moves().add(GATE).lasts(THROUGH, 2, 14).cooldown(140).reach(4.5D, 24.0D).weight(20).harmless().turning(10.0F, 0.0F)
            .windingUp(tick -> {
                if (tick == GATE_SHOWS) openGate();
                if (tick % 3 == 0) {
                    Blows.cloud(this, ParticleTypes.REVERSE_PORTAL, position().add(0.0D, 0.3D, 0.0D), 8, 0.6D, 0.05D);
                }
            })
            .hits(this::goThrough)
            .onEnd(this::forgetOmen);
        moves().add(CHANT).lasts(CHANTING, 2, 14).onCommand().turning(4.0F, 0.0F)
            .breaksAt(CONCENTRATION, () -> {
                Blows.sound(this, "block.beacon.deactivate", 1.5F, 0.7F);
                Blows.cloud(this, ParticleTypes.LARGE_SMOKE, getEyePosition(), 20, 0.5D, 0.03D);
            })
            .windingUp(this::chant)
            .hits(() -> {
                Blows.cloud(this, ParticleTypes.REVERSE_PORTAL, getEyePosition(), 60, 0.8D, 0.3D);
                if (offender != null && offender.isAlive()) RemnantMob.callForHelp(this, offender);
            })
            .onEnd(() -> offender = null);
        moves().add(RestGoal.RISE).lasts(24, 0, 0).onCommand()
            .onStart(() -> Blows.sound(this, "entity.illusioner.mirror_move", 1.2F, 0.5F));
    }

    @Override
    protected void registerAttack() {
        Fighting.begin(this, goalSelector, 1.0D);
    }

    /** The tentacles go round from the left to the right, and meet everybody once. */
    private void sweep(int tick) {
        if (tick == 0) Blows.sound(this, "entity.player.attack.sweep", 1.5F, 0.5F);
        double passed = 2.0D * SIDE * (tick + 1) / SWEEPING - SIDE;
        for (LivingEntity victim : Reach.around(this, SWEEP + 0.4D)) {
            Vec3 way = victim.position().subtract(position());
            double angle = Mth.wrapDegrees(Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG - 90.0D - getYRot());
            if (angle > passed || angle < -SIDE || !swept.add(victim)) continue;
            if (Blows.strike(this, victim, 0.8F)) Body.knock(victim, position(), 0.9D, 0.3D);
        }
    }

    private void openGate() {
        exit = getTarget() == null ? null : findExit(getTarget());
        Blows.sound(this, "block.end_portal_frame.fill", 1.2F, 0.6F);
        if (exit != null && level() instanceof ServerLevel server) {
            omen = Omen.mark(server, exit, 1.0D, THROUGH - GATE_SHOWS, VIOLET);
        }
    }

    /** A place beside the target, or on the way to it if that is too far for one gate. */
    @Nullable
    private Vec3 findExit(LivingEntity target) {
        for (int tries = 0; tries < 10; tries++) {
            double angle = getRandom().nextDouble() * Math.PI * 2.0D;
            Vec3 way = target.position().add(Math.cos(angle) * BESIDE, 0.0D, Math.sin(angle) * BESIDE).subtract(position());
            if (way.length() > FARTHEST_GATE) way = way.normalize().scale(FARTHEST_GATE);
            Vec3 place = Reach.onGround(level(), position().add(way));
            if (level().noCollision(this, getBoundingBox().move(place.subtract(position())).deflate(0.05D))) return place;
        }
        return null;
    }

    private void goThrough() {
        if (exit != null && EntityCompat.blink(this, exit.x, exit.y, exit.z) && getTarget() != null) {
            Body.turn(this, getTarget(), 180.0F);
        }
        exit = null;
        Blows.sound(this, "entity.illusioner.mirror_move", 1.2F, 0.5F);
    }

    private void chant(int tick) {
        if (tick % 20 == 0) playSound(ModSounds.event("remnant.priest.chant"), 2.0F, 0.6F);
        if (tick % 10 == 0) Blows.sound(this, "block.respawn_anchor.charge", 0.6F, 0.6F + tick * 0.01F);
        if (tick % 3 == 0) Blows.cloud(this, ParticleTypes.ENCHANT, getEyePosition(), 10, 1.2D, 0.5D);
    }

    private void forgetOmen() {
        if (omen != null) omen.discard();
        omen = null;
    }

    @Override
    protected boolean takeDamage(DamageSource source, float amount) {
        boolean hurt = super.takeDamage(source, amount);
        if (hurt && isAlive() && source.getEntity() instanceof LivingEntity attacker && attacker != this && tickCount >= nextChant
            && !moves().is(GATE) && !moves().is(CHANT) && getRandom().nextInt(10) == 0) {
            nextChant = tickCount + SILENCE;
            moves().start(CHANT);
            offender = attacker;
        }
        return hurt;
    }

    @Override
    protected void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty) {
        super.onSpawn(level, difficulty);
        moves().start(RestGoal.RISE);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.performer(this, controllers, CreatureAnimations.Gait.WALKS, true, () -> moves().cue());
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.event("shadow.death");
    }

    @Override
    protected SoundEvent stepSound() {
        return SoundEvents.SPIDER_STEP;
    }
}
