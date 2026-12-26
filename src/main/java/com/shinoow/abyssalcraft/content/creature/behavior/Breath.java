package com.shinoow.abyssalcraft.content.creature.behavior;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** How the breath of a creature looks. What it does is part of the move with which the creature breathes. */
public final class Breath {

    /** The entity event that lets the clients show one tick of a breath. */
    public static final byte EVENT = 23;

    private Breath() {}

    /**
     * Blows particles in the direction in which a creature looks.
     *
     * @param ahead   how far from the eyes they start
     * @param spread  how much they stray from the direction
     * @param slowest the speed of the slowest of them, in blocks per tick
     */
    public static void blow(LivingEntity owner, double ahead, ParticleOptions particle, int count, double spread,
                            double slowest, double fastest) {
        if (!ACConfig.particleEntity.get()) return;
        RandomSource random = owner.getRandom();
        Vec3 look = owner.getViewVector(1.0F);
        Vec3 start = owner.getEyePosition().add(look.scale(ahead));
        for (int index = 0; index < count; index++) {
            Vec3 motion = look.add(random.nextGaussian() * spread, random.nextGaussian() * spread, random.nextGaussian() * spread)
                .scale(slowest + random.nextDouble() * (fastest - slowest));
            owner.level().addParticle(particle, start.x + random.nextDouble() - 0.5D, start.y + random.nextDouble() - 0.5D,
                start.z + random.nextDouble() - 0.5D, motion.x, motion.y, motion.z);
        }
    }
}
