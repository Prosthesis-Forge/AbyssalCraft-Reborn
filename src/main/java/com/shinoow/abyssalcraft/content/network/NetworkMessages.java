package com.shinoow.abyssalcraft.content.network;

import com.shinoow.abyssalcraft.content.ritual.network.CleansingRitualMessage;
import com.shinoow.abyssalcraft.content.transfer.network.DisplayRoutesMessage;
import com.shinoow.abyssalcraft.content.energy.network.DisruptionMessage;
import com.shinoow.abyssalcraft.content.creature.network.EvilSheepMessage;
import com.shinoow.abyssalcraft.core.knowledge.network.KnowledgeUnlockMessage;
import com.shinoow.abyssalcraft.core.network.ACNetwork;
import com.shinoow.abyssalcraft.core.network.LineEffectMessage;
import com.shinoow.abyssalcraft.core.knowledge.network.NecroDataCapMessage;
import com.shinoow.abyssalcraft.core.energy.network.PEStreamMessage;
import com.shinoow.abyssalcraft.content.ritual.network.RitualMessage;
import com.shinoow.abyssalcraft.content.ritual.network.RitualStartMessage;
import com.shinoow.abyssalcraft.core.knowledge.network.ShouldSyncMessage;
import com.shinoow.abyssalcraft.content.ritual.network.SyncNecromancyDataMessage;
import com.shinoow.abyssalcraft.core.menu.network.WindowPropertyMessage;
import com.shinoow.abyssalcraft.content.creature.network.FireMessage;
import com.shinoow.abyssalcraft.content.ritual.network.InterdimensionalCageMessage;
import com.shinoow.abyssalcraft.content.spell.network.MobSpellMessage;
import com.shinoow.abyssalcraft.content.knowledge.network.NecronomiconPageActionMessage;
import com.shinoow.abyssalcraft.content.spell.network.OpenSpellbookMessage;
import com.shinoow.abyssalcraft.core.knowledge.network.PrepareSyncMessage;
import com.shinoow.abyssalcraft.content.transfer.network.SpiritTabletMessage;
import com.shinoow.abyssalcraft.content.ritual.network.StaffModeMessage;
import com.shinoow.abyssalcraft.content.ritual.network.StaffOfRendingMessage;
import com.shinoow.abyssalcraft.core.menu.network.ToggleStateMessage;
import com.shinoow.abyssalcraft.core.menu.network.TransferStackMessage;
import com.shinoow.abyssalcraft.core.menu.network.UpdateModeMessage;
import com.shinoow.abyssalcraft.platform.network.NetworkChannel;

/**
 * Every message of the mod with its id on the wire. Ids are stable: a new message takes the next free one, and
 * an id is never reused.
 */
public final class NetworkMessages {

    private NetworkMessages() {}

    /** Registers all messages; called once before the channel is bound to the mod bus. */
    public static void register() {
        NetworkChannel channel = ACNetwork.CHANNEL;
        // --- server-bound (client -> server), ids 0-10 ---
        channel.register(0, FireMessage.class, NetworkChannel.Direction.SERVER_BOUND, FireMessage::new);
        channel.register(1, UpdateModeMessage.class, NetworkChannel.Direction.SERVER_BOUND, UpdateModeMessage::new);
        channel.register(2, ToggleStateMessage.class, NetworkChannel.Direction.SERVER_BOUND, ToggleStateMessage::new);
        channel.register(3, StaffOfRendingMessage.class, NetworkChannel.Direction.SERVER_BOUND, StaffOfRendingMessage::new);
        channel.register(4, StaffModeMessage.class, NetworkChannel.Direction.SERVER_BOUND, StaffModeMessage::new);
        channel.register(5, SpiritTabletMessage.class, NetworkChannel.Direction.SERVER_BOUND, SpiritTabletMessage::new);
        channel.register(6, PrepareSyncMessage.class, NetworkChannel.Direction.SERVER_BOUND, PrepareSyncMessage::new);
        channel.register(7, OpenSpellbookMessage.class, NetworkChannel.Direction.SERVER_BOUND, OpenSpellbookMessage::new);
        channel.register(8, MobSpellMessage.class, NetworkChannel.Direction.SERVER_BOUND, MobSpellMessage::new);
        channel.register(9, InterdimensionalCageMessage.class, NetworkChannel.Direction.SERVER_BOUND, InterdimensionalCageMessage::new);
        channel.register(10, TransferStackMessage.class, NetworkChannel.Direction.SERVER_BOUND, TransferStackMessage::new);
        // --- client-bound (server -> client), ids 11-22 ---
        channel.register(11, WindowPropertyMessage.class, NetworkChannel.Direction.CLIENT_BOUND, WindowPropertyMessage::new);
        channel.register(12, RitualMessage.class, NetworkChannel.Direction.CLIENT_BOUND, RitualMessage::new);
        channel.register(13, RitualStartMessage.class, NetworkChannel.Direction.CLIENT_BOUND, RitualStartMessage::new);
        channel.register(14, CleansingRitualMessage.class, NetworkChannel.Direction.CLIENT_BOUND, CleansingRitualMessage::new);
        channel.register(15, DisruptionMessage.class, NetworkChannel.Direction.CLIENT_BOUND, DisruptionMessage::new);
        channel.register(16, EvilSheepMessage.class, NetworkChannel.Direction.CLIENT_BOUND, EvilSheepMessage::new);
        channel.register(17, KnowledgeUnlockMessage.class, NetworkChannel.Direction.CLIENT_BOUND, KnowledgeUnlockMessage::new);
        channel.register(18, NecroDataCapMessage.class, NetworkChannel.Direction.CLIENT_BOUND, NecroDataCapMessage::new);
        channel.register(19, PEStreamMessage.class, NetworkChannel.Direction.CLIENT_BOUND, PEStreamMessage::new);
        channel.register(20, ShouldSyncMessage.class, NetworkChannel.Direction.CLIENT_BOUND, ShouldSyncMessage::new);
        channel.register(21, SyncNecromancyDataMessage.class, NetworkChannel.Direction.CLIENT_BOUND, SyncNecromancyDataMessage::new);
        channel.register(22, DisplayRoutesMessage.class, NetworkChannel.Direction.CLIENT_BOUND, DisplayRoutesMessage::new);
        // --- modern extension (not part of the frozen 23-message legacy catalog) ---
        channel.register(23, NecronomiconPageActionMessage.class, NetworkChannel.Direction.SERVER_BOUND,
            NecronomiconPageActionMessage::new);
        channel.register(24, LineEffectMessage.class, NetworkChannel.Direction.CLIENT_BOUND,
            LineEffectMessage::new);
    }
}
