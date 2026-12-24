package com.shinoow.abyssalcraft.core.block;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;

/** Particles that the server shows above a block, unless the configuration forbids them. */
public final class BlockParticles {

    private BlockParticles() {}

    public static void show(ServerLevel level, BlockPos pos, double height, ParticleOptions particle) {
        if (!ACConfig.particleBlock.get()) return;
        level.sendParticles(particle, pos.getX() + 0.5D, pos.getY() + height, pos.getZ() + 0.5D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
    }
}
