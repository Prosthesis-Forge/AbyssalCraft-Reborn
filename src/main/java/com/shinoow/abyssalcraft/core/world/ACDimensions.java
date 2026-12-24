package com.shinoow.abyssalcraft.core.world;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.platform.ACRef;

/** The dimensions of the mod. */
public final class ACDimensions {

    private ACDimensions() {}

    public static final ResourceKey<Level> MINI = key("mini");

    /** The Abyssal Wasteland. */
    public static final ResourceKey<Level> ABYSSAL_WASTELAND = key("abyssal_wasteland");
    /** The Dreadlands. */
    public static final ResourceKey<Level> DREADLANDS = key("dreadlands");
    /** Omothol. */
    public static final ResourceKey<Level> OMOTHOL = key("omothol");
    /** The Dark Realm. */
    public static final ResourceKey<Level> DARK_REALM = key("dark_realm");

    private static ResourceKey<Level> key(String path) {
        return ResourceKey.create(Registries.DIMENSION, ACRef.id(path));
    }
}
