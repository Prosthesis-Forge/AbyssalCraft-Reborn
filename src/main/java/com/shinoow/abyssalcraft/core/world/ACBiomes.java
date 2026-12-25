package com.shinoow.abyssalcraft.core.world;

import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

/** The biomes that code asks for. */
public final class ACBiomes {

    public static final ResourceKey<Biome> DARKLANDS = key("darklands");
    public static final ResourceKey<Biome> FOREST = key("darklands_forest");
    public static final ResourceKey<Biome> PLAINS = key("darklands_plains");
    public static final ResourceKey<Biome> HILLS = key("darklands_hills");
    public static final ResourceKey<Biome> MOUNTAINS = key("darklands_mountains");
    public static final ResourceKey<Biome> CORALIUM_INFESTED_SWAMP = key("coralium_infested_swamp");
    public static final ResourceKey<Biome> CORALIUM_LAKE = key("coralium_lake");
    public static final ResourceKey<Biome> DREADLANDS = key("dreadlands");
    public static final ResourceKey<Biome> DREADLANDS_FOREST = key("dreadlands_forest");
    public static final ResourceKey<Biome> DREADLANDS_MOUNTAINS = key("dreadlands_mountains");
    public static final ResourceKey<Biome> DREADLANDS_OCEAN = key("dreadlands_ocean");
    public static final ResourceKey<Biome> DARK_REALM = key("dark_realm");
    public static final ResourceKey<Biome> PURGED = key("purged");

    public static final TagKey<Biome> IS_DARKLANDS = tag("is_darklands");
    public static final TagKey<Biome> IS_ABYSSAL_WASTELAND = tag("is_abyssal_wasteland");
    public static final TagKey<Biome> IS_DREADLANDS = tag("is_dreadlands");
    public static final TagKey<Biome> IS_OMOTHOL = tag("is_omothol");
    public static final TagKey<Biome> IS_DARK_REALM = tag("is_dark_realm");

    private ACBiomes() {}

    private static ResourceKey<Biome> key(String id) {
        return ResourceKey.create(Registries.BIOME, ACRef.id(id));
    }

    private static TagKey<Biome> tag(String id) {
        return TagKey.create(Registries.BIOME, ACRef.id(id));
    }
}
