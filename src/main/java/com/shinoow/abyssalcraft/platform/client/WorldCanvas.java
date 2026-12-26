package com.shinoow.abyssalcraft.platform.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.TntMinecartRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.function.Consumer;

//? if >=26.1 {
/*import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.entity.TntRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import java.util.ArrayList;
import java.util.List;
*///?} else {
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
//?}

/**
 * Draws in the world, at the place and in the direction of its {@link #pose}. From 26.1 on the game first collects
 * everything that is to be drawn. The canvas then keeps the drawings and hands them over later.
 */
public final class WorldCanvas {

    /** The light of things that glow. */
    public static final int FULL_LIGHT = 15728880;
    public static final int WHITE = 0xFFFFFFFF;

    private final PoseStack pose;
    private final int light;
    /** The upward direction of the world, wherever the canvas turns. */
    private final Vector3f up;

    //? if >=26.1 {
    /*private final List<Drawing> drawings = new ArrayList<>();

    public WorldCanvas(int light) {
        this.pose = new PoseStack();
        this.light = light;
        this.up = new Vector3f(0.0F, 1.0F, 0.0F);
    }

    /^* Hands over all drawings, with the origin of the canvas at the given place. ^/
    public void submit(PoseStack origin, SubmitNodeCollector collector, CameraRenderState camera) {
        for (Drawing drawing : drawings) drawing.submit(origin, collector, camera);
    }

    /^* For layers over a creature, which are not told about the camera. ^/
    public void submit(PoseStack origin, SubmitNodeCollector collector) {
        submit(origin, collector, Minecraft.getInstance().gameRenderer./^? if >=26.4 {^//^gameRenderState^//^?} else {^/getGameRenderState/^?}^/()
            .levelRenderState.cameraRenderState);
    }

    /^* Adds something that is drawn at the current place. ^/
    public void add(Drawing drawing) {
        PoseStack.Pose place = pose.last().copy();
        drawings.add((origin, collector, camera) -> {
            origin.pushPose();
            origin.mulPose(place.pose());
            drawing.submit(origin, collector, camera);
            origin.popPose();
        });
    }

    @FunctionalInterface
    public interface Drawing {
        void submit(PoseStack place, SubmitNodeCollector collector, CameraRenderState camera);
    }

    private int layer;

    private void shape(int order, RenderType type, Shape shape) {
        add((place, collector, camera) -> collector.order(order).submitCustomGeometry(place, type, (at, vertices) -> {
            PoseStack stack = new PoseStack();
            stack.last().set(at);
            shape.build(stack, vertices);
        }));
    }
    *///?} else {
    private final MultiBufferSource buffers;

    public WorldCanvas(PoseStack pose, MultiBufferSource buffers, int light) {
        this.pose = pose;
        this.buffers = buffers;
        this.light = light;
        this.up = pose.last().normal().transform(new Vector3f(0.0F, 1.0F, 0.0F));
    }

    public MultiBufferSource buffers() {
        return buffers;
    }
    //?}

    /** Builds something out of vertices, at the given place. */
    @FunctionalInterface
    public interface Shape {
        void build(PoseStack place, VertexConsumer vertices);
    }

    public PoseStack pose() {
        return pose;
    }

    /** The light at the place of the entity or block. */
    public int light() {
        return light;
    }

    /** Turns the canvas so that its front, the positive z direction, faces the viewer. */
    public void faceCamera() {
        //? if >=26.4 {
        /*pose.rotate(Minecraft.getInstance().gameRenderer.mainCamera().rotation());
        *///?} else if >=1.21 {
        /*pose.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
        *///?} else {
        pose.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
        pose.mulPose(Axis.YP.rotationDegrees(180.0F));
        //?}
    }

