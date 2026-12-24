package com.shinoow.abyssalcraft.content.guide.data;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import net.minecraft.resources.ResourceLocation;

import com.shinoow.abyssalcraft.content.guide.NecronomiconPage;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPages;
import com.shinoow.abyssalcraft.content.knowledge.KnowledgeContent;
import com.shinoow.abyssalcraft.core.datagen.Json;
import com.shinoow.abyssalcraft.core.knowledge.IResearchItem;
import com.shinoow.abyssalcraft.core.knowledge.ResearchAdvancements;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/**
 * The five Necronomicons as books of Patchouli. Each book has the pages of the ones before it. Every entry starts with
 * a page of the mod's own, which tells the server that the player has read it.
 */
public final class BookData {

    private static final String KEYS = "gui.abyssalcraft.necronomicon.";
    private static final String COMPONENTS = "com.shinoow.abyssalcraft.content.guide.client.";
    private static final String SPELLBOOK = "container.abyssalcraft.spellbook";
    private static final String ALWAYS_LOCKED = "always_locked";

    private enum Book {
        NECRONOMICON("brown"),
        ABYSSAL_WASTELAND_NECRONOMICON("green"),
        DREADLANDS_NECRONOMICON("red"),
        OMOTHOL_NECRONOMICON("purple"),
        ABYSSALNOMICON("gray");

        private final String cover;

        Book(String cover) {
            this.cover = cover;
        }

        private String id() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    private final Datagen.Sink sink;
    private final Book book;
    /** The titles of the entries, which must differ because the book lists them by title. */
    private final Set<String> titles = new HashSet<>();

    private BookData(Datagen.Sink sink, Book book) {
        this.sink = sink;
        this.book = book;
    }

    public static void write(Datagen.Sink sink) {
        for (Book book : Book.values()) new BookData(sink, book).write();
    }

    private void write() {
        sink.json(Datagen.Kind.DATA, "patchouli_books/" + book.id() + "/book", Json.object(
            "name", "item.abyssalcraft." + book.id(),
            "landing_text", KEYS + "intro.text",
            "version", 1,
            "use_resource_pack", true,
            "i18n", true,
            "dont_generate_book", true,
            "custom_book_item", Datagen.id(book.id()),
            "book_texture", "patchouli:textures/gui/book_" + book.cover + ".png",
            "show_progress", true,
            "show_toasts", true,
            "advancements_tab", Datagen.id("root"),
            "text_overflow_mode", "resize"));
        templates();
        categories();
        entry("information/spellbook", Json.object("name", SPELLBOOK, "category", Datagen.id("information"),
            "icon", "minecraft:paper", "sortnum", -100,
            "pages", Json.array(action(SPELLBOOK, KEYS + "patchouli.spellbook", "spellbook", ""))));
        int order = 0;
        for (NecronomiconPage page : NecronomiconPages.all()) {
            order++;
            if (page.isIn(book.ordinal())) page(page, order);
        }
        for (IResearchItem research : KnowledgeContent.researches()) research(research);
    }

    /** The two kinds of pages that the mod draws itself. */
    private void templates() {
        file("templates/action", Json.object("components", Json.array(
            Json.object("type", "patchouli:header", "text", "#title", "x", -1, "y", -1),
            Json.object("type", "patchouli:text", "text", "#text", "x", 0, "y", 20, "max_width", 100),
            Json.object("type", "patchouli:custom", "class", COMPONENTS + "PatchouliActionComponent", "x", 0, "y", 140,
                "action", "#action", "page", "#page"))));
        file("templates/manifest", Json.object("components", Json.array(
            Json.object("type", "patchouli:custom", "class", COMPONENTS + "PatchouliManifestComponent", "x", 0, "y", 8,
                "kind", "#kind", "id", "#id", "page", "#page"))));
    }

