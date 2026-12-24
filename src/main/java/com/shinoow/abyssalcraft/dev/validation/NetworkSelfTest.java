package com.shinoow.abyssalcraft.dev.validation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import com.shinoow.abyssalcraft.content.creature.block.DemonBlocks;
import com.shinoow.abyssalcraft.content.ritual.item.InterdimensionalCageItem;
import com.shinoow.abyssalcraft.content.ritual.item.RitualItems;
import com.shinoow.abyssalcraft.content.equipment.Rending;
import com.shinoow.abyssalcraft.content.equipment.StaffOfRendingItem;
import com.shinoow.abyssalcraft.content.transfer.network.DisplayRouteMessage;
import com.shinoow.abyssalcraft.core.energy.network.DisruptionMessage;
import com.shinoow.abyssalcraft.content.creature.network.EvilSheepMessage;
import com.shinoow.abyssalcraft.core.knowledge.KnowledgeTopic;
import com.shinoow.abyssalcraft.core.knowledge.NecroData;
import com.shinoow.abyssalcraft.core.knowledge.network.KnowledgeUnlockMessage;
import com.shinoow.abyssalcraft.core.network.ACNetwork;
import com.shinoow.abyssalcraft.core.network.LineEffectMessage;
import com.shinoow.abyssalcraft.core.knowledge.network.KnowledgeSnapshotMessage;
import com.shinoow.abyssalcraft.core.energy.network.PEStreamMessage;
import com.shinoow.abyssalcraft.content.ritual.network.RitualMessage;
import com.shinoow.abyssalcraft.content.ritual.network.RitualStartMessage;
import com.shinoow.abyssalcraft.content.creature.network.FireMessage;
import com.shinoow.abyssalcraft.content.ritual.network.InterdimensionalCageMessage;
import com.shinoow.abyssalcraft.content.spell.network.MobSpellMessage;
import com.shinoow.abyssalcraft.content.spell.network.OpenSpellbookMessage;
import com.shinoow.abyssalcraft.content.guide.network.NecronomiconPageActionMessage;
import com.shinoow.abyssalcraft.content.transfer.network.SpiritTabletMessage;
import com.shinoow.abyssalcraft.content.ritual.network.StaffModeMessage;
import com.shinoow.abyssalcraft.content.equipment.network.RendMessage;
import com.shinoow.abyssalcraft.content.transfer.network.ToggleStateMessage;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.network.NetworkChannel;
import io.netty.buffer.Unpooled;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

public final class NetworkSelfTest {

    private NetworkSelfTest() {}

