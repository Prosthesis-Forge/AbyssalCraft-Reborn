package com.shinoow.abyssalcraft.content.transfer.client;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;

/** Draws the route of a spirit tablet as lines of particles. */
public final class TransferRouteParticles {

    private static final int MAX_SEGMENT_LENGTH = 256;

    private TransferRouteParticles() {}

    public static void show(List<BlockPos> route) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        for (int point = 1; point < route.size(); point++) {
            BlockPos from = route.get(point - 1);
            BlockPos to = route.get(point);
            if (from.distManhattan(to) <= MAX_SEGMENT_LENGTH) {
                spawnLine(level, Vec3.atCenterOf(from), Vec3.atCenterOf(to));
            }
        }
    }

    private static void spawnLine(ClientLevel level, Vec3 from, Vec3 to) {
        Vec3 delta = to.subtract(from);
        int points = Math.max(2, Math.min(24, (int) Math.ceil(delta.length() * 2.0D)));
        for (int index = 0; index <= points; index++) {
            Vec3 point = from.add(delta.scale(index / (double) points));
            level.addParticle(ParticleTypes.WITCH,
                point.x, point.y, point.z, delta.x * 0.005D, 0.03D, delta.z * 0.005D);
        }
    }
}
