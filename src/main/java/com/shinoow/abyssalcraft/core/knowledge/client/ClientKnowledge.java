package com.shinoow.abyssalcraft.core.knowledge.client;

import com.shinoow.abyssalcraft.core.knowledge.NecroDataCapability;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/** Applies what the server sends about the knowledge of the local player. */
public final class ClientKnowledge {

    private ClientKnowledge() {}

    /** Replaces everything the local player knows by the snapshot of the server. */
    public static void apply(CompoundTag tag) {
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            NecroDataCapability.apply(player, tag);
        }
    }

    /** Apply an incremental unlock while the authoritative full snapshot is in flight. */
    public static void applyUnlock(int type, String value) {
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        var data = NecroDataCapability.get(player);
        switch (type) {
            case 0 -> data.triggerBiomeUnlock(value);
            case 1 -> data.triggerEntityUnlock(value);
            case 2 -> data.triggerDimensionUnlock(value);
            case 3 -> data.triggerArtifactUnlock(value);
            case 4 -> data.triggerPageUnlock(value);
            case 5 -> data.triggerWhisperUnlock(value);
            case 6 -> data.triggerMiscUnlock(value);
            case 7 -> data.triggerAdvancementUnlock(value);
            default -> {
            }
        }
    }
}
