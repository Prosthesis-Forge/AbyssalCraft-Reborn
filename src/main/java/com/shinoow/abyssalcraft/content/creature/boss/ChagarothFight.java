package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Move;
import com.shinoow.abyssalcraft.content.creature.move.Moves;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.content.creature.projectile.DreadSlug;
import com.shinoow.abyssalcraft.content.creature.projectile.DreadedCharge;
import com.shinoow.abyssalcraft.content.creature.projectile.ProjectileEntities;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.content.plague.ACEffects;
import com.shinoow.abyssalcraft.content.plague.EffectHooks;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * How Cha'garoth fights. Each head has moves of its own, and the tentacles strike marked places on the ground. In the
 * second phase the tentacles strike while a head does something else, and the plague creeps over the floor. In the third
 * one a wave of tentacles runs around his pit, and after each of his great moves his heart lies bare.
 */
final class ChagarothFight {

    static final String BREATH = "attack.breath";
    static final String BARE = "misc.bare";
    static final String SECOND = "phase.second";
    static final String THIRD = "phase.third";
    private static final String BITE = "attack.bite";
    private static final String THRASH = "attack.thrash";
    private static final String SPIT = "attack.spit";
    private static final String BIRTH = "attack.birth";
    private static final String CHARGE = "attack.charge";
    private static final String SLAM = "attack.slam";
    private static final String FOG = "attack.fog";
    private static final String WAVE = "attack.wave";

    /** The moves in which the heads look at whoever he fights. */
    private static final Set<String> ATTENTIVE = Set.of(BITE, THRASH, SPIT, BIRTH, BREATH, CHARGE, SLAM);
    /** The moves during which a tentacle may strike as well, from the second phase on. */
    private static final Set<String> ACCOMPANIED = Set.of(BITE, THRASH, SPIT, BIRTH, BREATH, CHARGE);
    /** The moves in which his body does not turn. */
    private static final Set<String> FIXED = Set.of(BREATH, FOG, WAVE, BARE, SECOND, THIRD, RestGoal.REST, RestGoal.RISE);

    /** How long a broken head hangs down. */
    private static final int BROKEN = 600;

    private static final double BLOW_REACH = 3.2D;
    private static final double THRASH_FAN = 170.0D;
    /** The ticks between the blow of the right head and that of the left one. */
    private static final int SECOND_BLOW = 12;

    /** He spits five times, once in so many ticks. A place is marked for that long before he spits at it. */
    private static final int SPITS = 5;
    private static final int SPIT_PACE = 8;
    private static final int SPIT_WIND_UP = 26;
    private static final int SLUG_FLIGHT = 18;
    private static final double SPLASH = 1.6D;
    /** What a thrown thing keeps of its speed in a tick, and what it falls faster. */
    private static final double KEPT = 0.99D;
    private static final double GRAVITY = 0.03D;

    /** The breath sweeps so many degrees to each side of where he aims it, and is so wide. */
    private static final float SWEEP = 50.0F;
    private static final double BREATH_FAN = 35.0D;
    private static final int BREATH_WIND_UP = 30;
    private static final int BREATH_TICKS = 60;
    /** The distance at which the breath no longer hurts, and the damage for each block that somebody is closer. */
    private static final float BREATH_HURTS = 7.5F;
    private static final float BREATH_DAMAGE = 2.0F;
    /** It infects up to here. */
    private static final double BREATH_REACH = 14.0D;
    /** So far to the side of his body he can aim it. */
    private static final float BREATH_ASIDE = 60.0F;

    private static final int CHARGE_WIND_UP = 30;
    /** The sign of the charge follows its target from the first of these ticks to the second one. */
    private static final int CHARGE_MARKED = 14;
    private static final int CHARGE_AIMED = 24;
    private static final double CHARGE_BLAST = 3.0D;
    /** So many ticks lie between two answers to somebody who shoots at him from far away. */
    private static final int ANSWERING = 160;

    /** When the tentacles of a slam strike, and up to where he uses them. */
    private static final int SLAM_WIND_UP = 26;
    private static final double LASH_RANGE = 14.0D;
    /** The birth sacs in the model: to his left, up and before him, in pixels. */
    private static final double[][] SACS = {{30, 8, 4}, {42, -6, 4}, {24, -4, 8}};

