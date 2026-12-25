package com.shinoow.abyssalcraft.dev.data;

import com.shinoow.abyssalcraft.content.world.structure.StructureMarkers;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.datagen.CurrentTemplates;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.List;
import java.util.Map;

/** Checks that the structure templates only hold blocks, items, creatures, markers and loot that exist. */
final class TemplateCheck {

    private static final String MARKER_BLOCK = "minecraft:structure_block";

    private final ResourceFiles files;
    private final Problems problems = new Problems();

    private TemplateCheck(ResourceFiles files) {
        this.files = files;
    }

    static void run(ResourceFiles files) {
        TemplateCheck check = new TemplateCheck(files);
        Map<String, DataReader> templates = files.templates();
        check.problems.require(!templates.isEmpty(), "No structure templates");
        templates.forEach(check::template);
        check.problems.finish("The template check");
    }

    private void template(String name, DataReader template) {
        String owner = "the template " + name;
        List<DataReader> palette = template.list("palette");
        for (DataReader state : palette) registered(BuiltInRegistries.BLOCK, state.getString(CurrentTemplates.BLOCK), owner);
        for (DataReader block : template.list("blocks")) {
            String id = palette.get(block.getInt("state")).getString(CurrentTemplates.BLOCK);
            DataReader data = block.child("nbt");
            if (id.equals(MARKER_BLOCK)) {
                String marker = data.getString("metadata");
                problems.require(StructureMarkers.isKnown(marker), "Unknown marker " + marker + " in " + owner);
            } else if (data.has("id")) {
                registered(BuiltInRegistries.BLOCK_ENTITY_TYPE, data.getString("id"), owner);
            }
            for (DataReader item : data.list("Items")) registered(BuiltInRegistries.ITEM, item.getString("id"), owner);
            if (data.has("SpawnData")) {
                String creature = data.child("SpawnData").child("entity").getString("id");
                registered(BuiltInRegistries.ENTITY_TYPE, creature, owner);
            }
            if (data.has("LootTable")) {
                String loot = data.getString("LootTable");
                problems.require(files.exists(Datagen.Kind.LOOT_TABLE, loot), "No loot table " + loot + " for " + owner);
            }
        }
    }

    private void registered(Registry<?> registry, String id, String owner) {
        problems.require(registry.containsKey(ACRef.parse(id)), id + " of " + owner + " does not exist");
    }
}
