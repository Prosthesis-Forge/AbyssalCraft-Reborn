package com.shinoow.abyssalcraft.content.knowledge.data;

import java.util.List;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import com.shinoow.abyssalcraft.content.knowledge.KnowledgeContent;
import com.shinoow.abyssalcraft.core.datagen.Advancements;
import com.shinoow.abyssalcraft.core.datagen.Json;
import com.shinoow.abyssalcraft.core.knowledge.IResearchItem;
import com.shinoow.abyssalcraft.core.knowledge.ResearchAdvancements;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/** One advancement for each research. */
public final class ResearchAdvancementData {

    private static final String BOOK_KEYS = "gui.abyssalcraft.necronomicon.";
    private static final String RESEARCH_TEXT = BOOK_KEYS + "patchouli.research.description";

    private final Datagen.Sink sink;

    private ResearchAdvancementData(Datagen.Sink sink) {
        this.sink = sink;
    }

    public static void write(Datagen.Sink sink) {
        new ResearchAdvancementData(sink).research();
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
