package com.shinoow.abyssalcraft.core.energy.disruption;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.energy.DeityType;
import com.shinoow.abyssalcraft.core.energy.network.DisruptionMessage;
import com.shinoow.abyssalcraft.core.network.ACNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** Lets disruptions happen. */
public final class DisruptionHandler {

    private static final int REACH = 16;
    private static List<Disruption> all = List.of();

    private DisruptionHandler() {}

    /** Tells which disruptions there are. */
    public static void register(List<Disruption> disruptions) {
        all = List.copyOf(disruptions);
    }

    /** Lets any of the disruptions happen that this deity can cause, unless they are switched off. */
    public static void cause(ServerLevel level, BlockPos pos, DeityType deity) {
        List<Disruption> possible = all.stream()
            .filter(disruption -> disruption.deity() == null || disruption.deity() == deity).toList();
        if (possible.isEmpty() || ACConfig.no_disruptions.get()) return;
        Disruption disruption = possible.get(level.getRandom().nextInt(possible.size()));
        AABB area = new AABB(pos).inflate(REACH);
        List<ServerPlayer> players = level.getPlayers(player -> !player.isSpectator() && player.getBoundingBox().intersects(area));
        disruption.deed().happen(level, pos, players);
        players.forEach(player -> ACNetwork.sendToPlayer(player, new DisruptionMessage(disruption.name(), pos)));
    }
}
