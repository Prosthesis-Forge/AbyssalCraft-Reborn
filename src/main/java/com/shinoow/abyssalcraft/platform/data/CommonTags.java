package com.shinoow.abyssalcraft.platform.data;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import com.shinoow.abyssalcraft.platform.ACRef;

/** The tags that mods share. Ids are written with the namespace {@code c:}, whatever the loader calls it. */
public final class CommonTags {

    private static final String SHARED = "c:";
    //? if forge {
    private static final String NAMESPACE = "forge:";
    //?} else {
    /*private static final String NAMESPACE = "c:";
    *///?}

    private CommonTags() {}

    /** The shared item tag {@code c:<path>}. */
    public static TagKey<Item> item(String path) {
        return TagKey.create(Registries.ITEM, ACRef.parse(resolve(SHARED + path)));
    }

    /** The id on the running loader of an id that may start with {@code c:}. */
    public static String resolve(String id) {
        if (!id.startsWith(SHARED)) return id;
        String path = id.substring(SHARED.length());
        //? if forge {
        path = path.replace("glass_blocks", "glass");
        //?}
        return NAMESPACE + path;
    }
}
