package com.shinoow.abyssalcraft.content.data;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.datagen.DataGenCompat;
import com.shinoow.abyssalcraft.platform.datagen.ItemModelGen;

/**
 * Writes a flat item model for every item that has neither a model of its own nor a block. Generation fails when such
 * an item has no texture.
 */
public final class ModelItemData extends ItemModelGen {

    private int auditedItems;
    private int ownedModels;
    private int generatedModels;
    private int blockItemOwners;

    public ModelItemData(DataGenCompat.Gen gen) {
        super(gen);
    }

    @Override
    protected void generate() {
        for (Item item : BuiltInRegistries.ITEM) {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (!ModInfo.MOD_ID.equals(id.getNamespace())) {
                continue;
            }
            auditedItems++;
            if (existingFileHelper.exists(id, PackType.CLIENT_RESOURCES, ".json", "models/item")) {
                ownedModels++;
                continue;
            }
            String path = id.getPath();
            if (item instanceof SpawnEggItem) {
                withExistingParent(path, mcLoc("item/template_spawn_egg"));
                generatedModels++;
            } else if (item instanceof BlockItem) {
                if (!BuiltInRegistries.BLOCK.containsKey(id)) {
                    throw new IllegalStateException("RR-ASSET-ITEM block item has no same-id block owner " + id);
                }
                blockItemOwners++;
                continue;
            } else if (existingFileHelper.exists(modLoc("item/" + path), PackType.CLIENT_RESOURCES, ".png", "textures")) {
                basicItem(item);
                generatedModels++;
            } else {
                throw new IllegalStateException("RR-ASSET-ITEM missing model owner and texture for registered item " + id);
            }
        }
        if (auditedItems != ownedModels + generatedModels + blockItemOwners) {
            throw new IllegalStateException("RR-ASSET-ITEM owner accounting mismatch");
        }
        System.out.println("RR_ASSET_ITEM_AUDIT_OK items=" + auditedItems + " existing=" + ownedModels
            + " generated=" + generatedModels + " blockOwners=" + blockItemOwners);
    }
}