    private void categories() {
        NecronomiconPage.Category[] categories = NecronomiconPage.Category.values();
        for (NecronomiconPage.Category category : categories) {
            String key = KEYS + "catalog." + folder(category);
            file("categories/" + folder(category), Json.object("name", key, "description", key,
                "icon", Datagen.id(book.id()), "sortnum", category.ordinal()));
        }
        String description = KEYS + "patchouli.research.description";
        file("categories/research", Json.object("name", KEYS + "research.title", "description", description,
            "icon", "minecraft:experience_bottle", "sortnum", categories.length));
        List<String> researches = ResearchAdvancements.CATEGORIES;
        for (int index = 0; index < researches.size(); index++) {
            String category = researches.get(index);
            file("categories/research/" + category, Json.object("name", KEYS + "research.category." + category,
                "description", description, "icon", ResearchAdvancements.icon(category),
                "parent", Datagen.id("research"), "sortnum", index));
        }
    }

    private void page(NecronomiconPage page, int order) {
        JsonObject first = switch (page.kind()) {
            case RITUAL, SPELL, PLACE_OF_POWER -> manifest(page.kind().name().toLowerCase(Locale.ROOT), page.subject(),
                page.id().toString());
            default -> action(page.title(), page.text(), "study", page.id().toString());
        };
        JsonArray pages = Json.array(first);
        switch (page.kind()) {
            case IMAGE -> pages.add(Json.object("type", "patchouli:image", "images", Json.strings(List.of(page.subject())),
                "title", page.title()));
            case ITEM -> pages.add(Json.object("type", "patchouli:spotlight", "item", page.subject(), "title", page.title()));
            case RECIPE -> pages.add(Json.object("type", "patchouli:crafting", "recipe", page.subject(), "title", page.title()));
            default -> { }
        }
        String icon = page.kind() == NecronomiconPage.Kind.ITEM ? page.subject() : Datagen.id(book.id());
        JsonObject entry = Json.object("name", page.title(), "category", Datagen.id(folder(page.category())),
            "icon", icon, "sortnum", order, "pages", pages);
        ResourceLocation research = page.research();
        if (research != null) {
            entry.addProperty("advancement", Datagen.id("research/" + research.getPath()));
            if (research.getPath().equals(ALWAYS_LOCKED)) entry.addProperty("secret", true);
        }
        if (page.kind() == NecronomiconPage.Kind.RECIPE) {
            entry.add("extra_recipe_mappings", Json.object(page.subject(), 1));
        }
        String path = page.id().getPath();
        entry(path.indexOf('/') < 0 ? folder(page.category()) + "/" + path : path, entry);
    }

    private void research(IResearchItem research) {
        String category = ResearchAdvancements.category(research);
        JsonObject quest = Json.object("type", "patchouli:quest",
            "trigger", ResearchAdvancements.advancementId(research).toString(),
            "title", research.getName(), "text", KEYS + "patchouli.research.description");
        String name = research.getID().getPath();
        entry("research/" + name, Json.object("name", research.getName(), "category", Datagen.id("research/" + category),
            "icon", ResearchAdvancements.icon(category), "read_by_default", true,
            "pages", Json.array(quest, manifest("research", name, ""))));
    }

    private void entry(String path, JsonObject entry) {
        String title = entry.get("name").getAsString();
        if (!titles.add(title)) throw new IllegalStateException("Two entries of " + book.id() + " are called " + title);
        file("entries/" + path, entry);
    }

    private void file(String path, JsonObject json) {
        sink.json(Datagen.Kind.ASSET, "patchouli_books/" + book.id() + "/en_us/" + path, json);
    }

    private static JsonObject action(String title, String text, String action, String page) {
        return Json.object("type", Datagen.id("action"), "title", title, "text", text, "action", action, "page", page);
    }

    private static JsonObject manifest(String kind, String id, String page) {
        return Json.object("type", Datagen.id("manifest"), "kind", kind, "id", id, "page", page);
    }

    private static String folder(NecronomiconPage.Category category) {
        return category.name().toLowerCase(Locale.ROOT);
    }
}
