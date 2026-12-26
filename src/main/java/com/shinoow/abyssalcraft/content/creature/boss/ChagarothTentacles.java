package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The tentacles that Cha'garoth lets strike: where each of them comes from, and the wave of them around his pit. */
final class ChagarothTentacles {

    /** The time that a tentacle needs before it strikes, the area that it strikes, and its damage. */
    static final int LASH_TICKS = 22;
    private static final double LASH_RADIUS = 1.7D;
    private static final float LASH_SHARE = 1.2F;
    /** The tentacles in his wall reach this far from their roots; elsewhere they break out of the ground. */
    private static final double ARM_REACH = 8.0D;
    private static final double OUT_OF_THE_GROUND = 4.0D;
    /** Such a root lies at most this much higher or lower, or if there is no such ground, up to so many blocks deeper. */
    private static final double LEVEL = 2.0D;
    private static final double DEEP = 9.0D;
    /** The roots of the tentacles in the model: to his left, up and before him, in pixels. */
    private static final double[][] ARMS = {{-33, 28, -13}, {-43, 6, -11}, {-20, 38, -11}, {-47, -8, -12},
        {33, 28, -13}, {43, 6, -11}, {20, 38, -11}, {47, -8, -12}};
    /** Up to here a slam finds others than the target. */
    private static final double OTHERS = 14.0D;

    /** The wave: so many tentacles around the pit, one in so many ticks, each with a sign for that long. */
    private static final int WAVE_STEPS = 24;
    private static final int WAVE_PACE = 8;
    private static final int WAVE_SIGN = 22;
    private static final double WAVE_RADIUS = 1.9D;
    private static final double WAVE_INNER = 6.5D;
    private static final double WAVE_OUTER = 10.5D;
    /** The walls of the pit are looked for from here to there, at this height. Without one the tentacles come out of the ground. */
    private static final double ROCK_FROM = 9.0D;
    private static final double ROCK_TO = 18.0D;
    private static final double ROCK_HEIGHT = 2.5D;
    private static final double NO_ROCK = 13.0D;

    private final ChagarothBoss boss;
    private final RandomSource random;
    /** The tentacles that are out, each with its number in the model or -1. */
    private final Map<ChagarothTentacle, Integer> out = new HashMap<>();
    private double waveStart;
    private int waveTurn = 1;

    ChagarothTentacles(ChagarothBoss boss) {
        this.boss = boss;
        random = boss.getRandom();
    }

    /** Tells the clients which tentacles of his wall are out. */
    void tick() {
        out.keySet().removeIf(ChagarothTentacle::isRemoved);
        int arms = 0;
        for (int arm : out.values()) if (arm >= 0) arms |= 1 << arm;
        boss.setLashing(arms);
    }

    void clear() {
        out.keySet().forEach(ChagarothTentacle::withdraw);
        out.clear();
        boss.setLashing(0);
    }

    /** Tentacles strike at the target, at where it is going, and at the other foes or beside the target. */
    void lashAround(LivingEntity target, Vec3 speed, int count) {
        List<Vec3> places = new ArrayList<>(List.of(target.position()));
        Vec3 ahead = speed.scale(LASH_TICKS);
        if (ahead.length() > LASH_RADIUS * 1.5D) places.add(target.position().add(ahead.normalize().scale(Math.min(ahead.length(), 5.0D))));
        for (LivingEntity other : Reach.around(boss, OTHERS)) {
            if (other != target && places.size() < count) places.add(other.position());
        }
        while (places.size() < count) places.add(ChagarothFight.beside(random, target.position(), 3.0D, 4.5D));
        places.forEach(this::lash);
    }

    /** Lets a tentacle strike a place: one from his wall if it reaches so far, otherwise one that breaks out of the ground. */
    void lash(Vec3 wanted) {
        Vec3 place = Reach.onGround(boss.level(), wanted);
        int arm = armFor(place);
        Vec3 root = arm < 0 ? rootInGround(place) : boss.place(ChagarothFight.at(ARMS[arm]));
        out.put(ChagarothTentacle.strike(boss, arm < 0 ? ChagarothTentacle.Root.GROUND : ChagarothTentacle.Root.FLANK, root,
            List.of(place), LASH_RADIUS, LASH_TICKS, LASH_SHARE), arm);
    }

