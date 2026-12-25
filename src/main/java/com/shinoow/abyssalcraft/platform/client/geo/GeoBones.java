package com.shinoow.abyssalcraft.platform.client.geo;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shinoow.abyssalcraft.platform.client.WorldCanvas;
import net.minecraft.client.renderer.texture.OverlayTexture;
import software.bernie.geckolib.cache.object.GeoBone;

//? if <26.1 {
import software.bernie.geckolib.renderer.GeoObjectRenderer;
//?}

/** What can be done with a single bone of a GeckoLib model. */
final class GeoBones {

    //? if <26.1 {
    /** GeckoLib draws bones only through a renderer. */
    private static final GeoObjectRenderer<?> RENDERER = new GeoObjectRenderer<>(null);
    //?}

    private GeoBones() {}

    static String name(GeoBone bone) {
        return bone./*? if >=26.1 {*//*name*//*?} else {*/getName/*?}*/();
    }

    /** Moves from the origin of the model to the point around which the bone turns. */
    static void toPivot(PoseStack pose, GeoBone bone) {
        //? if >=26.1 {
        /*bone.translateToPivotPoint(pose);
        *///?} else {
        pose.translate(bone.getPivotX() / 16.0F, bone.getPivotY() / 16.0F, bone.getPivotZ() / 16.0F);
        //?}
    }

    /** The boxes of a bone in one colour, without those of the bones that hang on it. */
    static WorldCanvas.Shape cubes(GeoBone bone, int light, int argb) {
        //? if >=26.1 {
        /*return (place, vertices) -> bone.render(null, place, vertices, light, OverlayTexture.NO_OVERLAY, argb);
        *///?} else if >=1.21 {
        /*return (place, vertices) ->
            RENDERER.renderCubesOfBone(place, bone, vertices, light, OverlayTexture.NO_OVERLAY, argb);
        *///?} else {
        return (place, vertices) -> RENDERER.renderCubesOfBone(place, bone, vertices, light, OverlayTexture.NO_OVERLAY,
            (argb >> 16 & 0xFF) / 255.0F, (argb >> 8 & 0xFF) / 255.0F, (argb & 0xFF) / 255.0F, (argb >>> 24) / 255.0F);
        //?}
    }
}
