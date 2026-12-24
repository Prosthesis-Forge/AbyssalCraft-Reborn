package com.shinoow.abyssalcraft.core.knowledge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import com.shinoow.abyssalcraft.core.knowledge.Research.Deed;
import com.shinoow.abyssalcraft.platform.ACRef;

import net.minecraft.resources.ResourceLocation;

/** The table of all research. Names without a namespace belong to the mod. */
public final class Researches {

    private static final String[] DEMON_ANIMALS = {"demon_chicken", "demon_cow", "demon_pig", "demon_sheep"};

    private static final Map<ResourceLocation, Research> BY_ID = new LinkedHashMap<>();
    public static final List<Research> ALL;

    static {
        add("darklands", Deed.VISIT_BIOME, "darklands", "darklands_forest", "darklands_hills", "darklands_mountains",
            "darklands_plains");
        add("coralium_infused_swamp", Deed.VISIT_BIOME, "coralium_infested_swamp");
        add("coralium_biomes", Deed.VISIT_BIOME, "abyssal_desert", "abyssal_plateau", "abyssal_swamp", "abyssal_wastelands",
            "coralium_infested_swamp", "coralium_lake");
        add("abyssal_wasteland", Deed.VISIT_DIMENSION, "abyssal_wasteland");
        add("dreadlands", Deed.VISIT_DIMENSION, "dreadlands");
        add("omothol", Deed.VISIT_DIMENSION, "omothol");
        add("dark_realm", Deed.VISIT_DIMENSION, "dark_realm");
        add("nether", Deed.VISIT_DIMENSION, "minecraft:the_nether");
        add("abyssal_zombie", Deed.DEFEAT, "abyssalzombie");
        add("ghoul", Deed.DEFEAT, "ghoul");
        add("depths_ghoul", Deed.DEFEAT, "depths_ghoul");
        add("dreaded_ghoul", Deed.DEFEAT, "dreaded_ghoul");
        add("omothol_ghoul", Deed.DEFEAT, "omothol_ghoul");
        add("shadow_ghoul", Deed.DEFEAT, "shadow_ghoul");
        add("sacthoth", Deed.DEFEAT, "shadowboss");
        add("shadow_mobs", Deed.DEFEAT, "shadowcreature", "shadowmonster", "shadowbeast");
        add("shadow_creature", Deed.DEFEAT, "shadowcreature");
        add("shadow_monster", Deed.DEFEAT, "shadowmonster");
        add("shadow_beast", Deed.DEFEAT, "shadowbeast");
        add("skeleton_goliath", Deed.DEFEAT, "gskeleton");
        add("spectral_dragon", Deed.DEFEAT, "dragonminion");
        add("coralium_infested_squid", Deed.DEFEAT, "coraliumsquid");
        add("anti_mob", Deed.DEFEAT, "antiabyssalzombie", "antibat", "antichicken", "anticow", "anticreeper", "antighoul", "antipig",
            "antiplayer", "antiskeleton", "antispider", "antizombie");
        add("evil_animal", Deed.DEFEAT, "evil_chicken", "evil_cow", "evil_pig", "evil_sheep");
        add("demon_animal", Deed.DEFEAT, DEMON_ANIMALS);
        add("shoggoth", Deed.DEFEAT, "greater_shoggoth", "lesser_shoggoth", "shoggoth");
        add("shub_offspring", Deed.DEFEAT, "shuboffspring");
        add("dreadling", Deed.DEFEAT, "dreadling");
        add("dread_spawn", Deed.DEFEAT, "dreadspawn", "greaterdreadspawn", "lesserdreadbeast");
        add("dreadguard", Deed.DEFEAT, "dreadguard");
        add("elite_dread_mob", Deed.DEFEAT, "dreadguard", "greaterdreadspawn", "lesserdreadbeast");
        add("spawn_of_chagaroth", Deed.DEFEAT, "chagarothspawn");
        add("fist_of_chagaroth", Deed.DEFEAT, "chagarothfist");
        add("dread_mob", Deed.DEFEAT, Stream.concat(
            Stream.of("chagaroth", "chagarothfist", "chagarothspawn"), Stream.concat(Stream.of(DEMON_ANIMALS),
            Stream.of("dreaded_ghoul", "dreadguard", "dreadling", "dreadspawn", "greaterdreadspawn", "lesserdreadbeast")))
            .toArray(String[]::new));
        add("minion_of_the_gatekeeper", Deed.DEFEAT, "jzaharminion");
        add("kill_all_bosses", Deed.DEFEAT_ALL, "dragonboss", "chagaroth", "jzahar", "shadowboss");
        add("coralium_plague", Deed.CATCH_PLAGUE, "coralium_plague");
        add("dread_plague", Deed.CATCH_PLAGUE, "dread_plague");
        add("abyssal_wasteland_necro", Deed.OPEN_BOOK, "abyssal_wasteland_necronomicon");
        add("dreadlands_necro", Deed.OPEN_BOOK, "dreadlands_necronomicon");
        add("omothol_necro", Deed.OPEN_BOOK, "omothol_necronomicon");
        add("abyssalnomicon", Deed.OPEN_BOOK, "abyssalnomicon");
        ALL = Collections.unmodifiableList(new ArrayList<>(BY_ID.values()));
    }

    private Researches() {}

    /** The research of this id, or null. The id may be null. */
    public static Research get(ResourceLocation id) {
        return BY_ID.get(id);
    }

    private static void add(String id, Deed deed, String... targets) {
        ResourceLocation key = ACRef.id(id);
        Research research = new Research(key, deed, Stream.of(targets)
            .map(target -> target.indexOf(':') < 0 ? ACRef.id(target) : ACRef.parse(target)).toList());
        if (BY_ID.put(key, research) != null) throw new IllegalStateException("Two researches are called " + id);
    }
}
