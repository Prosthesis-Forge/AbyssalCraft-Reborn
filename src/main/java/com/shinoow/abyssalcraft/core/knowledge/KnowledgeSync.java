package com.shinoow.abyssalcraft.core.knowledge;

import com.shinoow.abyssalcraft.core.knowledge.network.KnowledgeSnapshotMessage;
import com.shinoow.abyssalcraft.core.knowledge.network.KnowledgeUnlockMessage;
import com.shinoow.abyssalcraft.core.network.ACNetwork;
import net.minecraft.server.level.ServerPlayer;

/** Sends the knowledge of a player to that player. */
public final class KnowledgeSync {

    private KnowledgeSync() {}

    /** Sends one new piece of knowledge. */
    public static void unlock(ServerPlayer player, KnowledgeTopic topic, String name) {
        ACNetwork.sendToPlayer(player, new KnowledgeUnlockMessage(topic, name));
    }

    /** Sends everything the player knows, which also covers research completed by a new piece of knowledge. */
    public static void full(ServerPlayer player) {
        ACNetwork.sendToPlayer(player, new KnowledgeSnapshotMessage(NecroData.of(player)));
    }
}
