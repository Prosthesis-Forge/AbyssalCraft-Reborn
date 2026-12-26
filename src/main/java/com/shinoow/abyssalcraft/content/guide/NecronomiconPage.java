package com.shinoow.abyssalcraft.content.guide;

import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Locale;

/**
 * A page of the Necronomicon.
 *
 * @param title    the translation key of its title
 * @param text     the translation key of its text, or an empty string
 * @param subject  what the page shows, by its {@link Kind}
 * @param research the research that the page needs, or {@code null}
 * @param book     the first of the five books that has the page, from 0 to 4
 * @param notes    who wrote in its margin, in this order
 */
public record NecronomiconPage(ResourceLocation id, Category category, Kind kind, String title, String text,
                               String subject, ResourceLocation research, int book, List<Copyist> notes) {

    /** The chapters, in the order of the book. */
    public enum Category {
        INFORMATION("abyssalcraft:scriptures_of_omniscience"),
        RECIPE("minecraft:crafting_table"),
        RITUAL("abyssalcraft:ritual_altar"),
        SPELL("abyssalcraft:basic_scroll"),
        PLACE_OF_POWER("abyssalcraft:monolith_pillar"),
        PROGRESSION("abyssalcraft:gatewaykey"),
        MATERIAL("abyssalcraft:abyssalnite_ingot"),
        STRUCTURE("abyssalcraft:chiseled_darkstone_brick");

        private final String icon;

        Category(String icon) {
            this.icon = icon;
        }

        /** The item that stands for the chapter. */
        public String icon() {
            return icon;
        }

        /** The name of the chapter in files and language keys. */
        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** What a page shows besides its text. */
    public enum Kind {
        /** Nothing. */
        TEXT,
        /** A texture; the subject is its file. */
        IMAGE,
        /** An item; the subject is its id. */
        ITEM,
        /** A crafting recipe; the subject is its id, which is also the one of its result. */
        RECIPE,
        /** A ritual; the subject is its name. */
        RITUAL,
        /** A spell; the subject is its name. */
        SPELL,
        /** A Place of Power; the subject is its name. */
        PLACE_OF_POWER
    }

    /** The entry of the books that shows the page. */
    public ResourceLocation entry() {
        return id.getPath().indexOf('/') < 0 ? ACRef.id(category.id() + "/" + id.getPath()) : id;
    }

    /** The translation key of what a copyist wrote in its margin. */
    public String note(Copyist copyist) {
        return "gui.abyssalcraft.necronomicon.note." + id.getPath() + "." + copyist.id();
    }

    public boolean isIn(int bookType) {
        return bookType >= book;
    }
}
