package com.shinoow.abyssalcraft.content.data;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.shinoow.abyssalcraft.core.datagen.Advancements;
import com.shinoow.abyssalcraft.core.datagen.Json;
import com.shinoow.abyssalcraft.core.knowledge.Milestones;
import com.shinoow.abyssalcraft.core.ritual.RitualManifest;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;
import com.shinoow.abyssalcraft.platform.player.ProgressTrigger;

/** The progress tree of docs/progression.md. Its texts are named after the ids. */
final class ProgressTree {

    private static final String TEXT = "advancements.abyssalcraft.";
    private static final String DESCRIPTION = TEXT + "description.";

    /** These are announced to everyone. */
    private static final Set<String> CHALLENGES = Set.of("ethaxium", "abyssalnomicon", "ritual_altar",
        "enter_abyssal_wasteland", "kill_asorah", "enter_dreadlands", "kill_chagaroth", "enter_omothol", "kill_jzahar",
        "kill_sacthoth");

    private final Datagen.Sink sink;

    private ProgressTree(Datagen.Sink sink) {
        this.sink = sink;
    }

    static void write(Datagen.Sink sink) {
        ProgressTree tree = new ProgressTree(sink);
        tree.materials();
        tree.booksAndRituals();
        tree.dimensionsAndBosses();
        tree.keysMachinesAndHeads();
    }

    private void materials() {
        step("root", null, "necronomicon", obtain("item", "necronomicon")).background("textures/block/darkstone.png")
            .having("necronomicon").write(sink, "root");
        block("mine_abyssalnite", "root", "abyssalnite_ore");
        having("mine_coralium", "mine_abyssalnite", obtain("item", "coralium_gem"), Stream.concat(Stream.of("coralium_gem"),
            IntStream.rangeClosed(2, 9).mapToObj(size -> "coralium_gem_cluster_" + size)).toArray(String[]::new));
        item("shadow_gems", "mine_coralium", "shadow_gem");
        having("mine_abyssal_coralium", "shadow_gems", obtain("block", "abyssal_coralium_ore"),
            "abyssal_coralium_ore", "pearlescent_coralium_ore", "liquified_coralium_ore", "coralium_pearl");
        having("mine_abyssal_ores", "mine_abyssal_coralium", text("obtain_ore", "dimension.abyssalcraft.abyssal_wasteland"),
            "abyssal_diamond_ore", "abyssal_gold_ore", "abyssal_iron_ore", "abyssal_copper_ore", "abyssal_tin_ore",
            "abyssal_nitre_ore", "abyssal_abyssalnite_ore");
        having("mine_dreadlands_ores", "mine_abyssal_ores", text("obtain_ore", "dimension.abyssalcraft.dreadlands"),
            "dreaded_abyssalnite_ore", "dreadlands_abyssalnite_ore");
        item("dreadium", "mine_dreadlands_ores", "dreadium_ingot");
        item("ethaxium", "dreadium", "ethaxium_ingot");
    }

    private void booksAndRituals() {
        item("necronomicon_abyssal_wasteland", "root", "abyssal_wasteland_necronomicon");
        item("necronomicon_dreadlands", "necronomicon_abyssal_wasteland", "dreadlands_necronomicon");
        item("necronomicon_omothol", "necronomicon_dreadlands", "omothol_necronomicon");
        item("abyssalnomicon", "necronomicon_omothol", "abyssalnomicon");
        event("ritual_altar", "root", "ritual_altar", text("build_altar"), Milestones.ALTAR_BUILT, null, null);
        ritual("ritual_summon", "ritual_altar", "oblivion_catalyst", RitualManifest.Kind.SUMMON);
        ritual("ritual_create", "ritual_altar", "life_crystal", RitualManifest.Kind.CREATION);
        ritual("ritual_breed", "ritual_altar", "minecraft:wheat", RitualManifest.Kind.BREEDING);
        summon("shoggoth_infestation", "ritual_breed", "overworld_shoggoth_flesh", text("shoggoth_infestation"), "lesser_shoggoth");
        ritual("ritual_potion_aoe", "ritual_altar", "minecraft:splash_potion", RitualManifest.Kind.POTION_AOE);
        ritual("ritual_infusion", "ritual_altar", "transmutation_gem", RitualManifest.Kind.INFUSION);
    }

