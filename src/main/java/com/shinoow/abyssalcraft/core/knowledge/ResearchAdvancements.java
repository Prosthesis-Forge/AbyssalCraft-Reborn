package com.shinoow.abyssalcraft.core.knowledge;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.knowledge.condition.IUnlockCondition;
import com.shinoow.abyssalcraft.core.knowledge.condition.KnowledgePredicate;
import com.shinoow.abyssalcraft.core.knowledge.condition.NecronomiconCondition;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.player.AdvancementCompat;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** The visible advancements that mirror the research of the Necronomicon, with one parent for each category. */
public final class ResearchAdvancements {

    private static final String PREFIX = "research/";
    private static final String CATEGORY_PREFIX = PREFIX + "category/";
    private static final ResourceLocation ROOT = ACRef.id(PREFIX + "root");
    public static final List<String> CATEGORIES = List.of("biome", "dimension", "entity", "misc", "book");
    private static final String[] BOOKS = {"necronomicon", "abyssal_wasteland_necronomicon", "dreadlands_necronomicon",
        "omothol_necronomicon", "abyssalnomicon"};
    /** The players whose advancements this class is changing, whose events are not news. */
    private static final Set<UUID> UPDATING = new HashSet<>();

    private ResearchAdvancements() {}

    public static void award(ServerPlayer player, IResearchItem research) {
        update(player, () -> {
            AdvancementCompat.setDone(player, ROOT, true);
            AdvancementCompat.setDone(player, categoryId(category(research)), true);
            AdvancementCompat.setDone(player, advancementId(research), true);
        });
    }

    /** Completes a research, whatever its conditions, and tells whether it was new. */
    public static boolean complete(ServerPlayer player, IResearchItem research) {
        if (!NecroData.of(player).learn(KnowledgeTopic.RESEARCH, research.getID().toString())) return false;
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
        for (IResearchItem research : ResearchRegistry.instance().getResearchItems()) {
            if (AdvancementCompat.isDone(player, advancementId(research))) {
                changed |= data.learn(KnowledgeTopic.RESEARCH, research.getID().toString());
            }
        }
        synchronize(player);
        if (changed) KnowledgeSync.full(player);
    }

    /** Gives and takes advancements until they match what the player knows. */
    public static void synchronize(ServerPlayer player) {
        NecroData data = NecroData.of(player);
        boolean all = data.hasAllKnowledge();
        Set<String> categories = new HashSet<>();
        update(player, () -> {
            for (IResearchItem research : ResearchRegistry.instance().getResearchItems()) {
                boolean known = KnowledgeGate.isKnown(data, research);
                AdvancementCompat.setDone(player, advancementId(research), known);
                if (known) categories.add(category(research));
            }
            for (String category : CATEGORIES) {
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
        for (IResearchItem research : ResearchRegistry.instance().getResearchItems()) {
            if (!advancementId(research).equals(id)) continue;
            complete(player, research);
            return true;
        }
        return false;
    }

    public static ResourceLocation advancementId(IResearchItem research) {
        return ACRef.id(PREFIX + research.getID().getPath());
    }

    private static ResourceLocation categoryId(String category) {
        return ACRef.id(CATEGORY_PREFIX + category);
    }

    public static String category(IResearchItem research) {
        return switch (research.getUnlockConditions()[0].getType()) {
            case 0, 3, 5 -> "biome";
            case 2 -> "dimension";
            case 1, 4, 6, 11 -> "entity";
            case 12 -> "book";
            default -> "misc";
        };
    }

    /** The item that stands for a category. */
    public static String icon(String category) {
        return switch (category) {
            case "biome" -> "minecraft:grass_block";
            case "dimension" -> "minecraft:ender_eye";
            case "entity" -> "minecraft:rotten_flesh";
            case "book" -> "abyssalcraft:necronomicon";
            default -> "minecraft:experience_bottle";
        };
    }

    /** The translation key of the condition of the research. It takes the names of {@link #conditionTargets}. */
    public static String conditionKey(IResearchItem research) {
        return "gui.abyssalcraft.necronomicon.patchouli.research.condition." + switch (research.getUnlockConditions()[0].getType()) {
            case 0 -> "visit_biome";
            case 3, 5 -> "visit_any_biome";
            case 1 -> "defeat_entity";
            case 4, 6 -> "defeat_any_entity";
            case 11 -> "defeat_all_entities";
            case 2 -> "visit_dimension";
            case 12 -> "open_book";
            default -> "experience";
        };
    }

    /** The translation keys of the names of what the condition asks for. */
    public static List<String> conditionTargets(IResearchItem research) {
        IUnlockCondition condition = research.getUnlockConditions()[0];
        if (condition instanceof NecronomiconCondition book) {
            return List.of("item.abyssalcraft." + BOOKS[book.requiredBookType()]);
        }
        String kind = switch (category(research)) {
            case "biome" -> "biome";
            case "dimension" -> "dimension";
            case "entity" -> "entity";
            default -> "effect";
        };
        Object target = condition.getConditionObject();
        Collection<String> ids = target instanceof String[] values ? List.of(values)
            : target instanceof KnowledgePredicate predicate ? new TreeSet<>(predicate.ids())
            : List.of(String.valueOf(target));
        return ids.stream()
            .map(id -> Util.makeDescriptionId(kind, id.indexOf(':') < 0 ? ACRef.id(id) : ACRef.parse(id))).toList();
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
