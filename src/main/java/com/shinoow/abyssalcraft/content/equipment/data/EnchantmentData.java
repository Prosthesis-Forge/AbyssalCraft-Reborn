package com.shinoow.abyssalcraft.content.equipment.data;

import java.util.List;

import com.google.gson.JsonObject;

import com.shinoow.abyssalcraft.content.equipment.enchant.ACEnchantments;
import com.shinoow.abyssalcraft.content.equipment.enchant.ACEnchantments.Definition;
import com.shinoow.abyssalcraft.core.datagen.Json;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/** The enchantments, on versions that read them from files. */
public final class EnchantmentData {

    private EnchantmentData() {}

    public static void write(Datagen.Sink sink) {
        if (!Datagen.HAS_ENCHANTMENT_FILES) return;
        for (Definition enchantment : ACEnchantments.ALL) sink.json(Datagen.Kind.ENCHANTMENT, enchantment.id(), json(enchantment));
        // Without this tag neither the enchanting table nor villagers nor chests offer them.
        sink.json(Datagen.Kind.ENCHANTMENT_TAG, "minecraft:non_treasure", Json.object("values",
            Json.strings(ACEnchantments.ALL.stream().map(enchantment -> Datagen.id(enchantment.id())).toList())));
    }

    private static JsonObject json(Definition enchantment) {
        JsonObject json = Json.object(
            "description", Json.object("translate", "enchantment.abyssalcraft." + enchantment.id()),
            "supported_items", switch (enchantment.target()) {
                case SHIELD -> "minecraft:shield";
                case CHEST_ARMOR -> "#minecraft:enchantable/chest_armor";
                case WEAPON -> "#minecraft:enchantable/sharp_weapon";
                case STAFF_OF_RENDING -> "#abyssalcraft:enchantable/staff_of_rending";
            },
            "weight", enchantment.rarity().weight(),
            "max_level", enchantment.levels(),
            "min_cost", cost(enchantment.cost(), enchantment),
            "max_cost", cost(enchantment.cost() + enchantment.costRange(), enchantment),
            "anvil_cost", enchantment.rarity().anvilCost(),
            "slots", Json.strings(List.of(switch (enchantment.target()) {
                case SHIELD -> "offhand";
                case CHEST_ARMOR -> "chest";
                case WEAPON, STAFF_OF_RENDING -> "mainhand";
            })));
        if (enchantment.replacesDamage()) json.addProperty("exclusive_set", "#minecraft:exclusive_set/damage");
        return json;
    }

    private static JsonObject cost(int base, Definition enchantment) {
        return Json.object("base", base, "per_level_above_first", enchantment.costPerLevel());
    }
}
