package com.shinoow.abyssalcraft.content.creature.anti;

import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.entity.EntityTypeCompat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * What happens when an antimatter creature comes close to its ordinary counterpart: both are drawn to each other, light
 * up and hum, and after a second they go up in an explosion. Whoever gets away before that is safe.
 *
 * <p>The clients learn of it by events and work out on their own how bright the creature is.
 */
public final class Annihilation {

    private static final byte BEGIN = 100;
    private static final byte STOP = 101;
    /** The creature is about to strike. */
    private static final byte FLARE = 102;

    /** In blocks: the two feel each other from here, and lose each other from there. */
    private static final double FEEL = 4.0D;
    private static final double LOSE = 5.0D;
    private static final double TOUCH = 0.5D;
    /** In ticks: the time between two looks around, the sign before the explosion, and how long the two try to meet. */
    private static final int LOOK_AROUND = 10;
    private static final int SIGN = 20;
    private static final int PATIENCE = 60;
    /** So long it leaves its counterparts alone after something has kept it from one. */
    private static final int REST = 100;
    /** How long it flares up before a blow, in ticks, and how bright it gets. */
    static final int FLARE_TICKS = 10;
    private static final float FLARE_GLOW = 0.7F;

    /** The entity type tag {@code counterparts/<creature>} names what each creature annihilates itself with. */
    private static final Map<EntityType<?>, TagKey<EntityType<?>>> COUNTERPARTS = new ConcurrentHashMap<>();

    private final Mob creature;
    private LivingEntity counterpart;
    private int time;
    private int rest;

    /** On a client. */
    private boolean burning;
    private int flaring;
    private float glow;
    private float lastGlow;

    Annihilation(Mob creature) {
        this.creature = creature;
    }

    /** Whether the creature has found its counterpart. */
    public boolean hasBegun() {
        return counterpart != null;
    }

    /** How brightly it burns on a client, from 0 to 1. */
    public float glow(float partialTick) {
        return Mth.lerp(partialTick, lastGlow, glow);
    }

    /** The creature touches another. Returns whether that is its counterpart, which it does not push away. */
    boolean touch(Entity other) {
        if (creature.level().isClientSide() || !creature.isAlive() || !(other instanceof LivingEntity living) || !isCounterpart(living)) {
            return false;
        }
        if (counterpart == null) begin(living);
        return true;
    }

    /** Lets it flare up, as a sign before a blow. */
    void flare() {
        creature.level().broadcastEntityEvent(creature, FLARE);
        Blows.sound(creature, "entity.illusioner.prepare_mirror", 0.6F, 1.7F);
    }

    /** Takes an event on a client. Returns whether it was one of these. */
    boolean show(byte event) {
        switch (event) {
            case BEGIN -> burning = true;
            case STOP -> burning = false;
            case FLARE -> flaring = FLARE_TICKS;
            default -> {
                return false;
            }
        }
        return true;
    }

    void tick() {
        if (creature.level().isClientSide()) {
            lastGlow = glow;
            if (burning) glow = Math.min(1.0F, glow + 1.0F / SIGN);
            else if (flaring > 0) glow = Math.min(FLARE_GLOW, glow + FLARE_GLOW / FLARE_TICKS);
            else glow = Math.max(0.0F, glow - 0.125F);
            if (flaring > 0) flaring--;
        } else if (creature.isAlive()) {
            if (counterpart == null) lookAround();
            else approach();
        }
    }

    private void lookAround() {
        if (rest > 0) {
            rest--;
        } else if ((creature.tickCount + creature.getId()) % LOOK_AROUND == 0) {
            creature.level().getEntitiesOfClass(LivingEntity.class, creature.getBoundingBox().inflate(FEEL),
                    other -> other != creature && other.isAlive() && !other.isSpectator() && isCounterpart(other)
                        && Reach.gap(creature, other) < FEEL && creature.hasLineOfSight(other))
                .stream().findFirst().ifPresent(this::begin);
        }
    }

    private void begin(LivingEntity other) {
        counterpart = other;
        time = 0;
        creature.level().broadcastEntityEvent(creature, BEGIN);
        Blows.sound(creature, "block.respawn_anchor.charge", 1.0F, 0.6F);
    }

    private void approach() {
        double gap = Reach.gap(creature, counterpart);
        if (!counterpart.isAlive() || counterpart.level() != creature.level() || gap > LOSE || ++time > PATIENCE) {
            letGo();
        } else if (time >= SIGN && gap < TOUCH) {
            explode();
        } else {
            draw(creature, counterpart);
            // A player shall be able to run away.
            if (counterpart instanceof Mob other) draw(other, creature);
            hum();
        }
    }

    private void letGo() {
        counterpart = null;
        rest = REST;
        creature.level().broadcastEntityEvent(creature, STOP);
    }

    /** The longer it lasts, the harder it pulls. */
    private void draw(Mob one, Entity other) {
        one.getNavigation().stop();
        one.getLookControl().setLookAt(other, 30.0F, 30.0F);
        Vec3 way = other.position().subtract(one.position());
        if (!(one instanceof Bat)) way = way.multiply(1.0D, 0.0D, 1.0D);
        one.setDeltaMovement(one.getDeltaMovement().add(way.normalize().scale(0.03D + 0.1D * Math.min(1.0D, (double) time / SIGN))));
    }

    private void hum() {
        if (time % 4 == 1) {
            Blows.sound(creature, "block.amethyst_block.resonate", 1.2F, 0.5F + 1.3F * Math.min(1.0F, (float) time / SIGN));
        }
        for (Entity one : new Entity[]{creature, counterpart}) {
            Blows.cloud(one, ParticleTypes.ELECTRIC_SPARK, one.getBoundingBox().getCenter(), 1 + time / 5, one.getBbWidth(), 0.05D);
        }
    }

    private void explode() {
        float strength = ACConfig.nuclearAntimatterExplosions.get() ? ACConfig.antimatterExplosionSize.get() : 5.0F;
        creature.level().explode(creature, creature.getX(), creature.getY(), creature.getZ(), strength, Level.ExplosionInteraction.MOB);
        creature.discard();
    }

    /** The players meet their counterparts unharmed, unless the hardcore mode is on. */
    private boolean isCounterpart(LivingEntity other) {
        if (other instanceof Player) return creature instanceof AntiPlayer && ACConfig.hardcoreMode.get();
        return EntityTypeCompat.is(other.getType(), COUNTERPARTS.computeIfAbsent(creature.getType(),
            type -> CreatureKinds.tag("counterparts/" + EntityType.getKey(type).getPath())));
    }
}