    /** The wave runs around the pit for so long. Meanwhile a tentacle strikes now and then at whoever stays close to him. */
    private static final int WAVE_TICKS = 200;
    private static final int WAVE_NEAR_PACE = 50;
    private static final double WAVE_NEAR = 4.5D;

    /** How far away somebody is who does not get close, and how long he remembers them. */
    private static final double FAR = 16.0D;
    private static final int PATIENCE = 100;

    private final ChagarothBoss boss;
    private final Moves moves;
    private final RandomSource random;

    /** The damage that each head has taken, and the ticks until a broken one rises. */
    private final float[] wounds = new float[ChagarothHead.values().length];
    private final int[] broken = new int[wounds.length];

    private final Deque<Omen> spitAt = new ArrayDeque<>();
    private final ChagarothTentacles tentacles;
    @Nullable
    private Omen chargeAt;
    /** Whom the charge is for: the target, or somebody who shoots at him from far away. */
    @Nullable
    private LivingEntity chargedAt;
    private int answersAt;
    /** Where the middle of the breath goes to, as a yaw. */
    private float aim;
    private int nextLash;
    /** Whether the last move was a great one. Another one does not follow at once. */
    private boolean spent;
    /** Whether his heart has to show before he does anything else. */
    private boolean opens;

    @Nullable
    private LivingEntity shooter;
    private int shotAt;
    /** When the target was close the last time. */
    private int closeAt;
    private Vec3 targetPlace = Vec3.ZERO;
    /** How fast the target moves over the ground. */
    private Vec3 targetSpeed = Vec3.ZERO;
    private int servantsCountedAt = -100;
    private boolean mayBear;

    ChagarothFight(ChagarothBoss boss) {
        this.boss = boss;
        moves = boss.moves();
        random = boss.getRandom();
        tentacles = new ChagarothTentacles(boss);
        addBlows();
        addSpit();
        addBirth();
        addBreath();
        addCharge();
        addSlam();
        addFog();
        addWave();
        addStates();
    }

    // The moves

    /** A move of a head or of the tentacles. Nothing about him walks, so none of them has to keep him in place. */
    private Move small(String animation, Predicate<LivingEntity> possible) {
        return moves.add(animation).whileWalking().when(target -> isFree() && possible.test(target)).onStart(() -> spent = false);
    }

    /** A move after which he is open for a while. Two of them do not follow each other. */
    private Move great(String animation, Predicate<LivingEntity> possible) {
        return moves.add(animation).whileWalking().when(target -> isFree() && !spent && possible.test(target)).onEnd(() -> {
            spent = true;
            opens = boss.isAlive() && boss.phase() == 3;
        });
    }

    /** Whether he can choose what to do. Otherwise his heart has to show first, or somebody far away gets an answer. */
    private boolean isFree() {
        return !opens && !hasToAnswer();
    }

    private boolean hasToAnswer() {
        return shooter != null && boss.tickCount >= answersAt && isWhole(ChagarothHead.MIDDLE) && boss.getSensing().hasLineOfSight(shooter);
    }

    private boolean isWhole(ChagarothHead head) {
        return !boss.isBroken(head);
    }

    private void addBlows() {
        small(BITE, target -> isWhole(ChagarothHead.MIDDLE) && Reach.isAhead(boss, target, 120.0D))
            .lasts(12, 2, 16).reach(2.6D).cooldown(20).weight(14)
            .windingUp(tick -> {
                if (tick == 1) Blows.sound(boss, "entity.ravager.ambient", 1.4F, 0.6F);
            })
            .hits(() -> {
                Blows.sound(boss, "entity.evoker_fangs.attack", 1.4F, 0.6F);
                Blows.strikeTarget(boss, BLOW_REACH, 1.0F);
            });
        small(THRASH, target -> (isWhole(ChagarothHead.RIGHT) || isWhole(ChagarothHead.LEFT)) && Reach.isAhead(boss, target, 160.0D))
            .lasts(14, 14, 18).reach(2.8D).cooldown(60)
            .windingUp(tick -> {
                if (tick == 1) Blows.sound(boss, "entity.ravager.attack", 1.4F, 0.6F);
            })
            .acting(tick -> {
                if (tick == 0) sweepAside(ChagarothHead.RIGHT);
                if (tick == SECOND_BLOW) sweepAside(ChagarothHead.LEFT);
            });
    }

