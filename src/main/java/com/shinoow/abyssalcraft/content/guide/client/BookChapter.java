package com.shinoow.abyssalcraft.content.guide.client;

import com.shinoow.abyssalcraft.content.guide.NecronomiconBook;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPage;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPages;
import com.shinoow.abyssalcraft.core.knowledge.Research;
import com.shinoow.abyssalcraft.core.knowledge.Researches;
import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * A chapter of a Necronomicon on the mod's own screen.
 *
 * @param parts   the chapters inside it
 * @param entries what it says, in this order
 */
record BookChapter(String id, Component title, Component description, ItemStack icon, List<BookChapter> parts, List<Entry> entries) {

    private static final String KEYS = "gui.abyssalcraft.necronomicon.";

    /**
     * Two facing pages.
     *
     * @param page the page that the server counts as read, or {@code null}
     */
    record Entry(ResourceLocation id, Component title, ItemStack icon, NecronomiconPage page,
                 Consumer<PagePen> left, Consumer<PagePen> right, boolean hasSpellbook) {}

    /** The chapters of a book in their order. */
    static List<BookChapter> of(NecronomiconBook book) {
        List<BookChapter> chapters = new ArrayList<>();
        for (NecronomiconPage.Category category : NecronomiconPage.Category.values()) {
            List<Entry> entries = new ArrayList<>();
            if (category == NecronomiconPage.Category.INFORMATION) entries.add(spellbook());
            for (NecronomiconPage page : NecronomiconPages.all()) {
                if (page.category() == category && book.has(page)) entries.add(entry(page));
            }
            chapters.add(new BookChapter(category.id(), text("catalog." + category.id()), Component.empty(),
                item(category.icon()), List.of(), entries));
        }
        chapters.add(research());
        return chapters;
    }

    private static Entry spellbook() {
        return new Entry(ACRef.id("information/spellbook"), SubjectPages.SPELLBOOK, item("minecraft:paper"), null,
            pen -> written(pen, SubjectPages.SPELLBOOK, text("patchouli.spellbook")), pen -> {}, true);
    }

    private static Entry entry(NecronomiconPage page) {
        Component title = Component.translatable(page.title());
        String kind = page.kind().name().toLowerCase(Locale.ROOT);
        Consumer<PagePen> left = switch (page.kind()) {
            case RITUAL, SPELL, PLACE_OF_POWER -> pen -> SubjectPages.facts(kind, page.subject(), pen);
            default -> pen -> written(pen, title, Component.translatable(page.text()));
        };
        Consumer<PagePen> right = switch (page.kind()) {
            case RITUAL, SPELL, PLACE_OF_POWER -> pen -> SubjectPages.layout(kind, page.subject(), pen);
            case IMAGE -> pen -> SubjectPages.picture(ACRef.parse(page.subject()), pen);
            case ITEM -> pen -> SubjectPages.item(item(page.subject()), pen);
            case RECIPE -> pen -> SubjectPages.recipe(ACRef.parse(page.subject()), pen);
            case TEXT -> pen -> {};
        };
        boolean showsItem = page.kind() == NecronomiconPage.Kind.ITEM || page.kind() == NecronomiconPage.Kind.RECIPE;
        return new Entry(page.entry(), title, item(showsItem ? page.subject() : page.category().icon()), page, left, right,
            page.kind() == NecronomiconPage.Kind.SPELL);
    }

    private static BookChapter research() {
        Component description = text("patchouli.research.description");
        List<BookChapter> parts = new ArrayList<>();
        for (Research.Category category : Research.Category.values()) {
            List<Entry> entries = new ArrayList<>();
            for (Research research : Researches.ALL) {
                if (research.category() != category) continue;
                Component title = Component.translatable(research.nameKey());
                entries.add(new Entry(ACRef.id("research/" + research.id().getPath()), title, item(category.icon()), null,
                    pen -> written(pen, title, description), pen -> SubjectPages.research(research, pen), false));
            }
            parts.add(new BookChapter("research/" + category.id(), text("research.category." + category.id()), description,
                item(category.icon()), List.of(), entries));
        }
        return new BookChapter("research", text("research.title"), description, item("minecraft:experience_bottle"), parts, List.of());
    }

    private static void written(PagePen pen, Component title, Component text) {
        pen.title(title, 0);
        pen.text(List.of(text), PagePen.BODY + 2);
    }

    private static ItemStack item(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ACRef.parse(id)));
    }

    private static Component text(String key) {
        return Component.translatable(KEYS + key);
    }
}
