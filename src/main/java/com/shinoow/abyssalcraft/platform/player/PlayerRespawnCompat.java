package com.shinoow.abyssalcraft.platform.player;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/** Sends players home. */
public final class PlayerRespawnCompat {

    private PlayerRespawnCompat() {}

    /** Teleports a player to the bed or anchor where the player would respawn. Fails without one. */
    public static boolean teleportHome(ServerPlayer player) {
        //? if >=26.1 {
        /*ServerPlayer.RespawnConfig home = player.getRespawnConfig();
        if (home == null) return false;
        BlockPos respawn = home.respawnData().pos();
        ResourceKey<Level> dimension = home.respawnData().dimension();
        *///?} else {
        BlockPos respawn = player.getRespawnPosition();
        if (respawn == null) return false;
        ResourceKey<Level> dimension = player.getRespawnDimension();
        //?}
        ServerLevel destination = player.level().getServer().getLevel(dimension);
        if (destination == null) return false;
        Entity moved = TeleportCompat.teleport(player, destination,
            respawn.getX() + 0.5D, respawn.getY(), respawn.getZ() + 0.5D);
        return moved != null;
    }
}
