package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;
import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * What Sacthoth and his false images have in common: the moves with the Soul Reaper blade, the way out of the ground, and
 * the step aside.
 */
final class SacthothBlade {

    static final String SWEEP = "attack.sweep";
    static final String BACKSWEEP = "attack.backsweep";
    static final String OVERHEAD = "attack.overhead";
    static final String THRUST = "attack.thrust";
    static final String EMERGE = "misc.emerge";
    static final String SIDESTEP = "misc.sidestep";
    static final int VIOLET = 0x5B3FA8;

    /** The tick of the sweep at which the blade can come back at once, and how often of ten times it does. */
    private static final int COMES_BACK = 17;
    private static final int OFTEN = 7;
    /** A shield that was raised so many ticks before the blow, or fewer, throws the blade back. */
    private static final int PARRY = 15;
    /** The ticks of the thrust: he lies on the ground, sees his victim again, and no longer turns. */
    private static final int SUNK = 7;
    private static final int RISEN = 9;
    private static final int AIMED = 18;
    private static final int THRUSTS = 26;
    /** How far from the middle of the victim he comes out of the ground for the thrust. */
    private static final double AWAY = 5.0D;

    /** The ticks between two steps aside. In between a missile only goes through him. */
    private static final int STEADY = 60;
    private static final int COMING_OUT = 4;

    private final ModeledMob wielder;
    private final Supplier<Float> might;
    private final Runnable parried;
    private final Set<LivingEntity> met = new HashSet<>();
    private final List<Omen> omens = new ArrayList<>();
    private int steady;

    /**
     * @param might   what becomes of the damage of the wielder
     * @param parried runs when somebody has thrown the blade back
     */
    SacthothBlade(ModeledMob wielder, Supplier<Float> might, Runnable parried) {
        this.wielder = wielder;
        this.might = might;
        this.parried = parried;
    }

