package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.content.creature.misc.DarknessWave;
import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.misc.ShadowClaws;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/** What Sacthoth does with the shadow itself from the second phase on: he hides in it, breathes it, and reaches through it. */
final class SacthothShadows {

    static final String AMBUSH = "attack.ambush";
    static final String BREATH = "attack.breath";
    static final String HANDS = "attack.hands";

    /** The ticks of the ambush: he lies on the ground, has chosen the place, and comes out. */
    private static final int SUNK = 8;
    private static final int CHOSEN = 24;
    private static final int RISES = 33;
    private static final int AMBUSHES = 36;
    /** How far behind his victim he comes out, and how fast he glides there, in blocks a tick. */
    private static final double BEHIND = 2.2D;
    private static final double GLIDING = 0.6D;
    private static final double AMBUSHED = 2.2D;

    private static final int INHALES = 22;
    private static final int EXHALES = 32;
    private static final double BREATH_REACH = 7.0D;
    /** The breath goes from his left to his right, by so many degrees to each side, and is so wide. */
    private static final double SIDE = 45.0D;
    private static final double WIDE = 34.0D;
    /** At this distance the breath would no longer hurt. Each block closer adds one point of damage. */
    private static final float FADES = 7.5F;
    private static final int BLIND = 100;
    private static final int SLOW = 60;

    private static final int REACHES_DOWN = 10;
    private static final int GRASPS = 24;
    private static final int MOST_HANDS = 4;
    private static final double HANDS_REACH = 16.0D;
    private static final double PALM = 1.3D;
    /** How long a hand holds somebody, and how firmly. */
    private static final int HOLD = 20;
    private static final int FIRM = 6;

    private final SacthothBoss boss;
    private final Set<LivingEntity> met = new HashSet<>();
    private final List<Omen> omens = new ArrayList<>();
    @Nullable
    private Vec3 lair;

    SacthothShadows(SacthothBoss boss) {
        this.boss = boss;
    }

    void learn(Predicate<LivingEntity> when) {
        boss.moves().add(AMBUSH).lasts(AMBUSHES, 3, 24).reach(4.0D, 16.0D).weight(16).cooldown(200).throughWalls()
            .turning(0.0F, 0.0F).when(when)
            .windingUp(this::glide)
            .hits(() -> {
                Blows.sound(boss, "entity.player.attack.strong", 1.4F, 0.5F);
                Blows.cloud(boss, ParticleTypes.LARGE_SMOKE, boss.position(), 20, 0.8D, 0.04D);
                for (LivingEntity victim : Reach.near(boss, boss.position(), AMBUSHED)) {
                    if (Blows.strike(boss, victim, boss.strength(1.2F))) Body.knock(victim, boss.position(), 0.6D, 0.5D);
                }
            })
            .onEnd(this::forget);
        boss.moves().add(BREATH).lasts(INHALES, EXHALES, 20).reach(1.0D, 7.0D).weight(12).cooldown(260)
            .turning(0.0F, 0.0F).when(when)
            .windingUp(tick -> {
                if (tick == 0) Blows.sound(boss, "entity.warden.sonic_charge", 1.8F, 0.5F);
                if (tick < 16) turn(12.0F);
                Blows.cloud(boss, ParticleTypes.REVERSE_PORTAL, mouth(), 5, 0.4D, 0.05D);
            })
            .acting(this::breathe)
            .onEnd(this::forget);
        boss.moves().add(HANDS).lasts(GRASPS, 2, 28).reach(3.0D, HANDS_REACH).weight(12).cooldown(240).throughWalls()
            .turning(10.0F, 0.0F).when(when)
            .windingUp(tick -> {
                if (tick == REACHES_DOWN) mark();
            })
            .hits(this::grasp)
            .onEnd(this::forget);
    }

    /** Whether he lies on the ground as a flat shadow. */
    boolean isSunk(float partialTick) {
        float time = boss.moves().time(partialTick);
        return boss.moves().is(AMBUSH) && time >= SUNK && time < RISES;
    }

