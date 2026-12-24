package com.shinoow.abyssalcraft.core.knowledge;

import com.shinoow.abyssalcraft.core.knowledge.condition.ConditionProcessorRegistry;
import com.shinoow.abyssalcraft.core.knowledge.condition.IUnlockCondition;
import com.shinoow.abyssalcraft.core.knowledge.condition.NecronomiconCondition;
import com.shinoow.abyssalcraft.core.world.DimensionDataRegistry;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Decides whether a player has unlocked something in the Necronomicon. Research that passes is recorded for good. With
 * all knowledge unlocked every condition holds, except the one that asks for a whole group of creatures.
 */
public final class KnowledgeGate {

    private KnowledgeGate() {}

    /** Whether a single condition is satisfied by {@code data}. */
    public static boolean isUnlocked(NecroData data, IUnlockCondition cond, Player player) {
        return isUnlocked(data, cond, player, -1);
    }

    /** Evaluate a condition with the tier of the Necronomicon currently being used. */
    public static boolean isUnlocked(NecroData data, IUnlockCondition cond, Player player, int bookType) {
        if (cond.getType() == -2) {
            return false;
        }
        if (!isBookAllowedInDimension(player, bookType)) {
            return false;
        }
        if (cond instanceof NecronomiconCondition bookCondition) {
            return bookType >= bookCondition.requiredBookType();
        }
        if (cond.getType() == -1 || data.hasAllKnowledge() && cond.getType() != 11) {
            return true;
        }
        return ConditionProcessorRegistry.instance().getProcessor(cond.getType()).processUnlock(cond, data, player);
    }

    /** Whether a research is unlocked (all conditions met); auto-completes it in {@code data} when it is. */
    public static boolean isUnlocked(NecroData data, IResearchItem research, Player player) {
        return isUnlocked(data, research, player, -1);
    }

    /** Evaluate and auto-complete research in the context of a specific book tier. */
    public static boolean isUnlocked(NecroData data, IResearchItem research, Player player, int bookType) {
        if (research.getRequiredLevel() == -2 || !isBookAllowedInDimension(player, bookType)) return false;
        String id = research.getID().toString();
        if (data.hasAllKnowledge() || data.knows(KnowledgeTopic.RESEARCH, id)) return true;
        if (research.getRequiredLevel() != -1) {
            for (IUnlockCondition condition : research.getUnlockConditions()) {
                if (!isUnlocked(data, condition, player, bookType)) return false;
            }
        }
        data.learn(KnowledgeTopic.RESEARCH, id);
        if (player instanceof ServerPlayer serverPlayer) ResearchAdvancements.award(serverPlayer, research);
        return true;
    }

    private static boolean isBookAllowedInDimension(Player player, int bookType) {
        if (bookType < 0) return true;
        return DimensionDataRegistry.instance().requiredBookType(player.level().dimension()).stream()
            .anyMatch(required -> bookType >= required);
    }
}