    private void dimensionsAndBosses() {
        enter("enter_abyssal_wasteland", "root", "abyssal_stone", ACDimensions.ABYSSAL_WASTELAND);
        kill("kill_dragon_minion", "enter_abyssal_wasteland", "coralium_plagued_flesh", "dragonminion");
        summon("summon_asorah", "enter_abyssal_wasteland", "eye_of_the_abyss", text("summon", creature("dragonboss")), "dragonboss");
        kill("kill_asorah", "summon_asorah", "eye_of_the_abyss", "dragonboss");
        enter("enter_dreadlands", "kill_asorah", "dreadstone", ACDimensions.DREADLANDS);
        kill("kill_dreadguard", "enter_dreadlands", "dread_fragment", "dreadguard");
        event("enter_chagaroth_lair", "enter_dreadlands", "sealing_key", text("open_lair", creature("chagaroth")),
            Milestones.LAIR_OPENED, null, null);
        kill("kill_chagaroth", "enter_chagaroth_lair", "dreadkey", "chagaroth");
        enter("enter_omothol", "kill_chagaroth", "omothol_stone", ACDimensions.OMOTHOL);
        enter("enter_dark_realm", "enter_omothol", "darkstone", ACDimensions.DARK_REALM);
        kill("kill_gatekeeper_minion", "enter_omothol", "eldritch_scale", "jzaharminion");
        event("locate_jzahar", "enter_omothol", "jzahar_statue", text("awaken", creature("jzahar")),
            Milestones.BOSS_AWAKENED, "boss", Datagen.id("jzahar"));
        kill("kill_jzahar", "locate_jzahar", "essence_of_the_gatekeeper", "jzahar");
        kill("kill_sacthoth", "ritual_summon", "soulreaper", "shadowboss");
    }

    private void keysMachinesAndHeads() {
        item("gateway_key", "root", "gatewaykey");
        block("infused_powerstone", "gateway_key", "dreadlands_infused_powerstone");
        item("dreadlands_gateway_key", "gateway_key", "gatewaykeydl");
        item("omothol_gateway_key", "dreadlands_gateway_key", "gatewaykeyjzh");
        block("transmutator", "root", "transmutator");
        block("crystallizer", "transmutator", "crystallizer");
        block("materializer", "crystallizer", "materializer");
        having("crystal_bag", "materializer", text("obtain_crystal_bag"),
            "crystalbag_small", "crystalbag_medium", "crystalbag_large", "crystalbag_huge");
        block("engraver", "root", "engraver");
        kill("kill_depths_ghoul", "root", "coralium_plagued_flesh_on_a_bone", "depths_ghoul");
        block("depths_ghoul_head", "kill_depths_ghoul", "dghead");
        block("pete_head", "depths_ghoul_head", "phead");
        block("wilson_head", "pete_head", "whead");
        block("orange_head", "wilson_head", "ohead");
    }

    private void item(String id, String parent, String item) {
        having(id, parent, obtain("item", item), item);
    }

    private void block(String id, String parent, String block) {
        having(id, parent, obtain("block", block), block);
    }

    /** The first of the items is the icon. */
    private void having(String id, String parent, JsonObject description, String... items) {
        step(id, parent, items[0], description).having(items).write(sink, id);
    }

    private void kill(String id, String parent, String icon, String creature) {
        step(id, parent, icon, text("kill", creature(creature)))
            .when("minecraft:player_killed_entity", entity(creature)).write(sink, id);
    }

    private void summon(String id, String parent, String icon, JsonObject description, String creature) {
        step(id, parent, icon, description).when("minecraft:summoned_entity", entity(creature)).write(sink, id);
    }

    private void enter(String id, String parent, String icon, ResourceKey<Level> dimension) {
        String place = dimension.location().toString();
        step(id, parent, icon, text("enter", dimension.location().toLanguageKey("dimension")))
            .when("minecraft:changed_dimension", Json.object("to", place)).write(sink, id);
    }

    private void ritual(String id, String parent, String icon, RitualManifest.Kind kind) {
        event(id, parent, icon, text(id), Milestones.RITUAL_PERFORMED, "kind", kind.id());
    }

    private void event(String id, String parent, String icon, JsonObject description, ProgressTrigger trigger,
                       String detail, String value) {
        JsonObject conditions = detail == null ? new JsonObject() : Json.object("event", Json.object(detail, value));
        step(id, parent, icon, description).when(trigger.id().toString(), conditions).write(sink, id);
    }

    private static Advancements step(String id, String parent, String icon, JsonObject description) {
        Advancements advancement = new Advancements(icon, TEXT + id, "").description(description);
        if (parent != null) advancement.parent(parent);
        return CHALLENGES.contains(id) ? advancement.challenge() : advancement.personal();
    }

    private static JsonObject obtain(String kind, String item) {
        return text("obtain", kind + ".abyssalcraft." + item);
    }

    private static String creature(String id) {
        return "entity.abyssalcraft." + id;
    }

    private static JsonObject entity(String creature) {
        return Json.object("entity", Json.object("type", Datagen.id(creature)));
    }

    /** The description of that name, with the names of things in it. */
    private static JsonObject text(String name, String... things) {
        JsonObject text = Advancements.translated(DESCRIPTION + name);
        if (things.length > 0) {
            JsonArray with = new JsonArray();
            for (String thing : things) with.add(Advancements.translated(thing));
            text.add("with", with);
        }
        return text;
    }
}
