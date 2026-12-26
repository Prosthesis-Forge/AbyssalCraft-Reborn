package com.shinoow.abyssalcraft.content.creature.shoggoth;

import com.shinoow.abyssalcraft.content.creature.behavior.Acid;
import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Grip;
import com.shinoow.abyssalcraft.content.creature.move.Move;
import com.shinoow.abyssalcraft.content.creature.move.Moves;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.projectile.AcidProjectile;
import com.shinoow.abyssalcraft.content.creature.projectile.ProjectileEntities;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * How a shoggoth fights. All slap with an arm that grows out of them. The usual ones drag somebody in and swallow them
 * for a while, and the greater ones rain acid.
 */
final class ShoggothFight {

    private static final String SLAP_LOW = "attack.slap_low";
    private static final String DRAG = "attack.drag";
    private static final String SWALLOW = "attack.swallow";
    private static final String DISGORGE = "attack.disgorge";

    /** How far the arm reaches that drags victims in. */
    private static final double ARM = 5.5D;
    /** The ticks of the drag in which the arm shoots out, begins to come back, and is back. */
    private static final int ARM_SHOT = 16;
    private static final int ARM_OUT = 18;
    private static final int ARM_BACK = 27;
    /** Together with the drag this is less than four seconds. */
    private static final int DIGESTING = 60;
    private static final int HELD = 78;
    /** So much damage to the shoggoth frees whom it has swallowed. */
    private static final float LOOSENING = 8.0F;

    /** How long a greater shoggoth stares before it throws, and when in that time it marks where its acid comes down. */
    private static final int STARING = 20;
    private static final int MARKING = 6;
    private static final double SPLASH = 1.25D;
    private static final int FAN_DROPS = 5;
    private static final int VOLLEY_DROPS = 6;
    private static final int VOLLEY_FLIGHT = 30;
    private static final int SIGN = 0xA6E04A;
    /** What a thrown thing keeps of its speed in a tick, and what it falls faster. */
    private static final double KEPT = 0.99D;
    private static final double GRAVITY = 0.03D;

    private final Shoggoth shoggoth;
    private final ShoggothSize size;
    private final Moves moves;
    private final Grip grip;
    /** Whom it spits out again. */
    private LivingEntity swallowed;
    private final List<Omen> marks = new ArrayList<>();
    /** How many drops it has thrown at the marks, and how long each one flies. */
    private int thrown;
    private int flight;
    private int spitDelay;

