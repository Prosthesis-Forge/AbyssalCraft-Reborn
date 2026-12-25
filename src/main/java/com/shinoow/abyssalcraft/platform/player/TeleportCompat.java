package com.shinoow.abyssalcraft.platform.player;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

//? if <1.21 {
import java.util.function.Function;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraftforge.common.util.ITeleporter;
//?}

//? if >=26.1 {
/*import net.minecraft.world.level.portal.TeleportTransition;
*///?} else if >=1.21 {
/*import net.minecraft.world.level.portal.DimensionTransition;
*///?}

/** Moves an entity to a given place in another dimension. */
public final class TeleportCompat {

    private TeleportCompat() {}

    /** Whether an entity may change dimensions at all. The bosses of the game may not. */
    public static boolean canTravel(Entity entity) {
        //? if >=1.21 {
        /*return entity.canUsePortal(false);
        *///?} else {
        return entity.isAlive() && !entity.isPassenger() && entity.canChangeDimensions();
        //?}
    }

    /**
     * Move {@code entity} to {@code dest} at ({@code x},{@code y},{@code z}), preserving its rotation and
     * zeroing momentum. Returns the entity instance living in the destination level (a fresh copy for
     * most entities), or {@code null} if the travel was vetoed.
     */
    public static Entity teleport(Entity entity, ServerLevel dest, double x, double y, double z) {
        Vec3 pos = new Vec3(x, y, z);
        float yRot = entity.getYRot();
        float xRot = entity.getXRot();
        //? if >=26.1 {
        /*return entity.teleport(new TeleportTransition(dest, pos, Vec3.ZERO, yRot, xRot, TeleportTransition.DO_NOTHING));
        *///?} else if >=1.21 {
        /*return entity.changeDimension(new DimensionTransition(
            dest, pos, Vec3.ZERO, yRot, xRot, DimensionTransition.DO_NOTHING));
        *///?} else {
        return entity.changeDimension(dest, new ITeleporter() {
            @Override
            public PortalInfo getPortalInfo(Entity e, ServerLevel destWorld,
                                            Function<ServerLevel, PortalInfo> defaultPortalInfo) {
                return new PortalInfo(pos, Vec3.ZERO, yRot, xRot);
            }
        });
        //?}
    }
}
