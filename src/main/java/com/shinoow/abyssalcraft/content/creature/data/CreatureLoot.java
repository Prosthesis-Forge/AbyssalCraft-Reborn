package com.shinoow.abyssalcraft.content.creature.data;

import com.google.gson.JsonObject;
import com.shinoow.abyssalcraft.content.creature.ghoul.DepthsGhoul;
import com.shinoow.abyssalcraft.core.datagen.Loot;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/** What the creatures drop. */
public final class CreatureLoot {

    /** The chance of a rare drop, and what each level of Looting adds to it. */
    private static final float RARE = 0.025F;
    private static final float RARE_PER_LEVEL = 0.01F;

    private final Datagen.Sink sink;

    private CreatureLoot(Datagen.Sink sink) {
        this.sink = sink;
    }

    public static void write(Datagen.Sink sink) {
        CreatureLoot loot = new CreatureLoot(sink);
        loot.bosses();
        loot.wasteland();
        loot.antimatter();
        loot.dreadlands();
        loot.omothol();
        loot.shadows();
        loot.animals();
        loot.ghouls();
        loot.shoggoths();
    }

    private void bosses() {
        drops("dragonboss", exactly("chunk_of_coralium", 5), exactly("refined_coralium_ingot", 5),
            exactly("coralium_plagued_flesh", 5), one("eye_of_the_abyss"), one("greater_scroll"));
        drops("chagaroth", exactly("dread_fragment", 20), exactly("dreaded_shard_of_abyssalnite", 5),
            exactly("dreadium_ingot", 5), one("dreadkey"), one("greater_scroll"));
        drops("jzahar", Loot.when(one("essence_of_the_gatekeeper"), Loot.killedByPlayer()), one("greater_scroll"));
        drops("shadowboss", exactly("shadow_fragment", 20), exactly("shadow_shard", 10), exactly("shadow_gem", 5),
            exactly("shard_of_oblivion", 5), one("soulreaper"), one("greater_scroll"));
    }

    private void wasteland() {
        drops("abyssalzombie", some("coralium_plagued_flesh", 0, 2),
            rare(Loot.pool(Loot.item("minecraft:bone"), someOf("coralium_gem", 0, 3))));
        drops("coraliumsquid", some("minecraft:ink_sac", 1, 3));
        drops("dragonminion", some("coralium_plagued_flesh", 0, 2));
        drops("gskeleton", Loot.pool(Loot.item("minecraft:bone", Loot.count(5, 7), Loot.looting(1, 5))),
            rare(one("cudgel")));
    }

    private void antimatter() {
        drops("antiabyssalzombie", some("anti_plagued_flesh", 0, 2));
        drops("antibat", some("minecraft:gunpowder", 0, 1));
        drops("antichicken", some("minecraft:feather", 0, 2), oneAndLooting("anti_chicken"));
        drops("anticow", some("minecraft:leather", 0, 2), some("anti_beef", 1, 3));
        drops("anticreeper", some("minecraft:gunpowder", 0, 2));
        drops("antighoul", some("anti_ghoul_flesh", 0, 2), some("rotten_anti_flesh_on_a_bone", 0, 1));
        drops("antipig", some("anti_pork", 1, 3));
        drops("antiplayer", some("rotten_anti_flesh", 1, 2), some("anti_bone", 0, 2));
        drops("antiskeleton", some("minecraft:arrow", 0, 2), some("anti_bone", 0, 2));
        drops("antispider", some("minecraft:string", 0, 2),
            Loot.when(some("anti_spider_eye", -1, 1), Loot.killedByPlayer()));
        drops("antizombie", some("rotten_anti_flesh", 0, 2));
    }

