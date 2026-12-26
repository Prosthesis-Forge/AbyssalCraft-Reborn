package com.shinoow.abyssalcraft.dev.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.shinoow.abyssalcraft.content.guide.NecronomiconBook;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPage;
import com.shinoow.abyssalcraft.content.guide.NecronomiconPages;
import com.shinoow.abyssalcraft.content.spell.Spells;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.knowledge.Research;
import com.shinoow.abyssalcraft.core.knowledge.Researches;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;
import net.minecraft.core.registries.BuiltInRegistries;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Checks that every language has the same texts, that no name or page lacks one, and that no name is left over. */
final class LanguageCheck {

    private static final Pattern PLACEHOLDER = Pattern.compile("%(?:\\d+\\$)?[-#+ 0,(<]*\\d*(?:\\.\\d+)?[a-zA-Z%]");

    /** The texts that must be the name of something. */
    private static final Pattern NAME = Pattern.compile("(item|block|entity|effect|biome|dimension)\\.abyssalcraft\\.[^.]+");

    private final List<String> languages = languages();
    private final JsonObject reference = ResourceFiles.assetJson("lang/en_us.json");
    private final Problems problems = new Problems();
    private final Set<String> names = new HashSet<>();

    private LanguageCheck() {}

    static void run(ResourceFiles files) {
        LanguageCheck check = new LanguageCheck();
        check.languages.forEach(check::language);
        check.names(files);
        check.pages();
        check.titles();
        files.all(Datagen.Kind.ADVANCEMENT).values().forEach(check::translations);
        check.problems.finish("The language check");
    }

    private static List<String> languages() {
        try (Stream<Path> files = Files.list(ResourceFiles.asset("lang"))) {
            return files.map(file -> file.getFileName().toString()).sorted().toList();
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    private void language(String name) {
        JsonObject texts = ResourceFiles.assetJson("lang/" + name);
        for (String key : reference.keySet()) {
            if (!texts.has(key)) {
                problems.require(false, name + " lacks " + key);
                continue;
            }
            String text = texts.get(key).getAsString();
            problems.require(!text.isBlank() && text.indexOf('\uFFFD') < 0, name + " has a broken text for " + key);
            problems.require(placeholders(text).equals(placeholders(reference.get(key).getAsString())),
                name + " has other placeholders in " + key);
        }
        for (String key : texts.keySet()) problems.require(reference.has(key), name + " has the unknown key " + key);
    }

    /** The placeholders in their order. Those with a number may stand anywhere. */
    private static List<String> placeholders(String text) {
        return PLACEHOLDER.matcher(text).results().map(MatchResult::group)
            .sorted(Comparator.comparing(placeholder -> placeholder.contains("$") ? placeholder : "")).toList();
    }

    private void names(ResourceFiles files) {
        BuiltInRegistries.BLOCK.entrySet().forEach(entry ->
            name(ACRef.of(entry.getKey()).getNamespace(), entry.getValue().getDescriptionId()));
        BuiltInRegistries.ITEM.entrySet().forEach(entry ->
            name(ACRef.of(entry.getKey()).getNamespace(), entry.getValue().getDescriptionId()));
        BuiltInRegistries.ENTITY_TYPE.entrySet().forEach(entry ->
            name(ACRef.of(entry.getKey()).getNamespace(), entry.getValue().getDescriptionId()));
        BuiltInRegistries.MOB_EFFECT.entrySet().forEach(entry ->
            name(ACRef.of(entry.getKey()).getNamespace(), entry.getValue().getDescriptionId()));
        Spells.ALL.forEach(spell -> text(spell.translationKey()));
        for (String potion : List.of("cplague", "dplague", "antimatter")) {
            for (String item : List.of("potion", "splash_potion", "lingering_potion", "tipped_arrow")) {
                name(ModInfo.MOD_ID, "item.minecraft." + item + ".effect." + potion);
            }
        }
        files.data("worldgen/biome").keySet().forEach(biome -> name(ModInfo.MOD_ID, "biome.abyssalcraft." + biome));
        files.data("dimension").keySet().forEach(world -> name(ModInfo.MOD_ID, "dimension.abyssalcraft." + world));
        files.data("damage_type").values().forEach(type -> {
            String death = "death.attack." + type.get("message_id").getAsString();
            text(death);
            text(death + ".player");
        });
        for (String key : reference.keySet()) {
            if (NAME.matcher(key).matches()) problems.require(names.contains(key), "Nothing is called " + key);
        }
    }

    private void name(String namespace, String key) {
        if (!namespace.equals(ModInfo.MOD_ID)) return;
        names.add(key);
        text(key);
    }

    private void pages() {
        for (NecronomiconPage page : NecronomiconPages.all()) {
            text(page.title());
            if (!page.text().isEmpty()) text(page.text());
            page.notes().forEach(copyist -> text(page.note(copyist)));
        }
    }

    /** Readers find an entry by its title, so no two entries of a book may share one. */
    private void titles() {
        for (String language : languages) {
            JsonObject texts = ResourceFiles.assetJson("lang/" + language);
            for (NecronomiconBook book : NecronomiconBook.values()) {
                Map<String, String> byTitle = new HashMap<>();
                Stream.concat(NecronomiconPages.all().stream().filter(book::has).map(NecronomiconPage::title),
                    Researches.ALL.stream().map(Research::nameKey)).filter(texts::has).forEach(key -> {
                        String other = byTitle.put(texts.get(key).getAsString(), key);
                        problems.require(other == null, other + " and " + key + " in " + book.id() + " read the same in " + language);
                    });
            }
        }
    }

    /** The texts that an advancement shows. */
    private void translations(JsonElement json) {
        if (json.isJsonArray()) {
            json.getAsJsonArray().forEach(this::translations);
        } else if (json.isJsonObject()) {
            json.getAsJsonObject().entrySet().forEach(entry -> {
                if (entry.getKey().equals("translate")) text(entry.getValue().getAsString());
                else translations(entry.getValue());
            });
        }
    }

    private void text(String key) {
        problems.require(reference.has(key) || key.contains(".minecraft."), "No text for " + key);
    }
}