    ShoggothFight(Shoggoth shoggoth, ShoggothSize size) {
        this.shoggoth = shoggoth;
        this.size = size;
        moves = shoggoth.moves();
        grip = new Grip(shoggoth, this::placeOfVictim);
        double touch = size == ShoggothSize.GREATER ? 2.0D : 1.5D;
        for (String slap : List.of("attack.slap_right", "attack.slap_left", SLAP_LOW)) {
            moves.add(slap).lasts(11, 2, 11).reach(touch).turning(20.0F, 0.0F)
                .when(target -> shoggoth.isFlat() == slap.equals(SLAP_LOW))
                .onStart(() -> Blows.sound(shoggoth, "entity.slime.squish_small", 0.8F, 0.6F))
                .hits(() -> {
                    Blows.sound(shoggoth, "entity.slime.attack", 1.0F, 0.6F);
                    Blows.strikeTarget(shoggoth, touch + 0.8D, 1.0F);
                });
        }
        if (size == ShoggothSize.GREATER) {
            rain("attack.acid_fan", true).lasts(STARING, FAN_DROPS, 19).reach(1.5D, 7.0D).acting(tick -> throwDrops(1));
            rain("attack.acid_volley", false).lasts(STARING, VOLLEY_DROPS / 2, 21).reach(5.0D, 16.0D).acting(tick -> throwDrops(2));
            return;
        }
        moves.add("attack.spit").lasts(14, 2, 12).reach(3.5D, 15.0D).turning(20.0F, 0.0F).when(target -> maySpit())
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(shoggoth, "entity.slime.squish", 1.0F, 0.5F);
            })
            .hits(this::spit);
        if (size == ShoggothSize.NORMAL) addSwallowing();
    }

    private void addSwallowing() {
        moves.add(DRAG).lasts(ARM_SHOT, 12, 10).cooldown(200).reach(2.0D, 5.0D).turning(14.0F, 0.0F)
            .when(target -> !shoggoth.isFlat())
            .windingUp(tick -> {
                if (tick == 3) Blows.sound(shoggoth, "entity.slime.squish", 1.2F, 0.4F);
            })
            .acting(tick -> {
                if (tick == 0) shootArm();
                if (tick == ARM_BACK - ARM_SHOT && grip.victim() != null) moves.start(SWALLOW);
            });
        moves.add(SWALLOW).lasts(6, DIGESTING, 0).onCommand().turning(0.0F, 0.0F)
            .onStart(() -> shoggoth.playSound(ModSounds.event("shoggoth.consume"), 1.0F, 0.7F))
            .acting(this::digest);
        moves.add(DISGORGE).lasts(4, 2, 14).onCommand().turning(0.0F, 0.0F).hits(this::disgorge);
    }

    /** Runs in every tick on the server. */
    void tick() {
        if (spitDelay > 0) spitDelay--;
        if (grip.victim() != null && !moves.is(DRAG) && !moves.is(SWALLOW)) grip.release();
        grip.tick();
        shoggoth.setHeld(grip.victim());
    }

    /** The shoggoth has lost health. */
    void hurt(float amount) {
        if (grip.victim() != null) grip.hurt(amount);
    }

    void slime(int count) {
        Blows.cloud(shoggoth, ParticleTypes.ITEM_SLIME, new Vec3(shoggoth.getX(), shoggoth.getY(0.5D), shoggoth.getZ()), count,
            shoggoth.getBbWidth() * 0.4D, 0.1D);
    }

    // Swallowing

    private void shootArm() {
        Blows.sound(shoggoth, "entity.fishing_bobber.throw", 1.2F, 0.4F);
        LivingEntity target = shoggoth.getTarget();
        if (target == null || !Reach.isAhead(shoggoth, target, 40.0D) || !shoggoth.hasLineOfSight(target)
            || !Blows.strikeTarget(shoggoth, ARM, 0.5F) || !hasRoomFor(target)) return;
        target.stopRiding();
        swallowed = target;
        grip.seize(target, HELD, LOOSENING);
    }

    /** It swallows only what fits into its body. Anything else would choke in the blocks around it. */
    private boolean hasRoomFor(LivingEntity victim) {
        return victim.isAlive() && victim.getBbWidth() <= shoggoth.getBbWidth() && victim.getEyeHeight() < shoggoth.getBbHeight();
    }

    /** The hand takes the victim along when it comes back, and then the body closes around them. */
    private Vec3 placeOfVictim() {
        if (!moves.is(DRAG) || grip.victim() == null) return shoggoth.position();
        double hand = ARM * Mth.clamp((ARM_BACK - moves.time(0.0F)) / (ARM_BACK - ARM_OUT), 0.0F, 1.0F);
        return shoggoth.position().add(Body.facing(shoggoth).scale(Math.min(hand, shoggoth.distanceTo(grip.victim()))));
    }

    private void digest(int tick) {
        LivingEntity victim = grip.victim();
        if (victim == null || tick == DIGESTING - 1) {
            moves.start(DISGORGE);
            return;
        }
        if (tick % 10 != 0) return;
        Acid.burn(victim, ACDamageTypes.source(shoggoth, ACDamageTypes.ACID),
            (float) shoggoth.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.125F, 1);
        victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30));
        Blows.sound(shoggoth, "entity.slime.squish", 0.8F, 0.5F);
    }

    private void disgorge() {
        LivingEntity victim = swallowed;
        swallowed = null;
        grip.release();
        if (victim == null || !victim.isAlive() || Reach.gap(shoggoth, victim) > 1.0D) return;
        shoggoth.playSound(ModSounds.event("shoggoth.shoot"), 1.0F, 0.6F);
        slime(16);
        Body.knock(victim, victim.position().subtract(Body.facing(shoggoth)), 0.9D, 0.35D);
    }

    // Acid

    private boolean maySpit() {
        return spitDelay <= 0 && ACConfig.acidSpitFrequency.get() > 0
            && (size != ShoggothSize.LESSER || ACConfig.hardcoreMode.get());
    }

    private void spit() {
        spitDelay = ACConfig.acidSpitFrequency.get();
        LivingEntity target = shoggoth.getTarget();
        if (target != null) lob(target, 1.0D, 2.0F);
    }

    /** Throws a drop at somebody, with the speed in blocks per tick. */
    AcidProjectile lob(LivingEntity target, double speed, float inaccuracy) {
        int ticks = Math.max(6, Mth.ceil(shoggoth.distanceTo(target) / speed));
        return lob(new Vec3(target.getX(), target.getY(0.6D), target.getZ()), ticks, inaccuracy);
    }

    /** Throws a drop that comes down at a place after so many ticks. */
    private AcidProjectile lob(Vec3 place, int ticks, float inaccuracy) {
        AcidProjectile acid = MobSpawnCompat.create(ProjectileEntities.ACID_PROJECTILE.get(), shoggoth.level());
        acid.setOwner(shoggoth);
        acid.absMoveTo(shoggoth.getX(), shoggoth.getEyeY() - 0.1D, shoggoth.getZ(), shoggoth.getYRot(), shoggoth.getXRot());
        // How far it would come with a speed of 1, and how deep it falls on the way.
        double way = (1.0D - Math.pow(KEPT, ticks)) / (1.0D - KEPT);
        double fall = GRAVITY * (ticks - way) / (1.0D - KEPT);
        Vec3 speed = place.subtract(acid.position()).add(0.0D, fall, 0.0D).scale(1.0D / way);
        acid.shoot(speed.x, speed.y, speed.z, (float) speed.length(), inaccuracy);
        shoggoth.playSound(ModSounds.event("shoggoth.shoot"), 1.0F, 1.0F / (shoggoth.getRandom().nextFloat() * 0.4F + 0.8F));
        shoggoth.level().addFreshEntity(acid);
        return acid;
    }

    /** A move in which all eyes open before acid comes down on marked places. */
    private Move rain(String animation, boolean fan) {
        return moves.add(animation).turning(12.0F, 0.0F).when(target -> maySpit() && !shoggoth.isFlat())
            .onStart(() -> {
                Blows.sound(shoggoth, "block.conduit.activate", 1.5F, 0.5F);
                Blows.cloud(shoggoth, ParticleTypes.GLOW, new Vec3(shoggoth.getX(), shoggoth.getY(0.6D), shoggoth.getZ()), 12, 0.9D, 0.02D);
            })
            .windingUp(tick -> {
                if (tick == MARKING) mark(fan);
                if (tick == 12) Blows.sound(shoggoth, "entity.slime.squish", 1.5F, 0.4F);
            })
            .onEnd(() -> {
                for (Omen mark : marks.subList(thrown, marks.size())) mark.discard();
                marks.clear();
                thrown = 0;
            });
    }

    private void mark(boolean fan) {
        LivingEntity target = shoggoth.getTarget();
        if (target == null) return;
        Vec3 way = target.position().subtract(shoggoth.position());
        double distance = way.horizontalDistance();
        flight = fan ? Math.max(8, Mth.ceil(distance)) : VOLLEY_FLIGHT;
        int until = STARING - MARKING + flight;
        if (fan) {
            // Two blocks between the drops, so that the way out is forwards, backwards or far around.
            double step = Math.min(2.0D / Math.max(distance, 1.0D), 0.45D);
            for (int drop = 0; drop < FAN_DROPS; drop++) {
                mark(shoggoth.position().add(way.yRot((float) (step * (drop - FAN_DROPS / 2)))), until + drop);
            }
            return;
        }
        RandomSource random = shoggoth.getRandom();
        double turn = random.nextDouble() * Math.PI * 2.0D;
        for (int drop = 0; drop < VOLLEY_DROPS; drop++) {
            double angle = turn + Math.PI * 2.0D * drop / (VOLLEY_DROPS - 1);
            double aside = drop == 0 ? 0.0D : 2.4D + random.nextDouble() * 1.2D;
            mark(target.position().add(Math.cos(angle) * aside, 0.0D, Math.sin(angle) * aside), until + drop / 2);
        }
    }

    private void mark(Vec3 place, int ticks) {
        marks.add(Omen.mark((ServerLevel) shoggoth.level(), place, SPLASH, ticks, SIGN));
    }

    private void throwDrops(int count) {
        spitDelay = ACConfig.acidSpitFrequency.get();
        for (int drop = 0; drop < count && thrown < marks.size(); drop++) {
            lob(marks.get(thrown++).position(), flight, 0.0F).splashes(SPLASH);
        }
    }
}
