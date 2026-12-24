package com.shinoow.abyssalcraft.platform.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

/** Draws models in one ARGB colour. */
public final class ModelRenderCompat {

    public static final int WHITE = 0xFFFFFFFF;

    private ModelRenderCompat() {}

    /** White with an opacity from 0 to 1. */
    public static int white(float alpha) {
        return Math.round(Mth.clamp(alpha, 0.0F, 1.0F) * 255.0F) << 24 | 0xFFFFFF;
    }

    public static int opaque(int rgb) {
        return 0xFF000000 | rgb;
    }

    public static void render(Model model, PoseStack poseStack, VertexConsumer consumer, int packedLight,
                              int packedOverlay, int argb) {
        //? if >=1.21 {
        /*model.renderToBuffer(poseStack, consumer, packedLight, packedOverlay, argb);
        *///?} else {
        model.renderToBuffer(poseStack, consumer, packedLight, packedOverlay,
            channel(argb, 16), channel(argb, 8), channel(argb, 0), channel(argb, 24));
        //?}
    }

    public static void render(ModelPart part, PoseStack poseStack, VertexConsumer consumer, int packedLight,
                              int packedOverlay, int argb) {
        //? if >=1.21 {
        /*part.render(poseStack, consumer, packedLight, packedOverlay, argb);
        *///?} else {
        part.render(poseStack, consumer, packedLight, packedOverlay,
            channel(argb, 16), channel(argb, 8), channel(argb, 0), channel(argb, 24));
        //?}
    }

    /** Draws the cubes of one bone, without its children. */
    public static void render(GeoRenderer<?> renderer, GeoBone bone, PoseStack poseStack, VertexConsumer consumer,
                              int packedLight, int packedOverlay, int argb) {
        //? if >=1.21 {
        /*renderer.renderCubesOfBone(poseStack, bone, consumer, packedLight, packedOverlay, argb);
        *///?} else {
        renderer.renderCubesOfBone(poseStack, bone, consumer, packedLight, packedOverlay,
            channel(argb, 16), channel(argb, 8), channel(argb, 0), channel(argb, 24));
        //?}
    }

    /** Draws a whole GeckoLib model once more in its current pose, for example as a glowing layer. */
    public static <T extends GeoAnimatable> void renderAgain(GeoRenderer<T> renderer, BakedGeoModel model, T animated,
                                                             PoseStack poseStack, MultiBufferSource buffers,
                                                             RenderType renderType, float partialTick,
                                                             int packedLight, int argb) {
        VertexConsumer consumer = buffers.getBuffer(renderType);
        //? if >=1.21 {
        /*renderer.reRender(model, poseStack, buffers, animated, renderType, consumer, partialTick, packedLight,
            OverlayTexture.NO_OVERLAY, argb);
        *///?} else {
        renderer.reRender(model, poseStack, buffers, animated, renderType, consumer, partialTick, packedLight,
            OverlayTexture.NO_OVERLAY, channel(argb, 16), channel(argb, 8), channel(argb, 0), channel(argb, 24));
        //?}
    }

    /** Draws a GeckoLib model that belongs to no entity. */
    public static <T extends GeoAnimatable> void render(GeoObjectRenderer<T> renderer, T animated, PoseStack poseStack,
                                                        MultiBufferSource buffers, RenderType renderType,
                                                        int packedLight, float partialTick) {
        VertexConsumer consumer = buffers.getBuffer(renderType);
        //? if >=1.21 {
        /*renderer.render(poseStack, animated, buffers, renderType, consumer, packedLight, partialTick);
        *///?} else {
        renderer.render(poseStack, animated, buffers, renderType, consumer, packedLight);
        //?}
    }

    /** Glowing eyes, drawn at full brightness. */
    public static RenderType eyes(ResourceLocation texture) {
        //? if >=1.21 {
        /*return RenderType.entityTranslucentEmissive(texture);
        *///?} else {
        return RenderType.eyes(texture);
        //?}
    }

    //? if <1.21 {
    private static float channel(int argb, int shift) {
        return (argb >>> shift & 0xFF) / 255.0F;
    }
    //?}
}
