package com.shinoow.abyssalcraft.content.data;

import com.shinoow.abyssalcraft.content.equipment.ArmorItems;
import com.shinoow.abyssalcraft.content.material.data.MaterialBlockData;
import com.shinoow.abyssalcraft.core.datagen.ItemModels;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

import java.util.List;
import java.util.stream.IntStream;

/** The items that do not simply show the texture of their name, or that change with their contents. */
final class ItemModelData {

    private ItemModelData() {}

    static void write(Datagen.Sink sink) {
        ItemModels models = new ItemModels(sink);
        MaterialBlockData.models(models);
        models.flat("transmutation_gem", "transmutation_gem/gem", "transmutation_gem/container");

        for (String scroll : new String[] {"basic_scroll", "lesser_scroll", "moderate_scroll", "greater_scroll"}) {
            models.flat(scroll + "_inscribed", scroll, "spell_overlay");
            models.changing(scroll, "inscribed", 1.0F, 0.0F, List.of(scroll + "_inscribed"));
        }
        for (int mode = 0; mode <= 2; mode++) models.flat("spirit_tablet_" + mode, "spirit_tablet", "spirit_tablet/glyph_" + mode);
        models.changing("spirit_tablet", "mode", 0.0F, 0.5F, numbered("spirit_tablet_", 0, 2));

        for (String antidote : new String[] {"coralium_antidote", "dread_antidote"}) {
            for (String state : numbered(antidote + "_", 1, 4)) models.flat(state, state);
            models.changing(antidote, "content", 0.2F, 0.2F, numbered(antidote + "_", 1, 4));
        }
        models.flat("interdimensional_cage_captured", "interdimensional_cage_captured");
        models.changing("interdimensional_cage", "captured", 1.0F, 0.0F, List.of("interdimensional_cage_captured"));

        // The blade glows brighter with the souls in it.
        models.held("soulreaper_0", "soulreaper", "soulreaper_in_hand");
        for (String state : numbered("soulreaper_", 1, 5)) models.held(state, state, state + "_in_hand");
        models.changing("soulreaper", "level", 0.0F, 0.2F, numbered("soulreaper_", 0, 5));

        models.shaped("stone_tablet_cursed", "tablet", "tablet");
        models.shapedChanging("stone_tablet", "tablet", "tablet", "cursed", "stone_tablet_cursed");
        models.bow("coralium_longbow");
        for (String fluid : new String[] {"liquid_coralium", "liquid_antimatter"}) models.bucket(fluid + "_bucket", fluid);
        models.tinted("dreadlands_grass");
        ArmorItems.MATERIALS.forEach(models::worn);
        models.remaining();
    }

    private static List<String> numbered(String name, int first, int last) {
        return IntStream.rangeClosed(first, last).mapToObj(number -> name + number).toList();
    }
}
