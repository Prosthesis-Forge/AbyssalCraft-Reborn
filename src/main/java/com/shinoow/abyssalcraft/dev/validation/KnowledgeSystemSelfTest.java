package com.shinoow.abyssalcraft.dev.validation;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


import com.shinoow.abyssalcraft.platform.data.DataCompat;
import com.shinoow.abyssalcraft.core.knowledge.KnowledgeTopic;
import com.shinoow.abyssalcraft.content.knowledge.KnowledgeContent;
import com.shinoow.abyssalcraft.content.knowledge.NecronomiconActions;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPage;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPages;
import com.shinoow.abyssalcraft.core.knowledge.IResearchItem;
import com.shinoow.abyssalcraft.core.knowledge.ResearchRegistry;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.core.knowledge.KnowledgeType;
import com.shinoow.abyssalcraft.core.knowledge.NecroData;
import com.shinoow.abyssalcraft.core.knowledge.condition.ConditionProcessorRegistry;
import com.shinoow.abyssalcraft.core.knowledge.condition.IUnlockCondition;
import com.shinoow.abyssalcraft.core.knowledge.condition.KnowledgePredicate;
import com.shinoow.abyssalcraft.core.knowledge.condition.NecronomiconCondition;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import com.shinoow.abyssalcraft.content.ritual.NecromancyData;
import com.shinoow.abyssalcraft.core.config.ComplexConfig;
import com.shinoow.abyssalcraft.content.plague.EffectHooks;

public final class KnowledgeSystemSelfTest {

    private KnowledgeSystemSelfTest() {}

