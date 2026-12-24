package com.shinoow.abyssalcraft.content.knowledge.data;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.datagen.Tags;
import com.shinoow.abyssalcraft.core.knowledge.ResearchItemTags;

/** The research that reveals the name of each item. Items that appear in no row have a plain name from the start. */
public final class ResearchTags {

    private final Tags tags;
    private final List<String> items;
    private final Set<String> done = new HashSet<>();

    private ResearchTags(Tags tags) {
        this.tags = tags;
        this.items = BuiltInRegistries.ITEM.keySet().stream().filter(id -> id.getNamespace().equals(ModInfo.MOD_ID))
            .map(ResourceLocation::getPath).sorted().toList();
    }

    public static void write(Tags tags) {
        new ResearchTags(tags).write();
    }

    private void write() {
        reveals("coralium_plague", "coralium_antidote");
        reveals("dread_plague", "dread_antidote");
        reveals("ghoul", "ghoul_flesh");
        reveals("abyssal_zombie", "coralium_plagued_flesh*");
        reveals("depths_ghoul", "abyssal_ghoul_flesh", "dghead", "ohead", "phead", "whead");
        reveals("dreaded_ghoul", "dreaded_ghoul_flesh");
        reveals("omothol_ghoul", "omothol_ghoul_flesh");
        reveals("shadow_ghoul", "shadow_ghoul_flesh");
        reveals("shoggoth", "*_shoggoth_flesh");
        reveals("coralium_infused_swamp", "anti_*", "rotten_anti_flesh*");
        reveals("shadow_mobs", "shadow_fragment", "shadow_shard", "shadow_gem", "shard_of_oblivion");
        reveals("sacthoth", "soulreaper");
        reveals("dread_mob", "dread_fragment");
        reveals("elite_dread_mob", "dreaded_shard_of_abyssalnite");
        reveals("nether", "sequential_brewing_stand");
        reveals("darklands", "*staff_of_rending");
        reveals("dreadlands", "crystal_*", "*_crystal_cluster", "crystalbag_*", "crystallizer");
        reveals("darklands", "abyssalnite_*", "block_of_abyssalnite", "abyssal_abyssalnite_ore");
        reveals("abyssal_wasteland", "abyssal_*", "chiseled_abyssal_*", "cracked_abyssal_*", "fused_abyssal_sand",
            "coralium_stone*", "chiseled_coralium_*", "cracked_coralium_*", "coralium_cobblestone*", "*_coralium_ore",
            "coralium_plate", "coralium_longbow", "chunk_of_coralium", "refined_coralium_*", "plated_coralium_*",
            "block_of_refined_coralium", "depths_*", "dreadlands_infused_powerstone", "oblivion_deathbomb",
            "luminous_thistle", "wastelands_thorn", "transmutator", "spirit_tablet*", "ring_abyssal_wasteland",
            "skin_of_the_abyssal_wasteland");
        reveals("dreadlands", "dreadlands_*", "dreaded_abyssalnite_*", "dreadium_*", "block_of_dreadium", "dread_cloth", "dread_altar_*",
            "dreadkey", "dreadstone*", "chiseled_dreadstone_*", "cracked_dreadstone_*", "elysian_*", "chiseled_elysian_*",
            "cracked_elysian_*", "dreadwood_*", "sealing_key", "sealing_lock", "interdimensional_cage",
            "book_of_many_faces", "ring_dreadlands", "skin_of_the_dreadlands");
        reveals("omothol", "omothol_*", "ethaxium*", "chiseled_ethaxium_*", "cracked_ethaxium_*", "*dark_ethaxium_*",
            "block_of_ethaxium", "materializer", "coin", "token_of_jzahar", "essence_of_the_gatekeeper", "skin_of_omothol", "silver_key",
            "staff_of_the_gatekeeper", "ring_omothol", "abyssalnomicon");
    }

    /** The items whose id has one of the forms, except those of the rows above. A {@code *} stands for anything. */
    private void reveals(String research, String... forms) {
        for (String form : forms) {
            Pattern pattern = Pattern.compile(form.replace("*", ".*"));
            List<String> found = items.stream().filter(item -> pattern.matcher(item).matches()).toList();
            if (found.isEmpty()) throw new IllegalStateException("No item is called " + form);
            tags.item(ResearchItemTags.path(research), found.stream().filter(item -> !item.endsWith("_spawn_egg"))
                .filter(done::add).toArray(String[]::new));
        }
    }
}
