package com.shinoow.abyssalcraft.core.knowledge.network;

import com.shinoow.abyssalcraft.core.knowledge.NecroData;
import com.shinoow.abyssalcraft.core.knowledge.client.ClientKnowledge;
import com.shinoow.abyssalcraft.platform.Platform;
import com.shinoow.abyssalcraft.platform.network.NetworkChannel;
import net.minecraft.network.FriendlyByteBuf;

/** Tells a player everything the server knows about their knowledge. */
public final class KnowledgeSnapshotMessage implements NetworkChannel.ACPacket {

    private final NecroData data;

    /** Copies {@code current}, since a game with its own server hands messages over without encoding them. */
    public KnowledgeSnapshotMessage(NecroData current) {
        data = new NecroData();
        data.copyFrom(current);
    }

    public KnowledgeSnapshotMessage(FriendlyByteBuf buffer) {
        data = NecroData.read(buffer);
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        data.write(buffer);
    }

    @Override
    public void handle(NetworkChannel.Context context) {
        if (Platform.isPhysicalClient()) {
            ClientKnowledge.replace(data);
        }
    }
}