    /** Turns to the viewer without leaning back when they look up or down. */
    public void faceCameraUpright() {
        //? if >=26.4 {
        /*pose.rotate(Axis.YP.rotationDegrees(180.0F - Minecraft.getInstance().gameRenderer.mainCamera().yRot()));
        *///?} else if >=26.1 {
        /*pose.mulPose(Axis.YP.rotationDegrees(180.0F - Minecraft.getInstance().gameRenderer.getMainCamera().yRot()));
        *///?} else {
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - Minecraft.getInstance().gameRenderer.getMainCamera().getYRot()));
        //?}
    }

    /** Draws what follows after everything before it, which newer versions sort as they like. */
    public void nextLayer() {
        //? if >=26.1 {
        /*layer++;
        *///?}
    }

    public void shape(RenderType type, Shape shape) {
        //? if >=26.1 {
        /*shape(layer, type, shape);
        *///?} else {
        shape.build(pose, buffers.getBuffer(type));
        //?}
    }

    /** Draws a shape that lies closely on another one, as armor does, with or without the glint of enchantments. */
    public void armor(ResourceLocation texture, boolean glint, Shape shape) {
        //? if >=26.4 {
        /*shape(0, glint ? RenderTypes.armorCutoutNoCullGlint(texture) : RenderTypes.armorCutoutNoCull(texture), shape);
        *///?} else if >=26.1 {
        /*shape(0, RenderTypes.armorCutoutNoCull(texture), shape);
        if (glint) shape(1, RenderTypes.armorEntityGlint(), shape);
        *///?} else if >=1.21 {
        /*shape.build(pose, ItemRenderer.getArmorFoilBuffer(buffers, RenderType.armorCutoutNoCull(texture), glint));
        *///?} else {
        shape.build(pose, ItemRenderer.getArmorFoilBuffer(buffers, RenderType.armorCutoutNoCull(texture), false, glint));
        //?}
    }

    /** Draws a square texture, one block wide, around the current place. At full light it glows. */
    public void picture(ResourceLocation texture, int light, int argb) {
        shape(light == FULL_LIGHT ? RenderTypeCompat.glowing(texture) : RenderTypeCompat.translucent(texture),
            (place, vertices) -> {
                corner(place, vertices, 0.0F, 1.0F, light, argb);
                corner(place, vertices, 1.0F, 1.0F, light, argb);
                corner(place, vertices, 1.0F, 0.0F, light, argb);
                corner(place, vertices, 0.0F, 0.0F, light, argb);
            });
    }

    /** Draws a square, one block wide, with a shader program. Returns false and draws nothing if there is no such program. */
    public boolean effect(String program, int argb) {
        return effect(program, (place, vertices) -> {
            spot(place, vertices, 0.0F, 1.0F, argb);
            spot(place, vertices, 1.0F, 1.0F, argb);
            spot(place, vertices, 1.0F, 0.0F, argb);
            spot(place, vertices, 0.0F, 0.0F, argb);
        });
    }

    /** Draws a shape made of {@link #spot spots} with a shader program. Returns false and draws nothing if there is no such program. */
    public boolean effect(String program, Shape shape) {
        RenderType type = ShaderCompat.effect(program);
        if (type == null) return false;
        shape(type, shape);
        return true;
    }

    /** Takes level squares by their edges, from the middle of an area on. */
    @FunctionalInterface
    public interface Squares {
        void add(float west, float north, float east, float south, float height);
    }

    /**
     * Draws a round area on the ground with a shader program, which lies on squares at different heights. Returns false and
     * draws nothing if there is no such program.
     */
    public boolean ground(String program, int argb, float radius, Consumer<Squares> squares) {
        int pixels = Math.round(radius * 32.0F);
        return effect(program, (place, vertices) -> squares.accept((west, north, east, south, height) -> {
            lying(place, vertices, west, height, north, radius, pixels, argb);
            lying(place, vertices, west, height, south, radius, pixels, argb);
            lying(place, vertices, east, height, south, radius, pixels, argb);
            lying(place, vertices, east, height, north, radius, pixels, argb);
        }));
    }

    private static void lying(PoseStack place, VertexConsumer vertices, float x, float y, float z, float radius, int pixels, int argb) {
        spot(place, vertices, x, y, z, pixels + (x / radius + 1.0F) / 4.0F, (z / radius + 1.0F) / 2.0F, argb);
    }

    private static void spot(PoseStack place, VertexConsumer vertices, float u, float v, int argb) {
        spot(place, vertices, u - 0.5F, 0.5F - v, 0.0F, u, v, argb);
    }

    /** Adds a corner of a face to a shape that a shader program draws. */
    public static void spot(PoseStack place, VertexConsumer vertices, float x, float y, float z, float u, float v, int argb) {
        //? if >=1.21 {
        /*vertices.addVertex(place.last(), x, y, z).setUv(u, v).setColor(argb);
        *///?} else {
        vertices.vertex(place.last().pose(), x, y, z).uv(u, v).color(argb).endVertex();
        //?}
    }

    /** Pictures are lit as if they lay on the ground, so that they do not flicker when they turn. */
    private void corner(PoseStack place, VertexConsumer vertices, float u, float v, int light, int argb) {
        //? if >=1.21 {
        /*vertices.addVertex(place.last(), u - 0.5F, 0.5F - v, 0.0F).setColor(argb).setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(up.x(), up.y(), up.z());
        *///?} else {
        vertices.vertex(place.last().pose(), u - 0.5F, 0.5F - v, 0.0F).color(argb).uv(u, v)
            .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(up.x(), up.y(), up.z()).endVertex();
        //?}
    }

    /** Adds a corner of a face to a shape that has only colours. */
    public static void point(PoseStack place, VertexConsumer vertices, float x, float y, float z, int argb) {
        //? if >=1.21 {
        /*vertices.addVertex(place.last(), x, y, z).setColor(argb);
        *///?} else {
        vertices.vertex(place.last().pose(), x, y, z).color(argb).endVertex();
        //?}
    }

    /**
     * Draws an item.
     *
     * @param holder the creature that holds or wears it, or null
     * @param seed   chooses between the variants of a model
     */
    public void item(ItemStack stack, ItemDisplayContext context, int light, @Nullable LivingEntity holder, Level level,
                     int seed) {
        //? if >=26.1 {
        /*ItemStackRenderState state = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForTopItem(state, stack, context, level, holder, seed);
        add((place, collector, camera) -> state.submit(place, collector, light, OverlayTexture.NO_OVERLAY, 0));
        *///?} else {
        Minecraft.getInstance().getItemRenderer().renderStatic(holder, stack, context,
            context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND, pose, buffers, level, light,
            OverlayTexture.NO_OVERLAY, seed);
        //?}
    }

    /** Draws a block from its lower corner on, in plain white if it is about to blow up. */
    public void block(BlockState block, boolean white) {
        //? if >=26.1 {
        /*BlockModelRenderState state = new BlockModelRenderState();
        Minecraft.getInstance().getBlockModelResolver().update(state, block, TntRenderer.BLOCK_DISPLAY_CONTEXT);
        add((place, collector, camera) ->
            TntMinecartRenderer.submitWhiteSolidBlock(state, place, collector, light, white, 0));
        *///?} else {
        TntMinecartRenderer.renderWhiteSolidBlock(Minecraft.getInstance().getBlockRenderer(), block, pose, buffers, light,
            white);
        //?}
    }
}
