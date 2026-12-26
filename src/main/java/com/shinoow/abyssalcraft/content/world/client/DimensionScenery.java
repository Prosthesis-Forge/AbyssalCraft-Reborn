package com.shinoow.abyssalcraft.content.world.client;

import com.shinoow.abyssalcraft.core.client.ClientColors;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.Platform;
import com.shinoow.abyssalcraft.platform.world.content.client.SceneryCompat;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

import java.util.Map;
import java.util.function.Supplier;

/** Fog and sky of one of the mod's dimensions. */
public final class DimensionScenery implements SceneryCompat.Scenery {

    private static final String DARKNESS_MOD = "hardcoredarkness";
    /** How much of the colour of a biome's fog is left in eternal night. */
    private static final float FOG_AT_NIGHT = 0.06F;

    private final String program;
    private final String sky;
    private final String fog;
    private final ResourceLocation texture;
    private final boolean thickFog;
    private final float darkness;
    private final Supplier<Boolean> darkened;

    /**
     * @param texture  the sky without shaders, one picture on all six sides
     * @param thickFog whether the fog begins close to the player
     * @param darkness how much light is left when Hardcore Darkness is installed and may darken the dimension
     */
    private DimensionScenery(String dimension, String texture, boolean thickFog, float darkness, Supplier<Boolean> darkened) {
        this.program = dimension;
        this.sky = "skies/" + dimension;
        this.fog = "fogs/" + dimension;
        this.texture = ACRef.id("textures/environment/" + texture + ".png");
        this.thickFog = thickFog;
        this.darkness = darkness;
        this.darkened = darkened;
    }

    /** By the id of the dimension type. */
    public static Map<ResourceLocation, SceneryCompat.Scenery> all() {
        return Map.of(
            ACRef.id("abyssal_wasteland"),
            new DimensionScenery("abyssal_wasteland", "abyssal_wasteland_sky", false, 0.25F, ACConfig.hcdarkness_aw),
            ACRef.id("dreadlands"),
            new DimensionScenery("dreadlands", "dreadlands_sky", true, 0.35F, ACConfig.hcdarkness_dl),
            ACRef.id("omothol"),
            new DimensionScenery("omothol", "omothol_sky", false, 0.25F, ACConfig.hcdarkness_omt),
            ACRef.id("dark_realm"),
            new DimensionScenery("dark_realm", "omothol_sky", false, 0.10F, ACConfig.hcdarkness_dr));
    }

    @Override
    public String skyProgram() {
        return program;
    }

    @Override
    public ResourceLocation skyTexture() {
        return texture;
    }

    @Override
    public Vector3f skyColor() {
        return parts(ClientColors.current().get(sky)).mul(light());
    }

    /** A dimension without a fog colour of its own has the fog of its biomes. */
    @Override
    public Vector3f fogColor(Vector3f biomeFog) {
        int color = ClientColors.current().find(fog);
        return (color == ClientColors.NONE ? new Vector3f(biomeFog).mul(FOG_AT_NIGHT) : parts(color)).mul(light());
    }

    @Override
    public boolean thickFog() {
        return thickFog;
    }

    private static Vector3f parts(int color) {
        return new Vector3f(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF).div(255.0F);
    }

    @Override
    public float light() {
        return Platform.isModLoaded(DARKNESS_MOD) && darkened.get() ? darkness : 1.0F;
    }
}
