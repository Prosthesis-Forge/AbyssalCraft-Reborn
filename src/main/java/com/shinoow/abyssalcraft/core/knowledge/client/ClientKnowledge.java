package com.shinoow.abyssalcraft.core.knowledge.client;

import com.shinoow.abyssalcraft.core.knowledge.KnowledgeTopic;
import com.shinoow.abyssalcraft.core.knowledge.NecroData;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** Applies what the server sends about the knowledge of the local player. */
public final class ClientKnowledge {

    private ClientKnowledge() {}

    /** Replaces everything the local player knows by the data of the server. */
    public static void replace(NecroData data) {
        Player player = Minecraft.getInstance().player;
        if (player != null) NecroData.of(player).copyFrom(data);
    }

    public static void learn(KnowledgeTopic topic, String name) {
        Player player = Minecraft.getInstance().player;
        if (player != null) NecroData.of(player).learn(topic, name);
    }
}
