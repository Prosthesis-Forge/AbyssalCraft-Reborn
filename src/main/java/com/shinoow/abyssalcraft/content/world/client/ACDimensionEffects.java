package com.shinoow.abyssalcraft.content.world.client;

import com.shinoow.abyssalcraft.platform.world.content.client.DimensionSkyCompat;
import com.shinoow.abyssalcraft.core.client.ClientFxConfig;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** Fog and sky of one of the mod's dimensions. */
public class ACDimensionEffects extends DimensionSkyCompat {

    /** Dark Realm / Omothol fog: {@code 0xA080A0} scaled by {@code 0.15} (brightness term was zeroed). */
    public static final Vec3 DARK_FOG = fromPacked(10518688, 0.15F);
    /** Dreadlands fog. */
    public static final Vec3 DREADLANDS_FOG = new Vec3(0.20000000298023224D, 0.029999999329447746D, 0.029999999329447746D);

    /** A live tint source (0-255 per channel), read every frame so a {@code clientvars.json} reload retints. */
    public interface SkyTint {
        int red();

        int green();

        int blue();
    }

    private final Vec3 fog;
    private final boolean foggy;
    private final ResourceLocation skyTexture;
    private final SkyTint tint;
    private final ClientFxConfig.Dimension dimension;

    /**
     * @param fog   constant fog colour, or {@code null} for fog that darkens at night as in the overworld
     * @param foggy whether thick fog surrounds the player
     */
    public ACDimensionEffects(Vec3 fog, boolean foggy) {
        this(fog, foggy, null, null, null);
    }

    /**
     * @param skyTexture the tinted skybox texture, or {@code null} for a plain void sky
     * @param tint       the live skybox tint (ignored when {@code skyTexture} is {@code null})
     */
    public ACDimensionEffects(Vec3 fog, boolean foggy, ResourceLocation skyTexture, SkyTint tint,
                              ClientFxConfig.Dimension dimension) {
        // No clouds (Float.NaN); no solid ground; void sky base (custom skybox on top); default lightmap/ambient.
        super(Float.NaN, false, SkyType.NONE, false, false);
        this.fog = fog;
        this.foggy = foggy;
        this.skyTexture = skyTexture;
        this.tint = tint;
        this.dimension = dimension;
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float sunHeight) {
        // AC dims used a constant fog; null keeps the vanilla overworld scaling for the Abyssal Wasteland.
        Vec3 resolved = fog != null ? fog : color.scale(sunHeight * 0.94F + 0.06F);
        return isHardcoreDarkness() ? resolved.scale(dimension.legacyMinimumLight()) : resolved;
    }

    @Override
    public boolean isFoggyAt(int x, int y) {
        return foggy;
    }

    @Override
    protected ResourceLocation skyTexture() {
        return skyTexture;
    }

    @Override
    protected int skyRed() {
        return tint.red();
    }

    @Override
    protected int skyGreen() {
        return tint.green();
    }

    @Override
    protected int skyBlue() {
        return tint.blue();
    }

    @Override
    protected float skyBrightness() {
        return isHardcoreDarkness() ? dimension.legacyMinimumLight() : 1.0F;
    }

    private boolean isHardcoreDarkness() {
        return dimension != null && ClientFxConfig.hardcoreDarkness(dimension);
    }

    private static Vec3 fromPacked(int rgb, float mul) {
        return new Vec3((rgb >> 16 & 255) / 255.0F * mul,
                        (rgb >> 8 & 255) / 255.0F * mul,
                        (rgb & 255) / 255.0F * mul);
    }
}
