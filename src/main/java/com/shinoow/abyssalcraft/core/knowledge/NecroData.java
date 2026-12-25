package com.shinoow.abyssalcraft.core.knowledge;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.knowledge.PlayerDataCompat;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What a player has learned for the Necronomicon. The server holds the real data and saves it with the player; the
 * client has a copy of it for the book.
 */
public final class NecroData {

    private static final String ALL_KNOWLEDGE = "HasAllKnowledge";

    private final Map<KnowledgeTopic, Set<String>> learned = new EnumMap<>(KnowledgeTopic.class);
    private boolean allKnowledge;

    public static NecroData of(Player player) {
        return PlayerDataCompat.get(player);
    }

    /** Adds a piece of knowledge and tells whether it was new. */
    public boolean learn(KnowledgeTopic topic, String name) {
        return learned.computeIfAbsent(topic, ignored -> new LinkedHashSet<>()).add(name);
    }

    public boolean knows(KnowledgeTopic topic, Object name) {
        return learned(topic).contains(name);
    }

    public Set<String> learned(KnowledgeTopic topic) {
        return Collections.unmodifiableSet(learned.getOrDefault(topic, Set.of()));
    }

    public boolean hasAllKnowledge() {
        return allKnowledge;
    }

    public void setAllKnowledge(boolean allKnowledge) {
        this.allKnowledge = allKnowledge;
    }

    /** Takes over everything {@code other} knows and forgets the rest. */
    public void copyFrom(NecroData other) {
        learned.clear();
        other.learned.forEach((topic, names) -> learned.put(topic, new LinkedHashSet<>(names)));
        allKnowledge = other.allKnowledge;
    }

    public void save(DataWriter out) {
        learned.forEach((topic, names) -> out.putStrings(topic.key, List.copyOf(names)));
        out.putBoolean(ALL_KNOWLEDGE, allKnowledge);
    }

    public void load(DataReader in) {
        learned.clear();
        for (KnowledgeTopic topic : KnowledgeTopic.values()) {
            List<String> names = in.getStrings(topic.key);
            if (!names.isEmpty()) learned.put(topic, new LinkedHashSet<>(names));
        }
        allKnowledge = in.getBoolean(ALL_KNOWLEDGE);
    }

    public void write(FriendlyByteBuf buffer) {
        for (KnowledgeTopic topic : KnowledgeTopic.values()) {
            Set<String> names = learned(topic);
            buffer.writeVarInt(names.size());
            names.forEach(buffer::writeUtf);
        }
        buffer.writeBoolean(allKnowledge);
    }

    public static NecroData read(FriendlyByteBuf buffer) {
        NecroData data = new NecroData();
        for (KnowledgeTopic topic : KnowledgeTopic.values()) {
            Set<String> names = new LinkedHashSet<>();
            for (int left = buffer.readVarInt(); left > 0; left--) names.add(buffer.readUtf());
            data.learned.put(topic, names);
        }
        data.allKnowledge = buffer.readBoolean();
        return data;
    }
}
