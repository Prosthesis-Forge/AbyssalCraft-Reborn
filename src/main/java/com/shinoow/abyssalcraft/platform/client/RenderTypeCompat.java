package com.shinoow.abyssalcraft.platform.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

//? if >=26.1 {
/*import static net.minecraft.client.renderer.rendertype.RenderTypes.debugQuads;
import static net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout;
import static net.minecraft.client.renderer.rendertype.RenderTypes.entityTranslucent;
import static net.minecraft.client.renderer.rendertype.RenderTypes.entityTranslucentEmissive;
import static net.minecraft.client.renderer.rendertype.RenderTypes.eyes;
*///?} else {
import static net.minecraft.client.renderer.RenderType.debugQuads;
import static net.minecraft.client.renderer.RenderType.entityCutoutNoCull;
import static net.minecraft.client.renderer.RenderType.entityTranslucent;
import static net.minecraft.client.renderer.RenderType.entityTranslucentEmissive;
import static net.minecraft.client.renderer.RenderType.eyes;
//?}

/** The ways in which the mod draws in the world. All of them show both sides of a face. */
public final class RenderTypeCompat {

    private RenderTypeCompat() {}

    /** Every pixel is either solid or missing. */
    public static RenderType cutout(ResourceLocation texture) {
        return /*? if >=26.1 {*//*entityCutout(texture)*//*?} else {*/entityCutoutNoCull(texture)/*?}*/;
    }

    public static RenderType translucent(ResourceLocation texture) {
        return entityTranslucent(texture);
    }

    /** Translucent and as bright in the dark as in daylight. */
    public static RenderType glowing(ResourceLocation texture) {
        return entityTranslucentEmissive(texture);
    }

    /** Adds its light to what is behind it. */
    public static RenderType glowingEyes(ResourceLocation texture) {
        return eyes(texture);
    }

    /** Translucent colours without a texture. The vertices have a place and a colour, and four of them make a face. */
    public static RenderType colors() {
        return debugQuads();
    }
}
