package com.shinoow.abyssalcraft.core.world;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.platform.player.TeleportCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;

/**
 * Sends entities to other dimensions. A player arrives at once. Anything else waits until the chunks there are
 * loaded, so call again on a later tick as long as the entity has not left.
 */
public final class DimensionTeleport {

    /** An anchor within this distance that leads back takes the travellers of a portal. */
    private static final int ANCHOR_RANGE = 128;
    /** An anchor is half a block high. */
    private static final double ANCHOR_TOP = 0.5D;

    private static ReturnAnchor.Builder anchorBuilder;

    /** What a portal leaves behind for the way back when there is no anchor yet. */
    public enum WayBack { NONE, ANCHOR, UNCHAINED_ANCHOR }

    private DimensionTeleport() {}

    public static void setAnchorBuilder(ReturnAnchor.Builder builder) {
        anchorBuilder = builder;
    }

    /** Moves an entity to firm ground in another dimension. Returns the entity there, or null if it has not left. */
    public static Entity teleport(Entity entity, ResourceKey<Level> destination) {
        ServerLevel level = levelOf(entity, destination);
        if (level == null) return null;
        BlockPos target = target(entity, level);
        return isReady(entity, level, target) ? arrive(entity, level, Landing.find(level, target), 0.0D) : null;
    }

    /** Moves an entity through a portal, to the nearest anchor that leads back or to a new one. */
    public static Entity throughPortal(Entity entity, ResourceKey<Level> destination, WayBack wayBack) {
        ServerLevel level = levelOf(entity, destination);
        if (level == null) return null;
        ResourceKey<Level> origin = entity.level().dimension();
        BlockPos target = target(entity, level);
        PortalAnchorIndex index = PortalAnchorIndex.get(level);
        for (BlockPos anchor; (anchor = index.nearest(target, origin, ANCHOR_RANGE)) != null; index.remove(anchor)) {
            if (!isReady(entity, level, anchor)) return null;
            if (level.getBlockEntity(anchor) instanceof ReturnAnchor found && found.returnsTo(origin)) {
                return arrive(entity, level, anchor, ANCHOR_TOP);
            }
        }
        if (!isReady(entity, level, target)) return null;
        BlockPos ground = Landing.find(level, target);
        if (wayBack == WayBack.NONE) return arrive(entity, level, ground, 0.0D);
        anchorBuilder.build(level, ground, origin, wayBack == WayBack.UNCHAINED_ANCHOR);
        return arrive(entity, level, ground, ANCHOR_TOP);
    }

    private static ServerLevel levelOf(Entity entity, ResourceKey<Level> destination) {
        if (!(entity.level() instanceof ServerLevel origin) || origin.dimension().equals(destination)) return null;
        return origin.getServer().getLevel(destination);
    }

    private static BlockPos target(Entity entity, ServerLevel level) {
        double scale = entity.level().dimensionType().coordinateScale() / level.dimensionType().coordinateScale();
        return level.getWorldBorder().clampToBounds(entity.getX() * scale, entity.getY(), entity.getZ() * scale);
    }

    /** Only a player may hold up the server while chunks load. */
    private static boolean isReady(Entity entity, ServerLevel level, BlockPos pos) {
        return entity instanceof ServerPlayer || LevelCompat.requestChunks(level, pos);
    }

    private static Entity arrive(Entity entity, ServerLevel level, BlockPos pos, double height) {
        return TeleportCompat.teleport(entity, level, pos.getX() + 0.5D, pos.getY() + height, pos.getZ() + 0.5D);
    }
}
