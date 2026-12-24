package com.shinoow.abyssalcraft.core.knowledge;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.player.AdvancementCompat;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** The visible advancements that mirror the research of the Necronomicon, with one parent for each category. */
public final class ResearchAdvancements {

    private static final String PREFIX = "research/";
    private static final String CATEGORY_PREFIX = PREFIX + "category/";
    private static final ResourceLocation ROOT = ACRef.id(PREFIX + "root");
    /** The players whose advancements this class is changing, whose events are not news. */
    private static final Set<UUID> UPDATING = new HashSet<>();

    private ResearchAdvancements() {}

    public static void award(ServerPlayer player, Research research) {
        update(player, () -> {
            AdvancementCompat.setDone(player, ROOT, true);
            AdvancementCompat.setDone(player, categoryId(research.category()), true);
            AdvancementCompat.setDone(player, advancementId(research), true);
        });
    }

    /** Completes a research, whatever its conditions, and tells whether it was new. */
    public static boolean complete(ServerPlayer player, Research research) {
        if (!NecroData.of(player).learn(KnowledgeTopic.RESEARCH, research.id().toString())) return false;
        award(player, research);
        KnowledgeSync.full(player);
        return true;
    }

    /** Gives or takes back the knowledge of everything, and tells which of the two it was. */
    public static boolean setAllKnowledge(ServerPlayer player, boolean allKnowledge) {
        NecroData.of(player).setAllKnowledge(allKnowledge);
        synchronize(player);
        KnowledgeSync.full(player);
        return allKnowledge;
    }

    /** Learns the research whose advancement the player already has, then brings the advancements in line. */
    public static void backfill(ServerPlayer player) {
        NecroData data = NecroData.of(player);
        boolean changed = false;
        for (Research research : Researches.ALL) {
            if (AdvancementCompat.isDone(player, advancementId(research))) {
                changed |= data.learn(KnowledgeTopic.RESEARCH, research.id().toString());
            }
        }
        synchronize(player);
        if (changed) KnowledgeSync.full(player);
    }

    /** Gives and takes advancements until they match what the player knows. */
    public static void synchronize(ServerPlayer player) {
        NecroData data = NecroData.of(player);
        boolean all = data.hasAllKnowledge();
        Set<Research.Category> categories = EnumSet.noneOf(Research.Category.class);
        update(player, () -> {
            for (Research research : Researches.ALL) {
                boolean known = KnowledgeGate.isKnown(player, research);
                AdvancementCompat.setDone(player, advancementId(research), known);
                if (known) categories.add(research.category());
            }
            for (Research.Category category : Research.Category.values()) {
                AdvancementCompat.setDone(player, categoryId(category), all || categories.contains(category));
            }
            AdvancementCompat.setDone(player, ROOT, all || !data.learned(KnowledgeTopic.RESEARCH).isEmpty());
        });
    }

    /** Learns the research of an advancement given by a command, and tells whether the id belongs to one. */
    public static boolean recordGranted(ServerPlayer player, ResourceLocation id) {
        if (!id.getNamespace().equals(ModInfo.MOD_ID) || !id.getPath().startsWith(PREFIX) || id.equals(ROOT)
            || id.getPath().startsWith(CATEGORY_PREFIX)) return false;
        if (UPDATING.contains(player.getUUID())) return true;
        for (Research research : Researches.ALL) {
            if (!advancementId(research).equals(id)) continue;
            complete(player, research);
            return true;
        }
        return false;
    }

    public static ResourceLocation advancementId(Research research) {
        return ACRef.id(PREFIX + research.id().getPath());
    }

    private static ResourceLocation categoryId(Research.Category category) {
        return ACRef.id(CATEGORY_PREFIX + category.id());
    }

    private static void update(ServerPlayer player, Runnable action) {
        UPDATING.add(player.getUUID());
        try {
            action.run();
        } finally {
            UPDATING.remove(player.getUUID());
        }
    }
}
