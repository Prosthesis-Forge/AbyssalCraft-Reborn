package com.shinoow.abyssalcraft.content.network;

import java.util.function.Function;

import com.shinoow.abyssalcraft.content.creature.network.EvilSheepMessage;
import com.shinoow.abyssalcraft.content.creature.network.FireMessage;
import com.shinoow.abyssalcraft.content.equipment.network.StaffOfRendingMessage;
import com.shinoow.abyssalcraft.content.guide.network.NecronomiconPageActionMessage;
import com.shinoow.abyssalcraft.content.ritual.network.InterdimensionalCageMessage;
import com.shinoow.abyssalcraft.content.ritual.network.RitualMessage;
import com.shinoow.abyssalcraft.content.ritual.network.RitualStartMessage;
import com.shinoow.abyssalcraft.content.ritual.network.StaffModeMessage;
import com.shinoow.abyssalcraft.content.spell.network.MobSpellMessage;
import com.shinoow.abyssalcraft.content.spell.network.OpenSpellbookMessage;
import com.shinoow.abyssalcraft.content.transfer.network.DisplayRouteMessage;
import com.shinoow.abyssalcraft.content.transfer.network.SpiritTabletMessage;
import com.shinoow.abyssalcraft.content.transfer.network.ToggleStateMessage;
import com.shinoow.abyssalcraft.core.energy.network.DisruptionMessage;
import com.shinoow.abyssalcraft.core.energy.network.PEStreamMessage;
import com.shinoow.abyssalcraft.core.knowledge.network.KnowledgeUnlockMessage;
import com.shinoow.abyssalcraft.core.knowledge.network.KnowledgeSnapshotMessage;
import com.shinoow.abyssalcraft.core.network.ACNetwork;
import com.shinoow.abyssalcraft.core.network.LineEffectMessage;
import com.shinoow.abyssalcraft.platform.network.NetworkChannel.ACPacket;
import com.shinoow.abyssalcraft.platform.network.NetworkChannel.Direction;

import net.minecraft.network.FriendlyByteBuf;

/** Every message of the mod. Both sides must register the same ones in the same order. */
public final class NetworkMessages {

    private NetworkMessages() {}

    /** Called once, before the channel is bound to the mod bus. */
    public static void register() {
        toServer(FireMessage.class, FireMessage::new);
        toServer(ToggleStateMessage.class, ToggleStateMessage::new);
        toServer(StaffOfRendingMessage.class, StaffOfRendingMessage::new);
        toServer(StaffModeMessage.class, StaffModeMessage::new);
        toServer(SpiritTabletMessage.class, SpiritTabletMessage::new);
        toServer(OpenSpellbookMessage.class, OpenSpellbookMessage::new);
        toServer(MobSpellMessage.class, MobSpellMessage::new);
        toServer(InterdimensionalCageMessage.class, InterdimensionalCageMessage::new);
        toServer(NecronomiconPageActionMessage.class, NecronomiconPageActionMessage::new);

        toClient(RitualMessage.class, RitualMessage::new);
        toClient(RitualStartMessage.class, RitualStartMessage::new);
        toClient(DisruptionMessage.class, DisruptionMessage::new);
        toClient(EvilSheepMessage.class, EvilSheepMessage::new);
        toClient(KnowledgeUnlockMessage.class, KnowledgeUnlockMessage::new);
        toClient(KnowledgeSnapshotMessage.class, KnowledgeSnapshotMessage::new);
        toClient(PEStreamMessage.class, PEStreamMessage::new);
        toClient(DisplayRouteMessage.class, DisplayRouteMessage::new);
        toClient(LineEffectMessage.class, LineEffectMessage::new);
    }

    private static <M extends ACPacket> void toServer(Class<M> type, Function<FriendlyByteBuf, M> decoder) {
        ACNetwork.CHANNEL.register(type, Direction.SERVER_BOUND, decoder);
    }

    private static <M extends ACPacket> void toClient(Class<M> type, Function<FriendlyByteBuf, M> decoder) {
        ACNetwork.CHANNEL.register(type, Direction.CLIENT_BOUND, decoder);
    }
}
