package com.shinoow.abyssalcraft.core.knowledge;

import com.shinoow.abyssalcraft.core.world.DimensionDataRegistry;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Decides what a player knows. Whoever has all knowledge knows every research, except the ones that {@link
 * Research#mustBeEarned must be earned}.
 */
public final class KnowledgeGate {

    /** Stands for the lack of a book. */
    private static final int NO_BOOK = -1;

    private KnowledgeGate() {}

    /** Whether the player has completed the research or knows everything there is to teach. */
    public static boolean isKnown(Player player, Research research) {
        NecroData data = NecroData.of(player);
        return data.knows(KnowledgeTopic.RESEARCH, research.id().toString()) || data.hasAllKnowledge() && !research.mustBeEarned();
    }

    /** Whether the player knows the research or has done its deed, which completes it. */
    public static boolean isUnlocked(Player player, Research research) {
        return isUnlocked(player, research, NO_BOOK);
    }

    /** Completes everything that the player has done the deed for, and returns how much that was. */
    public static int completeAvailable(Player player) {
        return completeAvailable(player, NO_BOOK);
    }

    /** Like {@link #completeAvailable(Player)} for someone who reads a Necronomicon. */
    public static int completeAvailable(Player player, int bookType) {
        NecroData data = NecroData.of(player);
        int before = data.learned(KnowledgeTopic.RESEARCH).size();
        if (canRead(player, bookType)) Researches.ALL.forEach(research -> isUnlocked(player, research, bookType));
        return data.learned(KnowledgeTopic.RESEARCH).size() - before;
    }

    /** Whether a book is good enough for the dimension the player is in. */
    public static boolean canRead(Player player, int bookType) {
        return bookType == NO_BOOK || DimensionDataRegistry.instance().requiredBookType(player.level().dimension()).stream()
            .anyMatch(required -> bookType >= required);
    }

    private static boolean isUnlocked(Player player, Research research, int bookType) {
        if (isKnown(player, research)) return true;
        NecroData data = NecroData.of(player);
        if (!research.isDone(data, bookType)) return false;
        data.learn(KnowledgeTopic.RESEARCH, research.id().toString());
        if (player instanceof ServerPlayer serverPlayer) ResearchAdvancements.award(serverPlayer, research);
        return true;
    }
}
