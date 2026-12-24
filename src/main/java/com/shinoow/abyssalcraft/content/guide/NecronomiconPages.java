package com.shinoow.abyssalcraft.content.guide;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import com.google.gson.Gson;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import com.shinoow.abyssalcraft.content.energy.place.EnergyStructures;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPage.Category;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPage.Kind;
import com.shinoow.abyssalcraft.content.ritual.behavior.RitualManifestCatalog;
import com.shinoow.abyssalcraft.content.spell.SpellManifestCatalog;
import com.shinoow.abyssalcraft.core.energy.place.IPlaceOfPower;
import com.shinoow.abyssalcraft.core.ritual.RitualManifest;
import com.shinoow.abyssalcraft.platform.ACRef;

/** The pages of the Necronomicon: the written ones, and one for each ritual, spell and Place of Power. */
public final class NecronomiconPages {

    private static final String WRITTEN_PAGES = "/assets/abyssalcraft/necronomicon/pages.json";
    private static final String KEYS = "gui.abyssalcraft.necronomicon.";
    /** Read on first use, because the titles of rituals come from registered items and creatures. */
    private static Map<ResourceLocation, NecronomiconPage> pages;

    private NecronomiconPages() {}

    /** Every page, in the order of the book. */
    public static synchronized Collection<NecronomiconPage> all() {
        if (pages == null) {
            Map<ResourceLocation, NecronomiconPage> read = new LinkedHashMap<>();
            for (NecronomiconPage page : read()) {
                if (read.put(page.id(), page) != null) throw new IllegalStateException("Two pages are called " + page.id());
            }
            pages = Collections.unmodifiableMap(read);
        }
        return pages.values();
    }

    public static Optional<NecronomiconPage> find(ResourceLocation id) {
        all();
        return Optional.ofNullable(pages.get(id));
    }

    private static List<NecronomiconPage> read() {
        List<NecronomiconPage> pages = new ArrayList<>();
        for (Written page : written()) pages.add(page.toPage());
        for (RitualManifest ritual : RitualManifestCatalog.entries()) {
            pages.add(entry(Category.RITUAL, Kind.RITUAL, ritual.id(), title(ritual), ritual.research(), ritual.bookType()));
        }
        SpellManifestCatalog.entries().forEach(spell -> pages.add(entry(Category.SPELL, Kind.SPELL, spell.id(),
            "ac.spell." + spell.id(), spell.research(), spell.bookType())));
        for (IPlaceOfPower place : EnergyStructures.ALL) {
            pages.add(entry(Category.PLACE_OF_POWER, Kind.PLACE_OF_POWER, place.getIdentifier(), title(place),
                place.getResearchId(), place.getBookType()));
        }
        return pages;
    }

    private static NecronomiconPage entry(Category category, Kind kind, String name, String title,
                                          ResourceLocation research, int book) {
        String path = kind.name().toLowerCase(Locale.ROOT) + "/" + name.toLowerCase(Locale.ROOT);
        return new NecronomiconPage(ACRef.id(path), category, kind, title, "", name, research, book);
    }

    /** The title of a ritual: what it makes or summons, or a text of its own. */
    public static String title(RitualManifest ritual) {
        ResourceLocation result = ritual.result();
        if (result != null) return BuiltInRegistries.ITEM.get(result).getDescriptionId();
        return KEYS + "ritual." + ritual.id() + ".title";
    }

    public static String title(IPlaceOfPower place) {
        return KEYS + "place_of_power." + place.getIdentifier() + ".title";
    }

    private static Written[] written() {
        try (InputStreamReader reader = new InputStreamReader(
                Objects.requireNonNull(NecronomiconPages.class.getResourceAsStream(WRITTEN_PAGES)), StandardCharsets.UTF_8)) {
            return new Gson().fromJson(reader, Written[].class);
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot read " + WRITTEN_PAGES, exception);
        }
    }

    /** A page of {@code pages.json}. At most one of the last three is given. */
    private record Written(String id, String category, int book, String text, String research,
                           String image, String item, String recipe) {

        NecronomiconPage toPage() {
            Kind kind = image != null ? Kind.IMAGE : item != null ? Kind.ITEM : recipe != null ? Kind.RECIPE : Kind.TEXT;
            String subject = switch (kind) {
                case IMAGE -> image;
                case ITEM -> item;
                case RECIPE -> recipe;
                default -> "";
            };
            return new NecronomiconPage(ACRef.id(id), Category.valueOf(category.toUpperCase(Locale.ROOT)), kind,
                KEYS + "entry." + id + ".title", text, subject.isEmpty() || subject.indexOf(':') >= 0 ? subject
                    : ACRef.id(subject).toString(), research == null ? null : ACRef.id(research), book);
        }
    }
}
