package com.shinoow.abyssalcraft.core.network;

import com.shinoow.abyssalcraft.platform.network.NetworkChannel;

import net.minecraft.server.level.ServerPlayer;

/**
 * The mod's single network channel and the ways to send on it. {@link NetworkChannel} hides the loaders'
 * network APIs; {@code NetworkMessages} lists what the channel carries. A message is a loader-neutral
 * {@link NetworkChannel.ACPacket}. A client-bound handler fetches the receiving player on the client,
 * since {@link NetworkChannel.Context#player()} is the sender of a server-bound message.
 */
public final class ACNetwork {

    private ACNetwork() {}

    public static final NetworkChannel CHANNEL = NetworkChannel.create("main");

    /** Binds the channel to the mod bus, once its messages are registered. */
    public static void bootstrap(Object modBus) {
        CHANNEL.bootstrap(modBus);
    }

    public static void sendToServer(NetworkChannel.ACPacket msg) {
        CHANNEL.sendToServer(msg);
    }

    public static void sendToPlayer(ServerPlayer target, NetworkChannel.ACPacket msg) {
        CHANNEL.sendToPlayer(target, msg);
    }

    public static void sendToAll(NetworkChannel.ACPacket msg) {
        CHANNEL.sendToAll(msg);
    }
}
