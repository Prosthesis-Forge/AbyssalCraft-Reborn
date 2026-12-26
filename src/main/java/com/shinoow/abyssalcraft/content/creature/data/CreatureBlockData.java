package com.shinoow.abyssalcraft.content.creature.data;

import com.shinoow.abyssalcraft.content.creature.behavior.Acid;
import com.shinoow.abyssalcraft.content.creature.block.TombstoneBlocks;
import com.shinoow.abyssalcraft.content.creature.ghoul.MeatGoal;
import com.shinoow.abyssalcraft.core.datagen.BlockLoot;
import com.shinoow.abyssalcraft.core.datagen.Tags;

import java.util.List;

/** The kinds of creatures, and the tags and drops of heads, tombstones and what shoggoths leave behind. */
public final class CreatureBlockData {

    private CreatureBlockData() {}

    public static void tags(Tags tags) {
        tags.pickaxe(0, TombstoneBlocks.BLOCKS.names());
        tags.block("minecraft:mineable/shovel", "shoggoth_ooze", "shoggoth_biomass");
        tags.entity("shadow_creatures", "shadowcreature", "shadowmonster", "shadowbeast", "shadow_ghoul", "shadowboss",
            "shadowboss_image");
        tags.entity("omothol_dwellers", "lesser_shoggoth", "shoggoth", "greater_shoggoth", "omothol_ghoul", "remnant",
            "jzaharminion", "jzahar");
        tags.entity("coralium_plague_carriers", "abyssalzombie", "coraliumsquid", "depths_ghoul", "dragonminion");
        tags.entity("dread_plague_carriers", "dreadling", "dreadspawn", "greaterdreadspawn", "lesserdreadbeast",
            "dreaded_ghoul", "dreadguard", "chagaroth", "chagarothfist", "chagarothspawn",
            "demon_chicken", "demon_cow", "demon_pig", "demon_sheep", "dreaded_abyssalnite_golem");
        tags.entity("rivals_of_jzahar", "#c:bosses", "dragonboss", "chagaroth", "jzahar", "shadowboss");
        tags.entity("minecraft:fall_damage_immune", "jzahar", "lesserdreadbeast", "dreadspawn", "greaterdreadspawn");
        tags.block(Acid.PROOF, "monolith_stone", "shoggoth_ooze", "shoggoth_biomass");
        tags.item(Acid.PROOF, "ethaxium_helmet", "ethaxium_chestplate", "ethaxium_leggings", "ethaxium_boots");
        tags.item(MeatGoal.MEALS, "minecraft:beef", "minecraft:cooked_beef", "minecraft:porkchop", "minecraft:cooked_porkchop",
            "minecraft:chicken", "minecraft:cooked_chicken", "minecraft:mutton", "minecraft:cooked_mutton", "minecraft:rabbit",
            "minecraft:cooked_rabbit", "minecraft:rotten_flesh", "generic_meat", "cooked_generic_meat", "beef_on_a_plate",
            "chicken_on_a_plate", "pork_on_a_plate", "anti_beef", "anti_chicken", "anti_pork", "coralium_plagued_flesh",
            "coralium_plagued_flesh_on_a_bone", "anti_plagued_flesh", "rotten_anti_flesh", "rotten_anti_flesh_on_a_bone",
            "ghoul_flesh", "abyssal_ghoul_flesh", "dreaded_ghoul_flesh", "omothol_ghoul_flesh", "shadow_ghoul_flesh", "anti_ghoul_flesh");
        counterparts(tags);
        prey(tags);
    }

    /** What the creatures of antimatter annihilate themselves with. */
    private static void counterparts(Tags tags) {
        tags.entity("counterparts/antiabyssalzombie", "abyssalzombie");
        tags.entity("counterparts/antizombie", "minecraft:zombie", "minecraft:husk", "minecraft:drowned", "minecraft:zombie_villager");
        tags.entity("counterparts/antighoul", "ghoul", "depths_ghoul", "dreaded_ghoul", "omothol_ghoul", "shadow_ghoul");
        tags.entity("counterparts/antiskeleton", "minecraft:skeleton");
        tags.entity("counterparts/antispider", "minecraft:spider", "minecraft:cave_spider");
        tags.entity("counterparts/anticreeper", "minecraft:creeper");
        tags.entity("counterparts/anticow", "minecraft:cow", "minecraft:mooshroom");
        tags.entity("counterparts/antipig", "minecraft:pig");
        tags.entity("counterparts/antichicken", "minecraft:chicken");
        tags.entity("counterparts/antibat", "minecraft:bat");
    }

    /** Whom the creatures attack besides players. */
    private static void prey(Tags tags) {
        tags.entity("prey/abyssalzombie", "#counterparts/antizombie");
        tags.entity("prey/depths_ghoul", "ghoul", "dreaded_ghoul");
        tags.entity("prey/dreaded_ghoul", "ghoul", "depths_ghoul");
        tags.entity("prey/abyssalnite_golem", "dreaded_abyssalnite_golem");
        tags.entity("prey/dreaded_abyssalnite_golem", "abyssalnite_golem");
        for (String creature : List.of("antiabyssalzombie", "antizombie", "antiskeleton", "antispider", "anticreeper")) {
            tags.entity("prey/" + creature, "#counterparts/" + creature);
        }
        tags.entity("prey/antighoul", "ghoul", "depths_ghoul", "dreaded_ghoul");
        tags.entity("prey/antiplayer", "minecraft:bat", "minecraft:witch");
        tags.entity("prey/lesser_shoggoth", "minecraft:zombie", "minecraft:husk", "minecraft:drowned", "minecraft:skeleton");
        tags.entity("prey/shoggoth", "#prey/lesser_shoggoth");
        tags.entity("prey/greater_shoggoth", "#prey/lesser_shoggoth");
    }

    public static void loot(BlockLoot loot) {
        loot.nothing("shoggoth_ooze");
        loot.nothing("shoggoth_biomass");
    }
}