    public static void run() {
        KnowledgeContent.bootstrap();
        KnowledgeContent.bootstrapOfferings();
        require(KnowledgeContent.researches().size() == 42, "research catalog is not 42");
        require(KnowledgeContent.conditions().size() == 42, "condition catalog is not 42");

        Set<String> researchIds = new HashSet<>();
        for (IResearchItem research : KnowledgeContent.researches()) {
            require(researchIds.add(research.getID().toString()), "duplicate research " + research.getID());
            require(research.getRequiredLevel() == 0 && research.getPointsCost() == 0,
                "legacy research economy changed for " + research.getID());
            require(research.getUnlockConditions().length == 1,
                "research must have one catalog condition " + research.getID());
        }

        ConditionProcessorRegistry processors = ConditionProcessorRegistry.instance();
        for (IUnlockCondition condition : KnowledgeContent.conditions()) {
            if (condition.getType() >= 0 && condition.getType() != NecronomiconCondition.TYPE) {
                require(processors.hasProcessor(condition.getType()), "missing processor " + condition.getType());
            }
            validateEntityIds(condition);
        }

        int offerings = 0;
        for (KnowledgeType type : KnowledgeType.values()) {
            offerings += ResearchRegistry.instance().getOfferingsForType(type).size();
        }
        require(offerings == 11, "offering catalog is not 11");

        NecroData data = new NecroData();
        require(data.learn(KnowledgeTopic.ENTITY, "abyssalcraft:ghoul"), "first mutation was ignored");
        require(!data.learn(KnowledgeTopic.ENTITY, "abyssalcraft:ghoul"), "duplicate mutation changed store");
        require(data.learn(KnowledgeTopic.ARTIFACT, "abyssalcraft:artifact_fixture"), "artifact trigger was ignored");
        require(data.learn(KnowledgeTopic.PAGE, "abyssalcraft:page_fixture"), "page trigger was ignored");
        require(data.learn(KnowledgeTopic.WHISPER, "book/4"), "whisper trigger was ignored");
        NecroData reconnected = new NecroData();
        reconnected.load(DataCompat.written(null, data::save));
        require(reconnected.knows(KnowledgeTopic.ARTIFACT, "abyssalcraft:artifact_fixture")
            && reconnected.knows(KnowledgeTopic.PAGE, "abyssalcraft:page_fixture")
            && reconnected.knows(KnowledgeTopic.WHISPER, "book/4"), "knowledge NBT reconnect lost triggers");
        require(reconnected.learned(KnowledgeTopic.RESEARCH).isEmpty() && !reconnected.hasAllKnowledge(),
            "knowledge appeared from nowhere");

        require(processors.hasProcessor(5) && processors.hasProcessor(6), "predicate processors are not permanent");
        require(!ConditionProcessorRegistry.matchesRegistered(KnowledgePredicate.DARKLANDS_BIOMES,
            "abyssalcraft:not_registered", BuiltInRegistries.ITEM), "stale type 5 registry id matched");
        require(!ConditionProcessorRegistry.matchesRegistered(KnowledgePredicate.DREAD_ENTITIES,
            "abyssalcraft:not_registered", BuiltInRegistries.ENTITY_TYPE), "stale type 6 entity matched registry");
        NecroData predicateData = new NecroData();
        predicateData.learn(KnowledgeTopic.ENTITY, "abyssalcraft:dreadling");
        require(processors.getProcessor(6).processUnlock(
            new com.shinoow.abyssalcraft.core.knowledge.condition.EntityPredicateCondition(
                KnowledgePredicate.DREAD_ENTITIES), predicateData, null), "registered type 6 entity did not match");
        NecroData stalePredicateData = new NecroData();
        stalePredicateData.learn(KnowledgeTopic.ENTITY, "abyssalcraft:not_registered");
        require(!processors.getProcessor(6).processUnlock(
            new com.shinoow.abyssalcraft.core.knowledge.condition.EntityPredicateCondition(
                KnowledgePredicate.DREAD_ENTITIES), stalePredicateData, null), "stale type 6 entity matched");
        require(NecronomiconActions.actionIds().equals(List.of("create_altar", "ritual", "place_of_power")),
            "Necronomicon action registry changed");

        NecromancyData snapshots = new NecromancyData();
        for (int i = 0; i < 21; i++) snapshots.storeData("mob-" + i, new CompoundTag(), i % 3);
        require(snapshots.getData().size() == 20, "necromancy snapshot cap is not 20");
        require(snapshots.find("mob-0") == null && snapshots.find("mob-20") != null,
            "necromancy snapshot eviction order changed");
        NecromancyData reloaded = new NecromancyData();
        reloaded.loadData(DataCompat.written(null, snapshots::saveData));
        require(reloaded.getData().equals(snapshots.getData()), "necromancy snapshot round-trip failed");
        require(NecromancyData.crystalSize(0.74F) == 0 && NecromancyData.crystalSize(0.75F) == 1
            && NecromancyData.crystalSize(1.5F) == 2, "necromancy crystal-size boundaries changed");
        require(java.util.Arrays.equals(ComplexConfig.parsePortalColor(java.util.List.of(255, 255, 255)),
            new int[] {255, 255, 255}),
            "portal color parser changed");
        require(java.util.Arrays.equals(ComplexConfig.parseCoraliumOre(java.util.List.of(12, 8, 40)),
            new int[] {12, 8, 40}),
            "coralium ore parser changed");
        require("CbA".equals(EffectHooks.invertName("AbC")), "anti-player name inversion changed");

        validatePages();

        System.out.printf("RR_KNOWLEDGE_SELF_TEST_OK research=%d conditions=%d offerings=%d pages=%d%n",
            KnowledgeContent.researches().size(), KnowledgeContent.conditions().size(), offerings,
            NecronomiconPages.all().size());
    }

    /** Each book has the pages of the one before it and more, and the last one has them all. */
    private static void validatePages() {
        Collection<NecronomiconPage> pages = NecronomiconPages.all();
        long previous = 0;
        for (int book = 0; book < 5; book++) {
            int type = book;
            long count = pages.stream().filter(page -> page.isIn(type)).count();
            require(count > previous, "the book " + book + " has no page of its own");
            previous = count;
        }
        require(previous == pages.size(), "the Abyssalnomicon lacks a page");
        require(pages.stream().noneMatch(page -> page.isIn(-1)), "a page can be read without a book");
        require(NecronomiconPages.find(ACRef.id("not_a_page")).isEmpty(), "an unknown page was found");
    }

    private static void validateEntityIds(IUnlockCondition condition) {
        Object value = condition.getConditionObject();
        if (condition.getType() == 1) {
            requireEntity((String) value);
        } else if (condition.getType() == 4 || condition.getType() == 11) {
            for (String id : (String[]) value) {
                requireEntity(id);
            }
        } else if (condition.getType() == 6) {
            for (String id : ((KnowledgePredicate) value).ids()) {
                requireEntity(id);
            }
        }
    }

    private static void requireEntity(String id) {
        require(BuiltInRegistries.ENTITY_TYPE.containsKey(ACRef.parse(id)), "missing entity " + id);
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}