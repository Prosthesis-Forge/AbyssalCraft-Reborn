package com.shinoow.abyssalcraft.content.creature.misc;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.platform.entity.ACSimpleEntity;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * A ring that runs outwards over the ground from where J'zahar has stamped on it. It throws down whoever stands in its
 * way. One can jump over it, or stand on something high.
 */
public class Quake extends ACSimpleEntity {

    /** How far it runs, and how fast. */
    public static final int RADIUS = 18;
    private static final double SPEED = 0.45D;
    /** The ring reaches so far inwards from its front. */
    private static final double WIDTH = 0.7D;
    /** Whoever is higher above the ground than this is in the air. */
    private static final double JUMP = 0.35D;
    /** Whoever stands so much higher than its origin does not feel it. */
    private static final double HIGH = 1.4D;
    /** How far below somebody the ground is looked for. */
    private static final double DEPTH = 3.0D;
    private static final int TILES = RADIUS * 2 + 1;

    private Mob owner;
    private float share;
    private final Set<LivingEntity> shaken = new HashSet<>();
    /** The height of the ground on each block around, seen from the middle. It is not a number until somebody asks. */
    private float[] heights;

    public Quake(EntityType<?> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noPhysics = true;
    }

    /** @param share how much of the attack damage of its owner it deals */
    public static void begin(Mob owner, Vec3 place, float share) {
        Quake quake = MobSpawnCompat.create(MiscEntities.QUAKE.get(), owner.level());
        quake.owner = owner;
        quake.share = share;
        quake.setPos(Reach.onGround(owner.level(), place));
        owner.level().addFreshEntity(quake);
    }

    /** How far the ring has come, in blocks. */
    public double front(float partialTick) {
        return (tickCount + partialTick) * SPEED;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        double front = front(0.0F);
        if (owner == null || !owner.isAlive() || front > RADIUS) {
            discard();
            return;
        }
        if (tickCount % 2 == 0) showCrumbs(front);
        for (LivingEntity victim : Reach.near(owner, position(), front)) {
            if (isInRing(victim, front) && shaken.add(victim)) shake(victim);
        }
    }

    private boolean isInRing(LivingEntity victim, double front) {
        double distance = victim.position().subtract(position()).horizontalDistance() + victim.getBbWidth() * 0.5D;
        return distance >= front - WIDTH && victim.getY() < getY() + HIGH
            && victim.getY() - Reach.onGround(level(), victim.position().subtract(0.0D, DEPTH, 0.0D)).y < JUMP;
    }

    private void shake(LivingEntity victim) {
        if (!Blows.strike(owner, victim, share)) return;
        EntityCompat.push(victim, 0.0D, 0.35D, 0.0D);
        victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30));
    }

    private void showCrumbs(double front) {
        double start = random.nextDouble() * Math.PI;
        for (int index = 0; index < 6; index++) {
            double angle = start + Math.PI * index / 3.0D;
            Blows.crumbs(this, position().add(Math.cos(angle) * front, 0.0D, Math.sin(angle) * front), 3);
        }
    }

    /** The top of the ground on a block, seen from the middle of the ring. The block is given in the same way. */
    public float height(int x, int z) {
        if (heights == null) {
            heights = new float[TILES * TILES];
            Arrays.fill(heights, Float.NaN);
        }
        int index = (x + RADIUS) * TILES + z + RADIUS;
        if (Float.isNaN(heights[index])) {
            heights[index] = (float) (Reach.onGround(level(), position().add(x, 0.0D, z)).y - getY());
        }
        return heights[index];
    }
}