    private void dreadlands() {
        for (String creature : new String[] {"chagarothspawn", "dreadspawn", "dreadling"}) {
            drops(creature, some("dread_fragment", 0, 2));
        }
        for (String creature : new String[] {"dreadguard", "greaterdreadspawn", "lesserdreadbeast"}) {
            drops(creature, some("dreaded_shard_of_abyssalnite", 0, 2));
        }
        drops("chagarothfist", some("dread_fragment", 2, 4), some("dreaded_shard_of_abyssalnite", 0, 2),
            rare(one("dreadium_ingot")));
        drops("abyssalnite_golem", Loot.when(some("chunk_of_abyssalnite", 0, 2), Loot.killedByPlayer()));
        drops("dreaded_abyssalnite_golem", Loot.when(some("dreaded_chunk_of_abyssalnite", 0, 2), Loot.killedByPlayer()));
    }

    private void omothol() {
        drops("remnant", some("eldritch_scale", 0, 2));
        drops("jzaharminion", some("eldritch_scale", 0, 2), Loot.when(some("ethaxium_ingot", 0, 1),
            Loot.killedByPlayer(), Datagen.chanceWithLooting(0.1F, 0.1F)));
    }

    private void shadows() {
        drops("shadowcreature", some("shadow_fragment", 1, 3));
        drops("shadowmonster", some("shadow_shard", 0, 2));
        drops("shadowbeast", some("shadow_gem", 0, 2));
        drops("shuboffspring", some("minecraft:stick", 1, 3), some("shadow_fragment", 1, 3), some("shadow_shard", 0, 2),
            rare(one("shadow_gem")));
    }

    private void animals() {
        for (String animal : new String[] {"chicken", "cow", "pig", "sheep"}) {
            drops("demon_" + animal, some("minecraft:rotten_flesh", 0, 2));
        }
        drops("evil_chicken", some("minecraft:feather", 0, 2), oneAndLooting("minecraft:chicken"));
        drops("evil_cow", some("minecraft:leather", 0, 2), some("minecraft:beef", 1, 3));
        drops("evil_pig", some("minecraft:porkchop", 1, 3));
        drops("evil_sheep", one("minecraft:white_wool"), some("minecraft:mutton", 1, 2));
    }

    private void ghouls() {
        drops("ghoul", some("ghoul_flesh", 0, 2));
        for (String kind : new String[] {"dreaded", "omothol", "shadow"}) {
            drops(kind + "_ghoul", some(kind + "_ghoul_flesh", 0, 2));
        }
        for (DepthsGhoul.Face face : DepthsGhoul.Face.values()) {
            drops(face.id, some("abyssal_ghoul_flesh", 0, 2), some("coralium_plagued_flesh_on_a_bone", 0, 1),
                rare(one(face.head)));
        }
    }

    private void shoggoths() {
        for (String kind : new String[] {"overworld", "abyssal", "dreaded", "omothol", "shadow"}) {
            drops(kind + "_shoggoth", some(kind + "_shoggoth_flesh", 0, 2));
        }
    }

    private void drops(String creature, JsonObject... pools) {
        sink.json(Datagen.Kind.LOOT_TABLE, "entities/" + creature, Loot.table("minecraft:entity", pools));
    }

    /** {@code min} to {@code max} of an item, and up to one more for each level of Looting. */
    private static JsonObject some(String item, int min, int max) {
        return Loot.pool(someOf(item, min, max));
    }

    private static JsonObject someOf(String item, int min, int max) {
        return Loot.item(item, Loot.count(min, max), Loot.looting(0, 1));
    }

    private static JsonObject oneAndLooting(String item) {
        return Loot.pool(Loot.item(item, Loot.looting(0, 1)));
    }

    private static JsonObject exactly(String item, int count) {
        return Loot.pool(Loot.item(item, Loot.count(count)));
    }

    private static JsonObject one(String item) {
        return Loot.pool(Loot.item(item));
    }

    private static JsonObject rare(JsonObject pool) {
        return Loot.when(pool, Loot.killedByPlayer(), Datagen.chanceWithLooting(RARE, RARE_PER_LEVEL));
    }
}