    private void glide(int tick) {
        LivingEntity target = boss.getTarget();
        if (tick == 0) Blows.sound(boss, "block.sculk_catalyst.bloom", 1.5F, 0.4F);
        if (tick >= SUNK && tick % 8 == 0) Blows.sound(boss, "particle.soul_escape", 1.0F, 0.5F);
        if (target != null && tick >= SUNK && tick <= CHOSEN) {
            lair = SacthothBlade.placeAround(boss, target, Body.facing(target).scale(-1.0D), BEHIND);
            if (lair == null) lair = target.position();
        }
        if (lair == null || tick < SUNK) return;
        if (tick == CHOSEN && boss.level() instanceof ServerLevel level) {
            omens.add(Omen.mark(level, lair, AMBUSHED, AMBUSHES - CHOSEN, SacthothBlade.VIOLET));
        }
        if (tick < RISES) {
            glideTo(lair);
        } else {
            if (tick == RISES) {
                if (boss.position().distanceToSqr(lair) > 1.0D) EntityCompat.blink(boss, lair.x, lair.y, lair.z);
                Blows.sound(boss, "entity.phantom.flap", 1.6F, 0.4F);
            }
            EntityCompat.push(boss, 0.0D, boss.getDeltaMovement().y, 0.0D);
            turn(180.0F);
        }
    }

    private void glideTo(Vec3 place) {
        Vec3 way = place.subtract(boss.position()).multiply(1.0D, 0.0D, 1.0D);
        double far = way.length();
        if (far > 0.1D) way = way.scale(Math.min(GLIDING, far) / far);
        EntityCompat.push(boss, way.x, boss.getDeltaMovement().y, way.z);
        if (far > 1.0D) boss.setYRot((float) (Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG) - 90.0F);
    }

    /** The stream turns from his left to his right and meets everybody once. */
    private void breathe(int tick) {
        if (tick % 5 == 0) Blows.sound(boss, "entity.ghast.shoot", 1.0F, 0.4F);
        double aim = SIDE * (2.0D * (tick + 1) / EXHALES - 1.0D);
        Vec3 end = boss.position().add(Vec3.directionFromRotation(0.0F, boss.getYRot() + (float) aim).scale(BREATH_REACH - 1.0D));
        Blows.cloud(boss, ParticleTypes.LARGE_SMOKE, Reach.onGround(boss.level(), end).add(0.0D, 0.6D, 0.0D), 3, 0.6D, 0.02D);
        for (LivingEntity victim : Reach.around(boss, BREATH_REACH)) {
            Vec3 way = victim.position().subtract(boss.position());
            double angle = Mth.wrapDegrees(Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG - 90.0D - boss.getYRot());
            if (Math.abs(angle - aim) > WIDE / 2.0D || CreatureKinds.isShadow(victim) || !boss.hasLineOfSight(victim)
                || !met.add(victim)) continue;
            float damage = Math.max(FADES - boss.distanceTo(victim), 1.0F);
            if (!DamageCompat.hurt(victim, ACDamageTypes.source(boss, ACDamageTypes.SHADOW), boss.strength(damage))) continue;
            DarknessWave.blind(victim, BLIND);
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, SLOW, 1));
        }
    }

    /** Marks the places of his foes. The hands come out there, wherever the foes have gone. */
    private void mark() {
        Blows.sound(boss, "entity.warden.dig", 1.5F, 0.6F);
        if (!(boss.level() instanceof ServerLevel level)) return;
        List<LivingEntity> victims = new ArrayList<>();
        if (boss.getTarget() != null) victims.add(boss.getTarget());
        for (LivingEntity foe : Reach.around(boss, HANDS_REACH)) {
            if (foe != boss.getTarget() && victims.size() < MOST_HANDS && boss.hasLineOfSight(foe)) victims.add(foe);
        }
        for (LivingEntity victim : victims) {
            omens.add(Omen.mark(level, victim.position(), PALM, GRASPS - REACHES_DOWN, SacthothBlade.VIOLET));
        }
    }

    private void grasp() {
        Blows.sound(boss, "entity.evoker_fangs.attack", 1.5F, 0.5F);
        if (!(boss.level() instanceof ServerLevel level)) return;
        float damage = boss.strength(0.5F) * (float) boss.getAttributeValue(Attributes.ATTACK_DAMAGE);
        for (Omen omen : omens) {
            ShadowClaws.rise(level, omen.position());
            for (LivingEntity victim : Reach.near(boss, omen.position(), PALM)) {
                if (!met.add(victim)
                    || !DamageCompat.hurt(victim, ACDamageTypes.source(boss, ACDamageTypes.SHADOW), damage)) continue;
                EntityCompat.push(victim, 0.0D, 0.0D, 0.0D);
                victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, HOLD, FIRM));
            }
        }
    }

    private Vec3 mouth() {
        return boss.position().add(Body.facing(boss).scale(0.8D)).add(0.0D, boss.getBbHeight() * 0.85D, 0.0D);
    }

    private void turn(float most) {
        if (boss.getTarget() != null) Body.turn(boss, boss.getTarget(), most);
    }

    private void forget() {
        met.clear();
        omens.forEach(Omen::discard);
        omens.clear();
        lair = null;
    }
}
