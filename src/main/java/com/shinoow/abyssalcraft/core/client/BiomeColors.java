package com.shinoow.abyssalcraft.core.client;

/** The colours that {@code clientvars.json} gives one biome, {@link ClientColors#NONE} where it gives none. */
public record BiomeColors(ClientColors source, int grass, int foliage, int water, int sky) {

    /** The colours of a biome of the mod, or none at all without a name. */
    public static BiomeColors of(ClientColors source, String biome) {
        if (biome == null) return new BiomeColors(source, ClientColors.NONE, ClientColors.NONE, ClientColors.NONE, ClientColors.NONE);
        String path = "biomes/" + biome + "/";
        return new BiomeColors(source, source.find(path + "grass"), source.find(path + "foliage"),
            source.find(path + "water"), source.find(path + "sky"));
    }
}
