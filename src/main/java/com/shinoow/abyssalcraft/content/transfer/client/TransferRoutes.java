package com.shinoow.abyssalcraft.content.transfer.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.phys.Vec3;

/** Shows the routes that spirit tablets have laid out. */
public final class TransferRoutes {

    private TransferRoutes() {}

    private static final int MAX_ROUTES = 32;
    private static final int MAX_POINTS_PER_ROUTE = 64;
    private static final int MAX_SEGMENTS = 256;

    public static void display(CompoundTag root) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || root == null || !root.contains("Routes", Tag.TAG_LIST)) return;
        ListTag routes = root.getList("Routes", Tag.TAG_LIST);
        int segments = 0;
        for (int routeIndex = 0; routeIndex < Math.min(routes.size(), MAX_ROUTES); routeIndex++) {
            if (!(routes.get(routeIndex) instanceof ListTag route)) continue;
            BlockPos previous = null;
            for (int point = 0; point < Math.min(route.size(), MAX_POINTS_PER_ROUTE); point++) {
                if (!(route.get(point) instanceof net.minecraft.nbt.NumericTag number)) continue;
                BlockPos current = BlockPos.of(number.getAsLong());
                if (previous != null && ++segments <= MAX_SEGMENTS && previous.distManhattan(current) <= 256) {
                    spawnLine(level, Vec3.atCenterOf(previous), Vec3.atCenterOf(current));
                }
                previous = current;
            }
            if (segments >= MAX_SEGMENTS) break;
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
