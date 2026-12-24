package com.shinoow.abyssalcraft.core.knowledge.network;

import com.shinoow.abyssalcraft.core.knowledge.KnowledgeTopic;
import com.shinoow.abyssalcraft.core.knowledge.client.ClientKnowledge;
import com.shinoow.abyssalcraft.platform.Platform;
import com.shinoow.abyssalcraft.platform.network.NetworkChannel;
import net.minecraft.network.FriendlyByteBuf;

/** Tells a player about one new piece of knowledge. */
public final class KnowledgeUnlockMessage implements NetworkChannel.ACPacket {

    private final KnowledgeTopic topic;
    private final String name;

    public KnowledgeUnlockMessage(KnowledgeTopic topic, String name) {
        this.topic = topic;
        this.name = name;
    }

    public KnowledgeUnlockMessage(FriendlyByteBuf buffer) {
        this(buffer.readEnum(KnowledgeTopic.class), buffer.readUtf());
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeEnum(topic);
        buffer.writeUtf(name);
    }

    @Override
    public void handle(NetworkChannel.Context context) {
        if (Platform.isPhysicalClient()) {
            ClientKnowledge.learn(topic, name);
        }
    }
}
