package com.shinoow.abyssalcraft.content.knowledge.data;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import com.shinoow.abyssalcraft.content.knowledge.KnowledgeContent;
import com.shinoow.abyssalcraft.core.datagen.Advancements;
import com.shinoow.abyssalcraft.core.datagen.Json;
import com.shinoow.abyssalcraft.core.knowledge.IResearchItem;
import com.shinoow.abyssalcraft.core.knowledge.ResearchAdvancements;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/** The advancements: one line through the ores of the dimensions, and one entry for each research. */
public final class KnowledgeAdvancements {

    private static final String BOOK_KEYS = "gui.abyssalcraft.necronomicon.";
    private static final String RESEARCH_TEXT = BOOK_KEYS + "patchouli.research.description";

    private final Datagen.Sink sink;

    private KnowledgeAdvancements(Datagen.Sink sink) {
        this.sink = sink;
    }

    public static void write(Datagen.Sink sink) {
        KnowledgeAdvancements advancements = new KnowledgeAdvancements(sink);
        advancements.ores();
        advancements.research();
    }

    private void ores() {
        story("necro", "necronomicon", "necronomicon").background("textures/block/darkstone.png").write(sink, "root");
        story("mineaby", "abyssalnite_ore", "abyssalnite_ore").parent("root").write(sink, "mine_abyssalnite");
        story("minecorgem", "coralium_gem", Stream.concat(Stream.of("coralium_gem", "coralium_ore"),
            IntStream.rangeClosed(2, 9).mapToObj(size -> "coralium_gem_cluster_" + size)).toArray(String[]::new))
            .parent("mine_abyssalnite").write(sink, "mine_coralium");
        story("shadowgems", "shadow_gem", "shadow_gem").parent("mine_coralium").write(sink, "shadow_gems");
        story("minecor", "abyssal_coralium_ore", "abyssal_coralium_ore", "pearlescent_coralium_ore", "liquified_coralium_ore")
            .parent("shadow_gems").write(sink, "mine_abyssal_coralium");
        story("mineabyores", "abyssal_diamond_ore", "abyssal_diamond_ore", "abyssal_gold_ore", "abyssal_iron_ore",
            "abyssal_copper_ore", "abyssal_tin_ore",
            "abyssal_nitre_ore").parent("mine_abyssal_coralium").write(sink, "mine_abyssal_ores");
        story("minedread", "dreaded_abyssalnite_ore", "dreadlands_abyssalnite_ore", "dreaded_abyssalnite_ore")
            .parent("mine_abyssal_ores").write(sink, "mine_dreadlands_ores");
        story("dreadium", "dreadium_ingot", "dreadium_ingot").parent("mine_dreadlands_ores").write(sink, "dreadium");
        story("ethaxium", "ethaxium_ingot", "ethaxium_ingot").parent("dreadium").write(sink, "ethaxium");
    }

    /** An advancement for having one of the items. */
    private static Advancements story(String text, String icon, String... items) {
        String key = "advancements.abyssalcraft." + text;
        return new Advancements(icon, key + ".title", key + ".description").having(items);
    }

    private void research() {
        new Advancements("necronomicon", BOOK_KEYS + "research.title", RESEARCH_TEXT)
            .parent("root").granted().write(sink, "research/root");
        new Advancements("minecraft:barrier", BOOK_KEYS + "patchouli.locked.title", BOOK_KEYS + "patchouli.locked.description")
            .parent("research/root").silent().granted().write(sink, "research/always_locked");
        for (String category : ResearchAdvancements.CATEGORIES) {
            new Advancements(ResearchAdvancements.icon(category), BOOK_KEYS + "research.category." + category, RESEARCH_TEXT)
                .parent("research/root").granted().write(sink, "research/category/" + category);
        }
        for (IResearchItem research : KnowledgeContent.researches()) {
            String category = ResearchAdvancements.category(research);
            new Advancements(ResearchAdvancements.icon(category), research.getName(), RESEARCH_TEXT)
                .description(condition(research)).goal().parent("research/category/" + category).granted()
                .write(sink, ResearchAdvancements.advancementId(research).toString());
        }
    }

    /** What the research asks for, with the names in one text. */
    private static JsonObject condition(IResearchItem research) {
        List<String> targets = ResearchAdvancements.conditionTargets(research);
        JsonObject names = Advancements.translated(targets.get(0));
        JsonArray more = new JsonArray();
        for (String target : targets.subList(1, targets.size())) {
            more.add(Json.object("text", ", "));
            more.add(Advancements.translated(target));
        }
        if (!more.isEmpty()) names.add("extra", more);
        return Json.object("translate", ResearchAdvancements.conditionKey(research), "with", Json.array(names));
    }
}
