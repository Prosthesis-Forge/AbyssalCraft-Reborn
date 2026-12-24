package com.shinoow.abyssalcraft.core.ritual;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Finds the ritual that fits the offerings, the book and the dimension. */
public final class RitualRegistry {

    private static final RitualRegistry INSTANCE = new RitualRegistry();

    private final Map<String, Ritual> rituals = new LinkedHashMap<>();

    private RitualRegistry() {}

    public static RitualRegistry instance() {
        return INSTANCE;
    }

    public boolean register(Ritual ritual) {
        return rituals.putIfAbsent(ritual.name(), ritual) == null;
    }

    public List<Ritual> getRituals() {
        return Collections.unmodifiableList(new ArrayList<>(rituals.values()));
    }

    public Ritual getRitualById(String id) {
        return rituals.get(id);
    }

    /**
     * The first registered ritual whose offerings match {@code provided} and whose book-tier / dimension gate
     * is satisfied, or {@code null}. {@code dimension} is the current dimension (matched against a ritual's
     * nullable dimension key); {@code bookTier} is the Necronomicon tier the player holds.
     */
    public Ritual find(List<ItemStack> provided, ItemStack center, int bookTier, ResourceKey<Level> dimension) {
        for (Ritual ritual : rituals.values()) {
            if (bookTier >= ritual.bookType()
                    && (ritual.dimension() == null || ritual.dimension().equals(dimension))
                    && ritual.matchesCenter(center)
                    && ritual.matches(provided)) {
                return ritual;
            }
        }
        return null;
    }
}