    public static void run() {
        require(BuiltInRegistries.BLOCK.getKey(DemonBlocks.MIMIC_FIRE.get()).toString()
            .equals("abyssalcraft:mimic_fire"), "mimic fire registry id changed");
        require(RitualItems.INTERDIMENSIONAL_CAGE.get() instanceof InterdimensionalCageItem,
            "interdimensional cage lost its network behavior");
        require(RitualItems.STAFF_OF_RENDING.get() instanceof StaffOfRendingItem
            && RitualItems.ABYSSAL_WASTELAND_STAFF_OF_RENDING.get() instanceof StaffOfRendingItem
            && RitualItems.DREADLANDS_STAFF_OF_RENDING.get() instanceof StaffOfRendingItem
            && RitualItems.OMOTHOL_STAFF_OF_RENDING.get() instanceof StaffOfRendingItem,
            "Staff of Rending tiers lost their network behavior");
        require(Set.of(
            lineGradient((StaffOfRendingItem) RitualItems.STAFF_OF_RENDING.get()),
            lineGradient((StaffOfRendingItem) RitualItems.ABYSSAL_WASTELAND_STAFF_OF_RENDING.get()),
            lineGradient((StaffOfRendingItem) RitualItems.DREADLANDS_STAFF_OF_RENDING.get()),
            lineGradient((StaffOfRendingItem) RitualItems.OMOTHOL_STAFF_OF_RENDING.get())).size() == 4,
            "Staff of Rending line gradients are no longer tier-specific");
        require(InterdimensionalCageItem.energyCost(1.0F, 2.0F) == 200.0F,
            "interdimensional cage size cost changed");
        require(NetworkSelfTest.class.getClassLoader().getResource(
            "assets/abyssalcraft/blockstates/mimic_fire.json") != null,
            "mimic fire blockstate is missing");
        UUID uuid = UUID.fromString("2b46db9c-84c1-4d14-b2e3-2ca433a7e621");
        BlockPos from = new BlockPos(1, 64, -3);
        BlockPos to = new BlockPos(9, 70, 12);
        NecroData knowledge = new NecroData();
        knowledge.learn(KnowledgeTopic.BIOME, "abyssalcraft:darklands");
        knowledge.learn(KnowledgeTopic.RESEARCH, "abyssalcraft:default");
        List<NetworkChannel.ACPacket> samples = List.of(
            new FireMessage(from),
            new ToggleStateMessage(from),
            new RendMessage(42, InteractionHand.OFF_HAND),
            new StaffModeMessage(),
            new SpiritTabletMessage(SpiritTabletMessage.Action.CLEAR_ROUTE),
            new OpenSpellbookMessage(),
            new MobSpellMessage(42, "abyssalcraft:life_drain", 3),
            new InterdimensionalCageMessage(42, InteractionHand.MAIN_HAND),
            new RitualMessage("cleansing", "", from, false),
            new RitualStartMessage(from, "cleansing", 42, 200),
            new DisruptionMessage("CTHULHU", "lightning", from),
            new EvilSheepMessage(uuid, "RRNet", 42),
            new KnowledgeUnlockMessage(KnowledgeTopic.ENTITY, "abyssalcraft:ghoul"),
            new KnowledgeUnlockMessage(KnowledgeTopic.ARTIFACT, "abyssalcraft:artifact_fixture"),
            new KnowledgeUnlockMessage(KnowledgeTopic.PAGE, "abyssalcraft:page_fixture"),
            new KnowledgeUnlockMessage(KnowledgeTopic.WHISPER, "book/4"),
            new KnowledgeUnlockMessage(KnowledgeTopic.ADVANCEMENT, "abyssalcraft:root"),
            new KnowledgeSnapshotMessage(knowledge),
            new PEStreamMessage(from, to),
            new LineEffectMessage(new Vec3(1.25D, 64.5D, -3.75D),
                new Vec3(9.0D, 70.25D, 12.5D),
                0xE6D6F8FF, 0xE629A8E0, 8),
            new DisplayRouteMessage(List.of(from, to)));
        samples = new ArrayList<>(samples);
        samples.add(new NecronomiconPageActionMessage(
            ACRef.id("information_abyssalcraft_page_1")));

        for (NetworkChannel.ACPacket sample : samples) {
            byte[] first = encode(sample);
            byte[] second = ACNetwork.CHANNEL.roundTrip(sample);
            require(Arrays.equals(first, second), "packet round-trip changed: " + sample.getClass().getSimpleName());
        }
        List<NetworkChannel.ACPacket> sent = samples;
        ACNetwork.CHANNEL.registered().forEach((type, direction) -> {
            NetworkChannel.ACPacket sample = sent.stream().filter(packet -> packet.getClass() == type).findFirst()
                .orElseThrow(() -> new IllegalStateException("no sample of " + type.getSimpleName()));
            NetworkChannel.Direction reverse = direction == NetworkChannel.Direction.SERVER_BOUND
                ? NetworkChannel.Direction.CLIENT_BOUND : NetworkChannel.Direction.SERVER_BOUND;
            require(ACNetwork.CHANNEL.testDirectionGate(sample, direction),
                "expected direction rejected: " + type.getSimpleName());
            require(!ACNetwork.CHANNEL.testDirectionGate(sample, reverse),
                "reverse direction reached handler queue: " + type.getSimpleName());
        });
        System.out.println("RR_NET_SELF_TEST_OK messages=" + ACNetwork.CHANNEL.registered().size()
            + " roundTrips=" + samples.size());
    }

    private static byte[] encode(NetworkChannel.ACPacket packet) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        packet.write(buffer);
        byte[] bytes = new byte[buffer.readableBytes()];
        buffer.readBytes(bytes);
        return bytes;
    }

    private static long lineGradient(StaffOfRendingItem staff) {
        Rending rending = staff.rending(ItemStack.EMPTY);
        return (long) rending.lineStartColor() << 32 | rending.lineEndColor() & 0xFFFFFFFFL;
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}