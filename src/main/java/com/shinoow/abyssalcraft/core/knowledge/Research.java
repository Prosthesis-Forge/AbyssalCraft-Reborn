package com.shinoow.abyssalcraft.core.knowledge;

import java.util.List;
import java.util.Locale;

import com.shinoow.abyssalcraft.platform.ACRef;

import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;

/**
 * Something that a player finds out by a deed. The Necronomicon keeps the pages about it closed until then, and the game
 * hides the names that belong to it.
 *
 * @param targets the ids of the biomes, dimensions, creatures, plagues or books that the deed is about
 */
public record Research(ResourceLocation id, Deed deed, List<ResourceLocation> targets) {

    private static final String CONDITION = "gui.abyssalcraft.necronomicon.patchouli.research.condition.";
    private static final List<ResourceLocation> BOOKS = List.of(ACRef.id("necronomicon"), ACRef.id("abyssal_wasteland_necronomicon"),
        ACRef.id("dreadlands_necronomicon"), ACRef.id("omothol_necronomicon"), ACRef.id("abyssalnomicon"));

    /** The chapters that the Necronomicon has for research, and the item that stands for each. */
    public enum Category {
        BIOME("minecraft:grass_block"),
        DIMENSION("minecraft:ender_eye"),
        ENTITY("minecraft:rotten_flesh"),
        MISC("minecraft:experience_bottle"),
        BOOK("abyssalcraft:necronomicon");

        private final String icon;

        Category(String icon) {
            this.icon = icon;
        }

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }

        public String icon() {
            return icon;
        }
    }

    /** What completes a research. One of the targets is enough, except for {@link #DEFEAT_ALL}. */
    public enum Deed {
        VISIT_BIOME(Category.BIOME, KnowledgeTopic.BIOME, "biome", "visit_biome", "visit_any_biome"),
        VISIT_DIMENSION(Category.DIMENSION, KnowledgeTopic.DIMENSION, "dimension", "visit_dimension", "visit_dimension"),
        DEFEAT(Category.ENTITY, KnowledgeTopic.ENTITY, "entity", "defeat_entity", "defeat_any_entity"),
        /** Nothing but the deeds themselves completes such a research, no writing and no command. */
        DEFEAT_ALL(Category.ENTITY, KnowledgeTopic.ENTITY, "entity", "defeat_all_entities", "defeat_all_entities"),
        CATCH_PLAGUE(Category.MISC, KnowledgeTopic.MISC, "effect", "experience", "experience"),
        OPEN_BOOK(Category.BOOK, null, "item", "open_book", "open_book");

        private final Category category;
        private final KnowledgeTopic topic;
        private final String names;
        private final String one;
        private final String several;

        Deed(Category category, KnowledgeTopic topic, String names, String one, String several) {
            this.category = category;
            this.topic = topic;
            this.names = names;
            this.one = one;
            this.several = several;
        }
    }

    /** Whether a player with this knowledge has done the deed. {@code bookType} is the book they are reading, or -1. */
    public boolean isDone(NecroData data, int bookType) {
        return switch (deed) {
            case OPEN_BOOK -> bookType >= BOOKS.indexOf(targets.get(0));
            case DEFEAT_ALL -> targets.stream().allMatch(target -> data.knows(deed.topic, target.toString()));
            default -> targets.stream().anyMatch(target -> data.knows(deed.topic, target.toString()));
        };
    }

    public boolean mustBeEarned() {
        return deed == Deed.DEFEAT_ALL;
    }

    public Category category() {
        return deed.category;
    }

    /** The translation key of its name. */
    public String nameKey() {
        return "ac.research." + id.getPath();
    }

    /** The translation key of the sentence that tells what to do. It takes the {@link #targetNames}. */
    public String deedKey() {
        return CONDITION + (targets.size() == 1 ? deed.one : deed.several);
    }

    /** The translation keys of the names of the targets. */
    public List<String> targetNames() {
        return targets.stream().map(target -> Util.makeDescriptionId(deed.names, target)).toList();
    }
}