    /** One of the outer heads sweeps over the ground before him and carries along whoever is in its way. */
    private void sweepAside(ChagarothHead head) {
        if (!isWhole(head)) return;
        Blows.sound(boss, "entity.player.attack.sweep", 1.6F, 0.5F);
        Vec3 side = boss.place(new Vec3(head == ChagarothHead.RIGHT ? -48.0D : 48.0D, 0.0D, 24.0D));
        for (LivingEntity victim : Reach.ahead(boss, BLOW_REACH, THRASH_FAN)) {
            if (Blows.strike(boss, victim, 0.7F)) Body.knock(victim, side, 0.5D, 0.2D);
        }
    }

    private void addSpit() {
        small(SPIT, target -> isWhole(ChagarothHead.RIGHT)).lasts(SPIT_WIND_UP, (SPITS - 1) * SPIT_PACE + 9, 23).reach(3.0D, 16.0D).cooldown(80)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(boss, "entity.puffer_fish.blow_up", 1.5F, 0.4F);
                if (tick == SPIT_WIND_UP - SPIT_PACE) markForSpit();
            })
            .acting(tick -> {
                if (tick % SPIT_PACE != 0 || tick / SPIT_PACE >= SPITS) return;
                while (!spitAt.isEmpty()) spit(spitAt.poll().position());
                if (tick / SPIT_PACE < SPITS - 1) markForSpit();
            })
            .onEnd(() -> {
                spitAt.forEach(Omen::discard);
                spitAt.clear();
            });
    }

    /** Marks where the next slug comes down: under the target, and from the second phase on beside it as well. */
    private void markForSpit() {
        LivingEntity target = boss.getTarget();
        if (target == null) return;
        spitAt.add(mark(target.position(), SPLASH, SPIT_PACE + SLUG_FLIGHT));
        if (boss.phase() > 1) spitAt.add(mark(beside(random, target.position(), 2.5D, 4.0D), SPLASH, SPIT_PACE + SLUG_FLIGHT));
    }

    private void spit(Vec3 place) {
        DreadSlug slug = MobSpawnCompat.create(ProjectileEntities.DREAD_SLUG.get(), level());
        Vec3 mouth = boss.place(new Vec3(-26.0D, 39.0D, 31.0D));
        slug.setOwner(boss);
        slug.absMoveTo(mouth.x, mouth.y, mouth.z, boss.getYRot(), boss.getXRot());
        // How far it would come with a speed of 1, and how deep it falls on the way.
        double way = (1.0D - Math.pow(KEPT, SLUG_FLIGHT)) / (1.0D - KEPT);
        double fall = GRAVITY * (SLUG_FLIGHT - way) / (1.0D - KEPT);
        Vec3 speed = place.subtract(mouth).add(0.0D, fall, 0.0D).scale(1.0D / way);
        slug.shoot(speed.x, speed.y, speed.z, (float) speed.length(), 0.0F);
        slug.splashes(SPLASH);
        level().addFreshEntity(slug);
        Blows.sound(boss, "entity.llama.spit", 1.5F, 0.6F);
    }

    private void addBirth() {
        small(BIRTH, target -> isWhole(ChagarothHead.LEFT) && mayBear()).lasts(50, 10, 30).reach(FAR).cooldown(500).harmless().throughWalls()
            .windingUp(tick -> {
                if (tick == 8) boss.playSound(ModSounds.event("dreadguard.idle"), 2.0F, 0.5F);
                if (tick % 12 == 4) Blows.sound(boss, "entity.slime.squish", 1.2F, 0.4F + tick * 0.01F);
            })
            .hits(this::giveBirth);
    }

    /** The sacs in his wall burst. Two servants crawl out, and from the second phase on one of them is a strong one. */
    private void giveBirth() {
        Blows.sound(boss, "entity.turtle.egg_hatch", 2.0F, 0.5F);
        Blows.sound(boss, "entity.slime.death", 1.5F, 0.5F);
        for (double[] sac : SACS) boss.shred(boss.place(at(sac)), 24, 0.4D);
        bear(boss.phase() > 1 ? strong() : weak(), SACS[0]);
        bear(weak(), SACS[1]);
    }

    /** A kind of servant, and how many of them may be around him. */
    private record Brood(EntityType<? extends Mob> type, int limit) {}

    private static List<Brood> weak() {
        int limit = ACConfig.dreadSpawnSpawnLimit.get() / 2;
        return List.of(new Brood(CommonEntities.DREAD_SPAWN.get(), limit), new Brood(BossEntities.CHAGAROTH_SPAWN.get(), limit));
    }

    private static List<Brood> strong() {
        int limit = ACConfig.greaterDreadSpawnSpawnLimit.get() / 2;
        return List.of(new Brood(BossEntities.CHAGAROTH_FIST.get(), limit), new Brood(BossEntities.DREADGUARD.get(), limit),
            new Brood(CommonEntities.GREATER_DREAD_SPAWN.get(), limit));
    }

    private boolean hasRoom(Brood brood) {
        return brood.limit > 0 && level().getEntitiesOfClass(Mob.class, boss.getBoundingBox().inflate(32.0D),
            mob -> mob.getType() == brood.type).size() < brood.limit;
    }

    /** Whether there may be another servant. He counts them once in a second. */
    private boolean mayBear() {
        if (boss.tickCount - servantsCountedAt < 20) return mayBear;
        servantsCountedAt = boss.tickCount;
        mayBear = weak().stream().anyMatch(this::hasRoom) || boss.phase() > 1 && strong().stream().anyMatch(this::hasRoom);
        return mayBear;
    }

    private void bear(List<Brood> kinds, double[] sac) {
        List<Brood> possible = kinds.stream().filter(this::hasRoom).toList();
        if (possible.isEmpty()) return;
        Mob servant = MobSpawnCompat.create(possible.get(random.nextInt(possible.size())).type, level());
        if (servant == null) return;
        Vec3 place = Reach.onGround(level(), boss.place(at(sac).add(0.0D, 0.0D, 12.0D)));
        servant.absMoveTo(place.x, place.y, place.z, boss.getYRot(), 0.0F);
        // On a slope or beside a pillar there may be no room before the wall.
        if (!level().noCollision(servant)) servant.absMoveTo(boss.getX(), boss.getY(), boss.getZ(), boss.getYRot(), 0.0F);
        MobSpawnCompat.finalizeSpawn(level(), servant, MobSpawnType.SPAWNER);
        level().addFreshEntity(servant);
        if (boss.getTarget() != null && servant.canAttack(boss.getTarget())) servant.setTarget(boss.getTarget());
    }

    private void addBreath() {
        great(BREATH, target -> isWhole(ChagarothHead.MIDDLE)).lasts(BREATH_WIND_UP, BREATH_TICKS, 50).reach(9.0D).cooldown(320)
            .windingUp(tick -> {
                if (tick == 0) Blows.sound(boss, "entity.warden.sonic_charge", 2.0F, 0.5F);
                if (tick <= BREATH_WIND_UP / 2) aim = boss.getYRot() + Mth.clamp(besideHim(boss.getTarget()), -BREATH_ASIDE, BREATH_ASIDE);
            })
            .acting(this::breathe);
    }

    /** How many degrees somebody stands to the right of the middle of his body. */
    private float besideHim(@Nullable LivingEntity other) {
        if (other == null) return 0.0F;
        double yaw = Mth.atan2(other.getZ() - boss.getZ(), other.getX() - boss.getX()) * Mth.RAD_TO_DEG - 90.0D;
        return (float) Mth.wrapDegrees(yaw - boss.getYRot());
    }

    /** Where the breath is at a time of its move, in degrees from where he aims it: from his right to his left. */
    static float sweep(float time) {
        return SWEEP * (1.0F - 2.0F * Mth.clamp((time - BREATH_WIND_UP) / BREATH_TICKS, 0.0F, 1.0F));
    }

    private void breathe(int tick) {
        if (tick % 5 != 0) return;
        if (tick < BREATH_TICKS - 15) {
            boss.playSound(ModSounds.event("dreadguard.barf"), 1.0F + random.nextFloat(), 0.3F + random.nextFloat() * 0.5F);
        }
        DamageSource breath = ACDamageTypes.source(boss, ACDamageTypes.DREAD);
        Vec3 way = Vec3.directionFromRotation(0.0F, aim + sweep(tick + BREATH_WIND_UP));
        for (LivingEntity victim : Reach.around(boss, BREATH_REACH)) {
            Vec3 to = victim.position().subtract(boss.position()).multiply(1.0D, 0.0D, 1.0D);
            double wide = Math.toRadians(BREATH_FAN / 2.0D) + Math.atan2(victim.getBbWidth() * 0.5D, Math.max(to.length(), 0.5D));
            if (to.normalize().dot(way) < Math.cos(wide) || EffectHooks.isDreadImmune(victim) || !boss.hasLineOfSight(victim)) continue;
            float amount = (BREATH_HURTS - boss.distanceTo(victim)) * BREATH_DAMAGE;
            if (amount <= 0.0F) Infection.dread(victim, 200);
            else if (DamageCompat.hurt(victim, breath, amount)) {
                victim.addEffect(MobEffectCompat.effectInstance(ACEffects.DREAD_PLAGUE, 200, 1));
            }
        }
    }

    private void addCharge() {
        small(CHARGE, target -> isWhole(ChagarothHead.MIDDLE)).lasts(CHARGE_WIND_UP, 2, 26).reach(7.0D, 64.0D).cooldown(110).weight(8)
            .windingUp(tick -> {
                if (tick == 0) {
                    chargedAt = shooter == null ? boss.getTarget() : shooter;
                    answersAt = boss.tickCount + ANSWERING;
                }
                if (tick == 1) Blows.sound(boss, "entity.warden.sonic_charge", 2.0F, 0.8F);
                if (tick < CHARGE_MARKED || tick > CHARGE_AIMED || chargedAt == null) return;
                Vec3 ahead = chargedAt == boss.getTarget() ? targetSpeed.scale(10.0D) : Vec3.ZERO;
                Vec3 place = Reach.onGround(level(), chargedAt.position().add(ahead));
                if (chargeAt == null) chargeAt = mark(place, CHARGE_BLAST, CHARGE_WIND_UP - tick + chargeFlight(place));
                else chargeAt.setPos(place);
            })
            .hits(() -> {
                if (chargeAt != null) hurl(chargeAt.position());
                chargeAt = null;
            })
            .onEnd(() -> {
                if (chargeAt != null) chargeAt.discard();
                chargeAt = null;
                chargedAt = null;
            });
    }

    private Vec3 middleMouth() {
        return boss.place(new Vec3(0.0D, 42.0D, 42.0D));
    }

    /** The charge flies one block in a tick. */
    private int chargeFlight(Vec3 place) {
        return Mth.ceil(place.distanceTo(middleMouth()));
    }

    private void hurl(Vec3 place) {
        DreadedCharge charge = MobSpawnCompat.create(ProjectileEntities.DREADED_CHARGE.get(), level());
        Vec3 mouth = middleMouth();
        Vec3 way = place.subtract(mouth);
        charge.setOwner(boss);
        charge.absMoveTo(mouth.x, mouth.y, mouth.z, boss.getYRot(), boss.getXRot());
        charge.shoot(way.x, way.y, way.z, 1.0F, 0.0F);
        charge.burstsAfter(chargeFlight(place));
        level().addFreshEntity(charge);
        Blows.sound(boss, "entity.ghast.shoot", 2.0F, 0.6F);
    }

    private void addSlam() {
        small(SLAM, target -> true).lasts(SLAM_WIND_UP, 4, 34).reach(LASH_RANGE - 1.0D).cooldown(90).throughWalls()
            .windingUp(tick -> {
                if (tick == 1) Blows.sound(boss, "entity.ravager.roar", 1.5F, 0.6F);
                if (tick == SLAM_WIND_UP - ChagarothTentacles.LASH_TICKS && boss.getTarget() != null) {
                    tentacles.lashAround(boss.getTarget(), targetSpeed, boss.phase() + 1);
                }
            });
    }

    private void addFog() {
        great(FOG, target -> boss.phase() > 1 && (isWhole(ChagarothHead.MIDDLE) || isWhole(ChagarothHead.RIGHT) || isWhole(ChagarothHead.LEFT)))
            .lasts(36, 24, 40).reach(12.0D).cooldown(800).weight(12).throughWalls()
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(boss, "entity.puffer_fish.blow_up", 2.0F, 0.3F);
                if (tick == 14) Blows.sound(boss, "entity.warden.sonic_charge", 2.0F, 0.4F);
            })
            .hits(() -> {
                Blows.sound(boss, "entity.ravager.roar", 2.5F, 0.4F);
                PlagueFog.creep(boss);
            });
    }

    private void addWave() {
        great(WAVE, target -> boss.phase() == 3).lasts(40, WAVE_TICKS, 30).reach(LASH_RANGE).cooldown(900).weight(12).throughWalls()
            .onStart(() -> tentacles.beginWave(boss.getTarget()))
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(boss, "entity.warden.angry", 2.0F, 0.5F);
                if (tick == 24) Blows.sound(boss, "entity.ender_dragon.growl", 2.5F, 0.5F);
            })
            .acting(tick -> {
                tentacles.wave(tick);
                if (tick % WAVE_NEAR_PACE != WAVE_NEAR_PACE / 2) return;
                for (LivingEntity victim : Reach.around(boss, WAVE_NEAR)) tentacles.lash(victim.position());
            });
    }

    private void addStates() {
        moves.add(BARE).lasts(10, 60, 12).whileWalking().harmless().onCommand()
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(boss, "entity.ravager.stunned", 2.0F, 0.6F);
            })
            .acting(tick -> {
                if (tick % 10 == 0) Blows.sound(boss, "entity.warden.heartbeat", 2.5F, 0.8F);
            });
        moves.add(SECOND).lasts(32, 16, 12).whileWalking().harmless().onCommand()
            .windingUp(tick -> {
                if (tick == 4) Blows.sound(boss, "entity.ravager.stunned", 2.5F, 0.5F);
            })
            .hits(this::roar);
        moves.add(THIRD).lasts(30, 26, 14).whileWalking().harmless().onCommand()
            .windingUp(tick -> {
                if (tick == 4) Blows.sound(boss, "entity.ravager.stunned", 2.5F, 0.4F);
                if (tick == 24) Blows.sound(boss, "entity.zombie.break_wooden_door", 2.0F, 0.4F);
            })
            .hits(this::roar);
        moves.add(RestGoal.REST).lastsUntilStopped().harmless().onCommand()
            .windingUp(tick -> {
                if (tick % 120 == 60) Blows.sound(boss, "entity.ravager.ambient", 1.0F, 0.4F);
            });
        moves.add(RestGoal.RISE).lasts(40, 10, 10).whileWalking().harmless().onCommand()
            .hits(() -> Blows.sound(boss, "entity.ravager.roar", 2.5F, 0.5F));
    }

    /** All three heads roar, which throws back whoever is close. */
    private void roar() {
        Blows.sound(boss, "entity.ender_dragon.growl", 3.0F, 0.5F);
        Blows.sound(boss, "entity.ravager.roar", 2.5F, 0.4F);
        boss.shred(boss.position().add(0.0D, 2.5D, 0.0D), 60, 1.2D);
        for (LivingEntity victim : Reach.around(boss, 4.0D)) Body.knock(victim, boss.position(), 0.9D, 0.35D);
    }

    // What happens besides the moves

    /** Runs in every tick on the server while he lives. */
    void tick() {
        tickHeads();
        tentacles.tick();
        if (opens && moves.current() == null) {
            opens = false;
            moves.start(BARE);
        }
        watchThoseFarAway();
        if (moves.current() == null && hasToAnswer()) moves.start(CHARGE);
        LivingEntity target = boss.getTarget();
        if (target == null) return;
        watch(target);
        String move = moves.current() == null ? "" : moves.current().animation();
        LivingEntity watched = chargedAt == null ? target : chargedAt;
        if (!FIXED.contains(move)) boss.turnTo(watched);
        if (move.equals(BREATH)) lookAlong(aim);
        else boss.getLookControl().setLookAt(watched, 10.0F, 30.0F);
        if (boss.phase() > 1 && ACCOMPANIED.contains(move) && --nextLash <= 0 && Reach.gap(boss, target) < LASH_RANGE) {
            nextLash = 70 + random.nextInt(40);
            tentacles.lash(target.position());
            if (boss.phase() == 3) tentacles.lash(beside(random, target.position(), 3.0D, 4.5D));
        }
    }

    /** Finds out how fast the target moves. After a leap through space or with another target the old place says nothing. */
    private void watch(LivingEntity target) {
        Vec3 speed = target.position().subtract(targetPlace).multiply(1.0D, 0.0D, 1.0D);
        targetSpeed = speed.lengthSqr() > 4.0D ? Vec3.ZERO : targetSpeed.scale(0.8D).add(speed.scale(0.2D));
        targetPlace = target.position();
    }

    private void lookAlong(float yaw) {
        Vec3 there = boss.getEyePosition().add(Vec3.directionFromRotation(0.0F, yaw).scale(8.0D));
        boss.getLookControl().setLookAt(there.x, there.y, there.z, 20.0F, 30.0F);
    }

    private void tickHeads() {
        for (ChagarothHead head : ChagarothHead.values()) {
            int left = broken[head.ordinal()];
            if (left == 0) continue;
            broken[head.ordinal()] = left - 1;
            if (left % 10 == 0) Blows.shards(boss, "minecraft:redstone_block", boss.headPlace(head), 4, 0.2D);
            if (left == 1) mend(head);
        }
    }

    private void mend(ChagarothHead head) {
        broken[head.ordinal()] = 0;
        wounds[head.ordinal()] = 0.0F;
        if (!boss.isBroken(head)) return;
        boss.setBroken(head, false);
        Blows.sound(boss, "entity.ravager.roar", 1.5F, 1.2F);
    }

    /** Somebody has hit a head. When it has had enough it breaks, and stops what it was doing. */
    void wound(ChagarothHead head, float damage) {
        if (boss.isBroken(head) || !boss.isAlive() || moves.is(SECOND) || moves.is(THIRD)) return;
        wounds[head.ordinal()] += damage;
        if (wounds[head.ordinal()] < head.strength) return;
        broken[head.ordinal()] = BROKEN;
        drop(head);
        Move move = moves.current();
        if (move != null && headOf(move.animation()) == head) moves.stop();
    }

    private void drop(ChagarothHead head) {
        boss.setBroken(head, true);
        Blows.sound(boss, "entity.ravager.stunned", 2.5F, 0.7F);
        Blows.sound(boss, "entity.turtle.egg_break", 2.0F, 0.5F);
        boss.shred(boss.headPlace(head), 40, 0.5D);
        Blows.shards(boss, "minecraft:bone_block", boss.headPlace(head), 16, 0.4D);
    }

    /** The head that a move belongs to, or null if several have a part in it. */
    @Nullable
    private static ChagarothHead headOf(String move) {
        return switch (move) {
            case SPIT -> ChagarothHead.RIGHT;
            case BIRTH -> ChagarothHead.LEFT;
            case BITE, BREATH, CHARGE -> ChagarothHead.MIDDLE;
            default -> null;
        };
    }

    void bleedHeart(Vec3 place) {
        Blows.shards(boss, "minecraft:magma_block", place, 14, 0.3D);
        Blows.sound(boss, "entity.slime.hurt", 1.6F, 0.4F);
    }

    /** Remembers who shoots at him from where he would see nobody. */
    void notice(LivingEntity offender) {
        if (offender.distanceTo(boss) <= FAR || !Reach.isFoe(boss, offender)) return;
        shooter = offender;
        shotAt = boss.tickCount;
    }

    /** Somebody who keeps away is his target for a while only, unless they go on shooting at him. */
    private void watchThoseFarAway() {
        if (shooter != null && (!Reach.isFoe(boss, shooter) || shooter.isRemoved() || boss.tickCount - shotAt > PATIENCE)) shooter = null;
        LivingEntity target = boss.getTarget();
        if (target == null) {
            closeAt = boss.tickCount;
            if (shooter != null && !moves.is(RestGoal.REST)) boss.setTarget(shooter);
            return;
        }
        if (target == shooter || target.distanceTo(boss) <= FAR) closeAt = boss.tickCount;
        if (boss.tickCount - closeAt > PATIENCE) boss.setTarget(null);
    }

    /** A new phase: whatever he was doing is over, and all his heads are up again. */
    void beginPhase(int phase) {
        tentacles.clear();
        for (ChagarothHead head : ChagarothHead.values()) mend(head);
        moves.start(phase == 2 ? SECOND : THIRD);
        spent = false;
        opens = false;
    }

    /** His death: the heads fall one after the other, and then his flesh melts down the wall. */
    void die(int tick) {
        if (tick == 1) {
            tentacles.clear();
            for (ChagarothHead head : ChagarothHead.values()) boss.setBroken(head, false);
        }
        if (tick == 26) drop(ChagarothHead.RIGHT);
        if (tick == 66) drop(ChagarothHead.LEFT);
        if (tick == 126) drop(ChagarothHead.MIDDLE);
        if (tick > 128 && tick % 8 == 0) {
            Blows.sound(boss, "entity.slime.squish", 1.6F, 0.4F);
            boss.shred(boss.position().add(0.0D, 2.4D - (tick - 128) * 0.03D, 0.0D), 20, 1.0D);
        }
        if (tick == boss.getACDeathDuration()) boss.shred(boss.position().add(0.0D, 2.0D, 0.0D), 120, 2.4D);
    }

    // Places

    private ServerLevel level() {
        return (ServerLevel) boss.level();
    }

    /** A place in a random direction from another one. */
    static Vec3 beside(RandomSource random, Vec3 place, double nearest, double farthest) {
        double angle = random.nextDouble() * Math.PI * 2.0D;
        double distance = nearest + random.nextDouble() * (farthest - nearest);
        return place.add(Math.cos(angle) * distance, 0.0D, Math.sin(angle) * distance);
    }

    /** One of the places on the model that a table names. */
    static Vec3 at(double[] place) {
        return new Vec3(place[0], place[1], place[2]);
    }

    private Omen mark(Vec3 place, double radius, int ticks) {
        return Omen.mark(level(), place, radius, ticks, DreadMinion.SIGN);
    }

    /** Whether the heads look at whoever he fights, or have something else to do. */
    boolean isAttentive() {
        return boss.isAlive() && (moves.current() == null || ATTENTIVE.contains(moves.current().animation()));
    }

    /**
     * About where the middle of a head is now, so that one can hit it there: to his left, up and before him, in pixels
     * of the model. The animations say it exactly, but the server does not know them.
     */
    Vec3 placeOf(ChagarothHead head) {
        String move = moves.current() == null ? "" : moves.current().animation();
        boolean acting = moves.phase() == Moves.Phase.ACTING;
        boolean after = moves.phase() == Moves.Phase.RECOVERING;
        boolean hangs = boss.isBroken(head) || move.equals(RestGoal.REST);
        boolean low = move.equals(BARE) || after && (move.equals(FOG) || move.equals(WAVE) || headOf(move) == head);
        if (head == ChagarothHead.MIDDLE) {
            if (hangs) return new Vec3(2.0D, 8.0D, 25.0D);
            if (move.equals(BARE)) return new Vec3(-18.0D, 10.0D, 20.0D);
            if (low || acting && move.equals(BITE)) return new Vec3(0.0D, 9.0D, 27.0D);
            if (!acting || !move.equals(BREATH)) return new Vec3(0.0D, 56.0D, 22.0D);
            double angle = (boss.getYHeadRot() - boss.yBodyRot + sweep(moves.time(0.0F))) * Mth.DEG_TO_RAD;
            return new Vec3(-Math.sin(angle) * 34.0D, 20.0D, Math.cos(angle) * 34.0D);
        }
        double side = head == ChagarothHead.LEFT ? 1.0D : -1.0D;
        if (hangs) return new Vec3(27.0D * side, 2.0D, 17.0D);
        if (acting && move.equals(THRASH)) return new Vec3(10.0D * side, 13.0D, 32.0D);
        return low || after && move.equals(THRASH) ? new Vec3(28.0D * side, 14.0D, 25.0D) : new Vec3(28.0D * side, 36.0D, 20.0D);
    }

    // Saving

    void save(DataWriter out) {
        for (ChagarothHead head : ChagarothHead.values()) {
            if (broken[head.ordinal()] > 0) out.putInt("Broken_" + head.id(), broken[head.ordinal()]);
        }
    }

    void load(DataReader in) {
        for (ChagarothHead head : ChagarothHead.values()) {
            broken[head.ordinal()] = in.getInt("Broken_" + head.id());
            boss.setBroken(head, broken[head.ordinal()] > 0);
        }
    }
}
