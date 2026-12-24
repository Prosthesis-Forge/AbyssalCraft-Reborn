package com.shinoow.abyssalcraft.content.world.client;

import java.util.function.Supplier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

import com.shinoow.abyssalcraft.core.client.ClientColors;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.Platform;
import com.shinoow.abyssalcraft.platform.world.content.client.DimensionEffectsCompat;
import com.shinoow.abyssalcraft.platform.world.content.client.DimensionSkyCompat;

/** Fog and sky of one of the mod's dimensions. */
public final class ACDimensionEffects extends DimensionSkyCompat {

    private static final String DARKNESS_MOD = "hardcoredarkness";

    private final String sky;
    private final String fog;
    private final ResourceLocation texture;
    private final boolean thickFog;
    private final float darkness;
    private final Supplier<Boolean> darkened;

    /**
     * @param texture  the sky, one picture on all six sides
     * @param thickFog whether the fog begins close to the player
     * @param darkness how much light is left when Hardcore Darkness is installed and may darken the dimension
     */
    private ACDimensionEffects(String dimension, String texture, boolean thickFog, float darkness, Supplier<Boolean> darkened) {
        super(Float.NaN, false, SkyType.NONE, false, false);
        this.sky = "skies/" + dimension;
        this.fog = "fogs/" + dimension;
        this.texture = ACRef.id("textures/environment/" + texture + ".png");
        this.thickFog = thickFog;
        this.darkness = darkness;
        this.darkened = darkened;
    }

    public static void register(DimensionEffectsCompat.Effects sink) {
        sink.register(ACRef.id("abyssal_wasteland"),
            new ACDimensionEffects("abyssal_wasteland", "abyssal_wasteland_sky", false, 0.25F, ACConfig.hcdarkness_aw));
        sink.register(ACRef.id("dreadlands"),
            new ACDimensionEffects("dreadlands", "dreadlands_sky", true, 0.35F, ACConfig.hcdarkness_dl));
        sink.register(ACRef.id("omothol"),
            new ACDimensionEffects("omothol", "omothol_sky", true, 0.25F, ACConfig.hcdarkness_omt));
        sink.register(ACRef.id("dark_realm"),
            new ACDimensionEffects("dark_realm", "omothol_sky", false, 0.10F, ACConfig.hcdarkness_dr));
    }

    /** A dimension without a fog colour of its own has the fog of its biomes, which darkens at night. */
    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 biomeFog, float sunHeight) {
        int color = ClientColors.current().find(fog);
        Vec3 result = color == ClientColors.NONE ? biomeFog.scale(sunHeight * 0.94F + 0.06F) : Vec3.fromRGB24(color);
        return result.scale(skyBrightness());
    }

    @Override
    public boolean isFoggyAt(int x, int y) {
        return thickFog;
    }

    @Override
    protected ResourceLocation skyTexture() {
        return texture;
    }

    @Override
    protected int skyColor() {
        return ClientColors.current().get(sky);
    }

    @Override
    protected float skyBrightness() {
        return Platform.isModLoaded(DARKNESS_MOD) && darkened.get() ? darkness : 1.0F;
    }
}
