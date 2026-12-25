package com.shinoow.abyssalcraft.platform.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

import java.util.Random;

//? if >=26.1 {
/*import net.minecraft.client.renderer.rendertype.RenderTypes;
*///?} else {
//?}

/** The rays of light that break out of a dying boss in all directions. */
public final class DeathRays {

    private static final float HALF_SQRT_3 = 0.8660254F;
    /** The rays stay where they are from one frame to the next. */
    private static final long SEED = 432L;

    private DeathRays() {}

    /**
     * @param progress    from 0 to 1, the rays grow in number and fade away in the last fifth
     * @param color       RGB at the outer end, the inner end is white
     * @param lengthFade  how much longer the rays are when they have faded away
     * @param radiusFade  how much wider the rays are when they have faded away
     * @param clampFade   whether the fading stops at a progress of 1
     */
    public static void draw(WorldCanvas canvas, float progress, int most, int color, float lengthFade,
                            float radiusFade, boolean clampFade) {
        float fading = progress > 0.8F ? (progress - 0.8F) / 0.2F : 0.0F;
        float fade = clampFade ? Mth.clamp(fading, 0.0F, 1.0F) : fading;
        int inner = ((int) (255.0F * (1.0F - fade)) & 255) << 24 | 0xFFFFFF;
        int outer = color & 0xFFFFFF;
        int count = (int) Math.ceil((progress + progress * progress) * 0.5F * most);
        WorldCanvas.Shape rays = (place, vertices) -> {
            Random random = new Random(SEED);
            place.pushPose();
            for (int index = 0; index < count; index++) {
                place.mulPose(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
                place.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
                place.mulPose(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F));
                place.mulPose(Axis.XP.rotationDegrees(random.nextFloat() * 360.0F));
                place.mulPose(Axis.YP.rotationDegrees(random.nextFloat() * 360.0F));
                place.mulPose(Axis.ZP.rotationDegrees(random.nextFloat() * 360.0F + progress * 90.0F));
                float length = random.nextFloat() * 20.0F + 5.0F + fade * lengthFade;
                float radius = random.nextFloat() * 2.0F + 1.0F + fade * radiusFade;
                ray(place, vertices, length, radius, inner, outer);
            }
            place.popPose();
        };
        //? if >=26.1 {
        /*canvas.shape(RenderTypes.dragonRays(), rays);
        //? if <26.4 {
        canvas.shape(RenderTypes.dragonRaysDepth(), rays);
        //?}
        *///?} else if >=1.21 {
        /*canvas.shape(RenderType.dragonRays(), rays);
        canvas.shape(RenderType.dragonRaysDepth(), rays);
        *///?} else {
        canvas.shape(RenderType.lightning(), rays);
        //?}
    }

    /** A pyramid without a base. From 1.21 on its faces are triangles, before they are parts of one square. */
    private static void ray(PoseStack place, VertexConsumer vertices, float length, float radius, int inner, int outer) {
        float side = HALF_SQRT_3 * radius;
        float rear = -0.5F * radius;
        //? if >=1.21 {
        /*WorldCanvas.point(place, vertices, 0.0F, 0.0F, 0.0F, inner);
        WorldCanvas.point(place, vertices, -side, length, rear, outer);
        WorldCanvas.point(place, vertices, side, length, rear, outer);
        WorldCanvas.point(place, vertices, 0.0F, 0.0F, 0.0F, inner);
        WorldCanvas.point(place, vertices, side, length, rear, outer);
        WorldCanvas.point(place, vertices, 0.0F, length, radius, outer);
        WorldCanvas.point(place, vertices, 0.0F, 0.0F, 0.0F, inner);
        WorldCanvas.point(place, vertices, 0.0F, length, radius, outer);
        WorldCanvas.point(place, vertices, -side, length, rear, outer);
        *///?} else {
        WorldCanvas.point(place, vertices, 0.0F, 0.0F, 0.0F, inner);
        WorldCanvas.point(place, vertices, -side, length, rear, outer);
        WorldCanvas.point(place, vertices, side, length, rear, outer);
        WorldCanvas.point(place, vertices, 0.0F, length, radius, outer);
        //?}
    }
}
