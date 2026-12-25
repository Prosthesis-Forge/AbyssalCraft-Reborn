package com.shinoow.abyssalcraft.core.block;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.level.Level;

/** Particles that a client shows above a block, unless its configuration forbids them. */
public final class BlockParticles {

    private BlockParticles() {}

    public static void show(Level level, BlockPos pos, double height, ParticleOptions... particles) {
        if (!ACConfig.particleBlock.get()) return;
        for (ParticleOptions particle : particles) {
            level.addParticle(particle, pos.getX() + 0.5D, pos.getY() + height, pos.getZ() + 0.5D, 0.0D, 0.0D, 0.0D);
        }
    }
}
