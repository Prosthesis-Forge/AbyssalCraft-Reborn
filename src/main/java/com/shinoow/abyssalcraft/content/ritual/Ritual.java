package com.shinoow.abyssalcraft.content.ritual;

import java.util.List;
import java.util.Locale;

import com.shinoow.abyssalcraft.core.recipe.Requirement;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * What a ritual needs and what it is about. The altar, the Necronomicon, JEI and the advancements all read this.
 *
 * @param book      the lowest book that can hold it, from 0 to 4
 * @param dimension the only dimension it works in, or {@code null} for all
 * @param sacrifice whether an animal has to die for it
 * @param middle    what lies on the altar
 * @param layout    what lies on the eight pedestals, as the books show it; at a real altar the places do not matter
 * @param result    the item it makes, or {@code null}
 * @param targets   the creatures or effects it is about
 * @param keepsData whether the result keeps what the item in the middle holds
 */
public record Ritual(String id, Kind kind, int book, ResourceKey<Level> dimension, int energy, boolean sacrifice,
                     Requirement middle, List<Requirement> layout, ResourceLocation result, List<ResourceLocation> targets,
                     boolean keepsData) {

    public static final int PEDESTALS = 8;

    /** What rituals do. Each kind has one action in {@link Rituals}. */
    public enum Kind {
        INFUSION,
        CREATION,
        TRANSFORMATION,
        PORTAL,
        SUMMON,
        RESPAWN_JZAHAR,
        BREEDING,
        DREAD_SPAWN,
        POTION_AOE,
        RESURRECTION,
        CLEANSING,
        CORRUPTION,
        INFESTING,
        CURING,
        PURGING,
        MASS_ENCHANTING,
        WEATHER,
        HOUSE;

        public String id() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public Ritual {
        if (layout.size() != PEDESTALS) throw new IllegalArgumentException("The ritual " + id + " does not name eight offerings");
    }

    /** Whether the books keep silent about the ritual. */
    public boolean isHidden() {
        return kind == Kind.HOUSE;
    }

    /** The offerings without the empty pedestals. */
    public List<Requirement> offerings() {
        return layout.stream().filter(offering -> !offering.isEmpty()).toList();
    }

    boolean fits(List<ItemStack> offered, ItemStack onAltar, int heldBook, ResourceKey<Level> place) {
        return heldBook >= book && (dimension == null || dimension.equals(place)) && middle.matches(onAltar)
            && Requirement.assign(offerings(), offered) != null;
    }
}
