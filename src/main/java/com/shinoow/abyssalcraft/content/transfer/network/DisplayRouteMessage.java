package com.shinoow.abyssalcraft.content.transfer.network;

import com.shinoow.abyssalcraft.content.transfer.client.TransferRouteParticles;
import com.shinoow.abyssalcraft.platform.Platform;
import com.shinoow.abyssalcraft.platform.network.NetworkChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;

import java.util.Arrays;
import java.util.List;

/** Shows a player a route near the Spirit Altar that they used a Spirit Tablet on. */
public record DisplayRouteMessage(List<BlockPos> route) implements NetworkChannel.ACPacket {

    /** Longer routes are shown up to this point. */
    public static final int MAX_POINTS = 64;

    public DisplayRouteMessage {
        route = List.copyOf(route.subList(0, Math.min(route.size(), MAX_POINTS)));
    }

    public DisplayRouteMessage(FriendlyByteBuf buf) {
        this(Arrays.stream(buf.readLongArray()).mapToObj(BlockPos::of).toList());
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeLongArray(route.stream().mapToLong(BlockPos::asLong).toArray());
    }

    @Override
    public void handle(NetworkChannel.Context ctx) {
        if (Platform.isPhysicalClient()) TransferRouteParticles.show(route);
    }
}