    /** The tentacle of his wall that is closest to a place before him and has nothing to do, or -1. */
    private int armFor(Vec3 place) {
        Vec3 to = place.subtract(boss.position()).multiply(1.0D, 0.0D, 1.0D);
        if (to.length() < 2.0D || to.normalize().dot(Body.facing(boss)) < 0.2D) return -1;
        int best = -1;
        double shortest = ARM_REACH;
        for (int arm = 0; arm < ARMS.length; arm++) {
            Vec3 root = boss.place(ChagarothFight.at(ARMS[arm]));
            double distance = root.distanceTo(place);
            if (distance >= shortest || root.y < place.y + 0.4D || out.containsValue(arm)) continue;
            best = arm;
            shortest = distance;
        }
        return best;
    }

    /** Where a tentacle breaks out of the ground that strikes a place: some blocks beside it, if possible on about its height. */
    private Vec3 rootInGround(Vec3 place) {
        double start = random.nextDouble() * Math.PI * 2.0D;
        Vec3 root = place;
        double least = Double.MAX_VALUE;
        for (int attempt = 0; attempt < 8 && least > LEVEL; attempt++) {
            double angle = start + Math.PI * 0.25D * attempt;
            Vec3 beside = place.add(Math.cos(angle) * OUT_OF_THE_GROUND, LEVEL, Math.sin(angle) * OUT_OF_THE_GROUND);
            BlockHitResult ground = clip(beside, beside.subtract(0.0D, LEVEL + DEEP, 0.0D));
            double apart = Math.abs(ground.getLocation().y - place.y);
            if (ground.getType() == HitResult.Type.MISS || apart >= least || ground.getLocation().distanceTo(boss.position()) < 2.5D) continue;
            least = apart;
            root = ground.getLocation();
        }
        return root;
    }

    private BlockHitResult clip(Vec3 from, Vec3 to) {
        return boss.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, boss));
    }

    /** The wave begins on the other side of him, and runs one way or the other. */
    void beginWave(@Nullable LivingEntity target) {
        Vec3 to = target == null ? Body.facing(boss) : target.position().subtract(boss.position());
        waveStart = Math.atan2(to.z, to.x) + Math.PI;
        waveTurn = random.nextBoolean() ? 1 : -1;
    }

    /** One tick of the wave. */
    void wave(int tick) {
        if (tick % WAVE_PACE != 0 || tick / WAVE_PACE > WAVE_STEPS) return;
        waveAt(waveStart + waveTurn * Math.PI * 2.0D * (tick / WAVE_PACE) / WAVE_STEPS);
    }

    /** One tentacle of the wave: it comes out of the wall in this direction and strikes towards him. */
    private void waveAt(double angle) {
        Vec3 way = new Vec3(Math.cos(angle), 0.0D, Math.sin(angle));
        Vec3 inner = Reach.onGround(boss.level(), boss.position().add(way.scale(WAVE_INNER)));
        Vec3 from = new Vec3(boss.getX(), inner.y + ROCK_HEIGHT, boss.getZ()).add(way.scale(ROCK_FROM));
        BlockHitResult rock = clip(from, from.add(way.scale(ROCK_TO - ROCK_FROM)));
        boolean found = rock.getType() != HitResult.Type.MISS;
        double away = found ? rock.getLocation().subtract(boss.position()).horizontalDistance() : NO_ROCK;
        Vec3 outer = Reach.onGround(boss.level(), boss.position().add(way.scale(Math.min(WAVE_OUTER, away - 1.0D))));
        Vec3 root = found ? rock.getLocation() : Reach.onGround(boss.level(), boss.position().add(way.scale(NO_ROCK)));
        out.put(ChagarothTentacle.strike(boss, found ? ChagarothTentacle.Root.ROCK : ChagarothTentacle.Root.GROUND, root,
            List.of(inner, outer), WAVE_RADIUS, WAVE_SIGN, LASH_SHARE), -1);
    }
}
