package com.shinoow.abyssalcraft.dev.data;

import java.util.Map;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import com.shinoow.abyssalcraft.content.world.structure.StructureMarkers;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/** Checks that the structure templates only hold blocks, markers and chests that exist. */
final class TemplateCheck {

    private static final String MARKER_BLOCK = "minecraft:structure_block";

    private final ResourceFiles files;
    private final Problems problems = new Problems();

    private TemplateCheck(ResourceFiles files) {
        this.files = files;
    }

    static void run(ResourceFiles files) {
        TemplateCheck check = new TemplateCheck(files);
        Map<String, CompoundTag> templates = files.templates();
        check.problems.require(!templates.isEmpty(), "No structure templates");
        templates.forEach(check::template);
        check.problems.finish("The template check");
    }

    private void template(String name, CompoundTag template) {
        String owner = "the template " + name;
        ListTag palette = template.getList("palette", Tag.TAG_COMPOUND);
        for (int index = 0; index < palette.size(); index++) {
            registered(BuiltInRegistries.BLOCK, palette.getCompound(index).getString("Name"), owner);
        }
        for (Tag entry : template.getList("blocks", Tag.TAG_COMPOUND)) {
            CompoundTag block = (CompoundTag) entry;
            String id = palette.getCompound(block.getInt("state")).getString("Name");
            CompoundTag data = block.getCompound("nbt");
            if (id.equals(MARKER_BLOCK)) {
                String marker = data.getString("metadata");
                problems.require(StructureMarkers.isKnown(marker), "Unknown marker " + marker + " in " + owner);
            } else if (data.contains("id")) {
                registered(BuiltInRegistries.BLOCK_ENTITY_TYPE, data.getString("id"), owner);
            }
            if (data.contains("LootTable")) {
                String loot = data.getString("LootTable");
                problems.require(files.exists(Datagen.Kind.LOOT_TABLE, loot), "No loot table " + loot + " for " + owner);
            }
        }
    }

    private void registered(Registry<?> registry, String id, String owner) {
        problems.require(registry.containsKey(ACRef.parse(id)), id + " of " + owner + " does not exist");
    }
}
