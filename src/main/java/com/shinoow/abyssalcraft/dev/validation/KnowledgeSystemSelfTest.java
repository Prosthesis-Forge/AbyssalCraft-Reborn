package com.shinoow.abyssalcraft.dev.validation;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;


import com.shinoow.abyssalcraft.content.creature.anti.AntiEntity;
import com.shinoow.abyssalcraft.platform.data.DataCompat;
import com.shinoow.abyssalcraft.core.knowledge.KnowledgeTopic;
import com.shinoow.abyssalcraft.content.knowledge.NecronomiconActions;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPage;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPages;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.core.knowledge.NecroData;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import com.shinoow.abyssalcraft.content.ritual.NecromancyData;
import com.shinoow.abyssalcraft.core.config.ComplexConfig;
import com.shinoow.abyssalcraft.core.knowledge.Research;
import com.shinoow.abyssalcraft.core.knowledge.Researches;

public final class KnowledgeSystemSelfTest {

    private KnowledgeSystemSelfTest() {}

    public static void run() {
        validateResearches();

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
        require(Arrays.equals(ComplexConfig.parsePortalColor(List.of(255, 255, 255)),
            new int[] {255, 255, 255}),
            "portal color parser changed");
        require(Arrays.equals(ComplexConfig.parseCoraliumOre(List.of(12, 8, 40)),
            new int[] {12, 8, 40}),
            "coralium ore parser changed");
        require("CbA".equals(AntiEntity.reversed("AbC")), "anti-player name inversion changed");

        validatePages();

        System.out.println("RR_KNOWLEDGE_SELF_TEST_OK research=" + Researches.ALL.size() + " pages=" + NecronomiconPages.all().size());
    }

    private static void validateResearches() {
        require(Researches.ALL.size() == 42, "there are " + Researches.ALL.size() + " researches instead of 42");
        for (Research research : Researches.ALL) {
            require(Researches.get(research.id()) == research, "two researches are called " + research.id());
            require(!research.isDone(new NecroData(), -1), research.id() + " is known from the start");
            if (research.category() == Research.Category.ENTITY) {
                research.targets().forEach(id -> require(BuiltInRegistries.ENTITY_TYPE.containsKey(id), "missing entity " + id));
            }
        }
        NecroData data = new NecroData();
        data.learn(KnowledgeTopic.ENTITY, "abyssalcraft:dreadling");
        data.learn(KnowledgeTopic.ENTITY, "abyssalcraft:jzahar");
        require(isDone("dreadling", data, -1) && isDone("dread_mob", data, -1), "a defeated dreadling completes nothing");
        require(!isDone("ghoul", data, -1) && !isDone("kill_all_bosses", data, -1), "one creature completes too much");
        require(!isDone("dreadlands_necro", data, 1) && isDone("dreadlands_necro", data, 2) && isDone("dreadlands_necro", data, 3),
            "the wrong books complete the research about the Dreadlands Necronomicon");
    }

    private static boolean isDone(String research, NecroData data, int bookType) {
        return Researches.get(ACRef.id(research)).isDone(data, bookType);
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

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException(message);
        }
    }
}