    /**
     * Adds the moves to those of the wielder.
     *
     * @param light when it may make a simple move
     * @param heavy when it may make one that needs a pause
     */
    void learn(Predicate<LivingEntity> light, Predicate<LivingEntity> heavy) {
        wielder.moves().add(SWEEP).lasts(12, 3, 9).reach(3.0D).turning(18.0F, 0.0F).when(light)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(wielder, "entity.phantom.flap", 1.0F, 0.6F);
            })
            .acting(tick -> {
                if (tick == 0) Blows.sound(wielder, "entity.player.attack.sweep", 1.4F, 0.6F);
                if (tick == 1) cut(3.4D, 150.0D, 0.7F, 0.4D);
            })
            .onEnd(this::forget);
        wielder.moves().add(BACKSWEEP).lasts(10, 3, 14).reach(3.0D).onCommand().turning(14.0F, 0.0F)
            .acting(tick -> {
                if (tick == 0) Blows.sound(wielder, "entity.player.attack.sweep", 1.4F, 0.45F);
                if (tick == 1) cut(3.4D, 150.0D, 0.8F, 0.7D);
            })
            .onEnd(this::forget);
        wielder.moves().add(OVERHEAD).lasts(26, 2, 28).reach(3.4D).weight(8).cooldown(80).turning(0.0F, 0.0F).when(heavy)
            .windingUp(tick -> {
                if (tick < 21) turn(12.0F);
                if (tick == 2) Blows.sound(wielder, "entity.phantom.flap", 1.2F, 0.4F);
                // He twitches as if he struck now. Whoever gets out of the way too early stands still at the blow.
                if (tick == 16) Blows.sound(wielder, "entity.player.attack.sweep", 0.7F, 1.4F);
            })
            .acting(tick -> {
                if (tick == 0) {
                    Blows.sound(wielder, "entity.warden.attack_impact", 1.6F, 0.6F);
                    for (double way = 1.8D; way < 5.0D; way++) Blows.crack(wielder, Reach.before(wielder, way), 0.4D);
                }
                cut(3.9D, 45.0D, 1.4F, 0.6D);
            })
            .onEnd(this::forget);
        wielder.moves().add(THRUST).lasts(THRUSTS, 5, 22).reach(3.0D, 14.0D).weight(16).cooldown(120).turning(0.0F, 0.0F)
            .when(heavy)
            .windingUp(this::stepThroughShadow)
            .acting(tick -> {
                if (tick == 0) {
                    Blows.sound(wielder, "item.trident.riptide_1", 1.2F, 0.6F);
                    Body.lunge(wielder, 1.1D, 0.05D);
                }
                cut(2.8D, 40.0D, 1.1F, 0.9D);
            })
            .onEnd(this::forget);
        wielder.moves().add(EMERGE).lasts(20, 0, 0).onCommand();
        wielder.moves().add(SIDESTEP).lasts(2, 5, 5).onCommand();
    }

    /** Lets the second cut follow on the first one. Runs in every tick of the wielder on the server. */
    void follow() {
        LivingEntity target = wielder.getTarget();
        if (!wielder.moves().is(SWEEP) || (int) wielder.moves().time(0.0F) != COMES_BACK || target == null) return;
        if (Reach.gap(wielder, target) <= 4.0D && wielder.getRandom().nextInt(10) < OFTEN) wielder.moves().start(BACKSWEEP);
    }

    /** Whether the wielder lies on the ground as a flat shadow. */
    boolean isSunk(float partialTick) {
        float time = wielder.moves().time(partialTick);
        return wielder.moves().is(THRUST) && time >= SUNK - 1 && time < RISEN || wielder.moves().is(EMERGE) && time < COMING_OUT;
    }

    /** Whether a shadow lets damage of this kind pass by. */
    static boolean isEvaded(DamageSource source) {
        return source.is(DamageTypes.EXPLOSION) || source.is(DamageTypes.PLAYER_EXPLOSION)
            || source.getDirectEntity() instanceof Projectile;
    }

    /** Turns the edge to a missile or an explosion and slides out of its way. In the middle of a move it goes through smoke. */
    void evade(DamageSource source) {
        if (wielder.moves().current() != null || wielder.tickCount < steady) {
            Vec3 chest = wielder.position().add(0.0D, wielder.getBbHeight() * 0.6D, 0.0D);
            Blows.cloud(wielder, ParticleTypes.LARGE_SMOKE, chest, 8, 0.3D, 0.05D);
            return;
        }
        steady = wielder.tickCount + STEADY;
        wielder.moves().start(SIDESTEP);
        Blows.sound(wielder, "entity.phantom.flap", 1.0F, 1.4F);
        Vec3 from = source.getSourcePosition();
        Vec3 way = from == null ? Body.facing(wielder) : wielder.position().subtract(from).multiply(1.0D, 0.0D, 1.0D).normalize();
        Vec3 aside = way.yRot(wielder.getRandom().nextBoolean() ? Mth.HALF_PI : -Mth.HALF_PI).scale(0.7D);
        EntityCompat.push(wielder, aside.x, 0.05D, aside.z);
    }

    private void stepThroughShadow(int tick) {
        LivingEntity target = wielder.getTarget();
        if (tick == 0) Blows.sound(wielder, "block.sculk_catalyst.bloom", 1.2F, 0.5F);
        if (tick == SUNK && target != null) {
            Vec3 place = placeAround(wielder, target, wielder.position().subtract(target.position()), AWAY);
            if (place != null) EntityCompat.blink(wielder, place.x, place.y, place.z);
            Body.turn(wielder, target, 180.0F);
            Blows.sound(wielder, "entity.illusioner.mirror_move", 1.2F, 0.5F);
        }
        if (tick > RISEN && tick < AIMED) turn(25.0F);
        if (tick == AIMED && wielder.level() instanceof ServerLevel level) {
            for (double way = 1.8D; way < 7.0D; way += 1.6D) {
                omens.add(Omen.mark(level, Reach.before(wielder, way), 0.8D, THRUSTS - AIMED, VIOLET));
            }
        }
    }

    /**
     * A place on the ground around somebody where there is room for a creature, or null.
     *
     * @param way the direction from the victim in which it is looked for first
     */
    @Nullable
    static Vec3 placeAround(Mob creature, LivingEntity victim, Vec3 way, double distance) {
        Vec3 level = way.multiply(1.0D, 0.0D, 1.0D);
        Vec3 first = (level.lengthSqr() < 0.01D ? Body.facing(victim) : level.normalize()).scale(distance);
        for (float turn : new float[] {0.0F, 35.0F, -35.0F, 75.0F, -75.0F, 120.0F, -120.0F, 180.0F}) {
            Vec3 place = Reach.onGround(creature.level(), victim.position().add(first.yRot((float) Math.toRadians(turn))));
            if (hasRoom(creature, place)) return place;
        }
        return null;
    }

    static boolean hasRoom(Mob creature, Vec3 place) {
        return creature.level().noCollision(creature,
            creature.getBoundingBox().move(place.subtract(creature.position())).deflate(0.05D));
    }

    private void turn(float most) {
        if (wielder.getTarget() != null) Body.turn(wielder, wielder.getTarget(), most);
    }

    /** Cuts everyone before the wielder whom this move has not met yet, until somebody throws the blade back. */
    private void cut(double reach, double degrees, float share, double push) {
        for (LivingEntity victim : Reach.ahead(wielder, reach, degrees)) {
            if (!met.add(victim)) continue;
            if (victim.getTicksUsingItem() <= PARRY
                && DamageCompat.isBlocked(victim, wielder.damageSources().mobAttack(wielder))) {
                Blows.sound(victim, "item.shield.block", 1.5F, 0.7F);
                parried.run();
                return;
            }
            if (Blows.strike(wielder, victim, share * might.get())) Body.knock(victim, wielder.position(), push, 0.2D);
        }
    }

    private void forget() {
        met.clear();
        omens.forEach(Omen::discard);
        omens.clear();
    }
}
