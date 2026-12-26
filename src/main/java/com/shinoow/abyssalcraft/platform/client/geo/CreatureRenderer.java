package com.shinoow.abyssalcraft.platform.client.geo;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.shinoow.abyssalcraft.platform.client.RenderTypeCompat;
import com.shinoow.abyssalcraft.platform.client.ShaderCompat;
import com.shinoow.abyssalcraft.platform.client.WorldCanvas;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

import javax.annotation.Nullable;

//? if >=26.1 {
/*import com.shinoow.abyssalcraft.platform.entity.MonsterCompat;
import net.minecraft.world.phys.AABB;
import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.PerBoneRender;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
*///?} else {
import net.minecraft.client.renderer.MultiBufferSource;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.object.Color;
//?}

/** Draws a creature the way its {@link CreatureLook} says. */
//? if >=26.1 {
/*public final class CreatureRenderer<T extends LivingEntity & GeoEntity, S extends LivingEntityRenderState & GeoRenderState>
    extends GeoEntityRenderer<T, S> {
*///?} else {
public final class CreatureRenderer<T extends LivingEntity & GeoEntity> extends GeoEntityRenderer<T> {
//?}

    private final CreatureLook<T> look;
    private final BoneParts<T> parts;

    private CreatureRenderer(EntityRendererProvider.Context context, CreatureLook<T> look) {
        super(context, new PosedGeoModel<>("entity/" + look.model, look.animations, look.skin, look.pose));
        this.look = look;
        this.parts = new BoneParts<>(look);
        this.shadowRadius = look.shadow;
        /*? if >=26.1 {*//*withRenderLayer*//*?} else {*/addRenderLayer/*?}*/(new Additions());
    }

    public static <T extends LivingEntity & GeoEntity> EntityRendererProvider<T> of(CreatureLook<T> look) {
        return context -> new CreatureRenderer<>(context, look);
    }

    private float opacity(T creature, float partialTick) {
        return look.opacity == null ? 1.0F : Mth.clamp(look.opacity.of(creature, partialTick), 0.0F, 1.0F);
    }

    private float dissolved(T creature, float partialTick) {
        return look.dissolve == null ? 0.0F : Mth.clamp(look.dissolve.progress().of(creature, partialTick), 0.0F, 1.0F);
    }

    private static <T extends LivingEntity & GeoEntity> float strength(@Nullable CreatureLook.Shader<T> shader, T creature, float partialTick) {
        return shader == null ? 0.0F : Mth.clamp(shader.strength().of(creature, partialTick), 0.0F, 1.0F);
    }

    /** The type that draws a skin with a shader, or null. */
    @Nullable
    private static RenderType shaded(@Nullable CreatureLook.Shader<?> shader, ResourceLocation texture) {
        return shader == null ? null : ShaderCompat.skin(shader.program(), texture);
    }

    /** White with an opacity. */
    private static int white(float opacity) {
        return Math.round(opacity * 255.0F) << 24 | 0xFFFFFF;
    }

    /** The colour of eyes, which light up fully at an opacity of 1 and not at all at 0. */
    private static int eyesColor(float opacity) {
        return 0xFF000000 | Math.round(opacity * 255.0F) * 0x010101;
    }

    /** A creature with a death of its own does not turn red for all of it. */
    private int overlay(T creature, float whiteness) {
        return OverlayTexture.pack(OverlayTexture.u(whiteness), OverlayTexture.v(creature.hurtTime > 0));
    }

    //? if >=26.1 {
    /*/^*
     * What the look says about a creature in this frame.
     *
     * @param strength  that of the shader which draws the skin
     * @param veil      that of the shader which draws over the skin
     * @param dissolved from 0 to 1
     * @param eyes      the glowing texture or null
     * @param place     where the creature puts itself, or null for the usual place
     * @param onBones   what hangs on the bones, by their names
     ^/
    private record Appearance(float scale, float opacity, float strength, float veil, float dissolved, @Nullable ResourceLocation eyes,
                              @Nullable PoseStack.Pose place, Map<String, WorldCanvas> onBones) {}

    private static final DataTicket<Appearance> APPEARANCE =
        DataTickets.create("abyssalcraft_appearance", Appearance.class);

    @Override
    public void addRenderData(T creature, @Nullable Void none, S state, float partialTick) {
        PoseStack.Pose place = null;
        if (look.placement != null) {
            PoseStack pose = new PoseStack();
            look.placement.place(creature, pose, partialTick);
            place = pose.last();
        }
        Map<String, WorldCanvas> onBones = new HashMap<>();
        if (!state.isInvisible) {
            for (String name : parts.bones()) {
                GeoBone bone = ((PosedGeoModel<T>) getGeoModel()).bone(name);
                if (bone == null) continue;
                WorldCanvas canvas = new WorldCanvas(state.lightCoords);
                parts.draw(creature, bone, canvas, partialTick);
                onBones.put(name, canvas);
            }
        }
        state.addGeckolibData(APPEARANCE, new Appearance(look.scale.of(creature, partialTick),
            opacity(creature, partialTick), strength(look.shader, creature, partialTick), strength(look.veil, creature, partialTick),
            dissolved(creature, partialTick), look.eyes.apply(creature), place, onBones));
    }

    @Override
    protected AABB getBoundingBoxForCulling(T creature/^? if >=26.4 {^//^, float partialTick^//^?}^/) {
        return creature instanceof MonsterCompat monster ? monster.drawnBox()
            : super.getBoundingBoxForCulling(creature/^? if >=26.4 {^//^, partialTick^//^?}^/);
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<S> info, BoneSnapshots bones) {
        ((PosedGeoModel<T>) getGeoModel()).pose(info.renderState(), bones);
    }

    @Override
    public @Nullable RenderType getRenderType(S state, ResourceLocation texture) {
        Appearance appearance = state.getGeckolibData(APPEARANCE);
        if (state.isInvisible) return super.getRenderType(state, texture);
        if (appearance.dissolved() > 0.0F) return RenderTypes.entityCutoutDissolve(texture, look.dissolve.mask());
        RenderType shaded = shaded(look.shader, texture);
        if (shaded != null) return shaded;
        return appearance.opacity() < 1.0F ? RenderTypeCompat.translucent(texture) : RenderTypeCompat.cutout(texture);
    }

    @Override
    public int getRenderColor(T creature, @Nullable Void none, float partialTick) {
        if (creature.isInvisible()) return super.getRenderColor(creature, none, partialTick);
        float dissolved = dissolved(creature, partialTick);
        if (dissolved > 0.0F) return white(1.0F - dissolved);
        return white(shaded(look.shader, look.skin.apply(creature)) != null ? strength(look.shader, creature, partialTick) : opacity(creature, partialTick));
    }

    @Override
    public int getPackedOverlay(T creature, @Nullable Void none, float whiteness, float partialTick) {
        return look.fallsOver ? super.getPackedOverlay(creature, none, whiteness, partialTick)
            : overlay(creature, whiteness);
    }

    @Override
    protected float getDeathMaxRotation(GeoRenderState state) {
        return look.fallsOver ? super.getDeathMaxRotation(state) : 0.0F;
    }

    @Override
    public void scaleModelForRender(RenderPassInfo<S> info, float width, float height) {
        float scale = info.getGeckolibData(APPEARANCE).scale();
        super.scaleModelForRender(info, width * scale, height * scale);
    }

    @Override
    protected void applyRotations(RenderPassInfo<S> info, PoseStack pose, float nativeScale) {
        PoseStack.Pose place = info.getGeckolibData(APPEARANCE).place();
        if (place == null) super.applyRotations(info, pose, nativeScale);
        else pose.mulPose(place.pose());
    }

    /^* What is drawn on top of the model: other skins, and everything that hangs on a bone. ^/
    private final class Additions extends GeoRenderLayer<T, Void, S> {

        Additions() {
            super(CreatureRenderer.this);
        }

        @Override
        public void submitRenderTask(RenderPassInfo<S> info, SubmitNodeCollector collector) {
            if (info.renderState().isInvisible) return;
            Appearance appearance = info.getGeckolibData(APPEARANCE);
            RenderType veil = shaded(look.veil, getTextureLocation(info.renderState()));
            if (veil != null) drawAgain(info, collector, veil, info.packedLight(), white(appearance.veil()));
            if (look.overlay != null) {
                drawAgain(info, collector, RenderTypeCompat.cutout(look.overlay), info.packedLight(), WorldCanvas.WHITE);
            }
            if (appearance.eyes() != null) {
                drawAgain(info, collector, RenderTypeCompat.glowingEyes(appearance.eyes()), WorldCanvas.FULL_LIGHT,
                    eyesColor(appearance.opacity()));
            }
        }

        private void drawAgain(RenderPassInfo<S> info, SubmitNodeCollector collector, RenderType type, int light, int argb) {
            collector.order(1).submitCustomGeometry(info.poseStack(), type, (place, vertices) -> {
                PoseStack pose = info.poseStack();
                pose.pushPose();
                pose.last().set(place);
                info.renderPosed(() -> info.model().render(info, vertices, light, OverlayTexture.NO_OVERLAY, argb));
                pose.popPose();
            });
        }

        @Override
        public void addPerBoneRender(RenderPassInfo<S> info, BiConsumer<GeoBone, PerBoneRender<S>> tasks) {
            info.getGeckolibData(APPEARANCE).onBones().forEach((name, canvas) ->
                info.model().getBone(name).ifPresent(bone -> tasks.accept(bone, (pass, posed, collector) -> {
                    posed.translateAwayFromPivotPoint(pass.poseStack());
                    canvas.submit(pass.poseStack(), collector, pass.cameraState());
                })));
        }
    }
    *///?} else {
    @Override
    public RenderType getRenderType(T creature, ResourceLocation texture, @Nullable MultiBufferSource buffers,
                                    float partialTick) {
        RenderType usual = super.getRenderType(creature, texture, buffers, partialTick);
        if (creature.isInvisible()) return usual;
        if (dissolved(creature, partialTick) > 0.0F) return RenderType.dragonExplosionAlpha(look.dissolve.mask());
        RenderType shaded = shaded(look.shader, texture);
        if (shaded != null) return shaded;
        return opacity(creature, partialTick) < 1.0F ? RenderTypeCompat.translucent(texture) : usual;
    }

    @Override
    public Color getRenderColor(T creature, float partialTick, int packedLight) {
        if (creature.isInvisible()) return super.getRenderColor(creature, partialTick, packedLight);
        float dissolved = dissolved(creature, partialTick);
        if (dissolved > 0.0F) return new Color(white(dissolved));
        return new Color(white(shaded(look.shader, getTextureLocation(creature)) != null ? strength(look.shader, creature, partialTick) : opacity(creature, partialTick)));
    }

    @Override
    public int getPackedOverlay(T creature, float whiteness, float partialTick) {
        return look.fallsOver ? super.getPackedOverlay(creature, whiteness, partialTick) : overlay(creature, whiteness);
    }

    @Override
    protected float getDeathMaxRotation(T creature) {
        return look.fallsOver ? super.getDeathMaxRotation(creature) : 0.0F;
    }

    @Override
    public void scaleModelForRender(float width, float height, PoseStack pose, T creature, BakedGeoModel model,
                                    boolean isReRender, float partialTick, int packedLight, int packedOverlay) {
        float scale = look.scale.of(creature, partialTick);
        super.scaleModelForRender(width * scale, height * scale, pose, creature, model, isReRender, partialTick,
            packedLight, packedOverlay);
    }

    @Override
    protected void applyRotations(T creature, PoseStack pose, float age, float yaw, float partialTick/*? if >=1.21 {*//*,
                                  float nativeScale*//*?}*/) {
        if (look.placement != null) look.placement.place(creature, pose, partialTick);
        else super.applyRotations(creature, pose, age, yaw, partialTick/*? if >=1.21 {*//*, nativeScale*//*?}*/);
    }

    /** What is drawn on top of the model: other skins, and everything that hangs on a bone. */
    private final class Additions extends GeoRenderLayer<T> {

        Additions() {
            super(CreatureRenderer.this);
        }

        @Override
        public void render(PoseStack pose, T creature, BakedGeoModel model, RenderType renderType,
                           MultiBufferSource buffers, VertexConsumer buffer, float partialTick, int packedLight,
                           int packedOverlay) {
            if (creature.isInvisible()) return;
            if (dissolved(creature, partialTick) > 0.0F) {
                drawAgain(pose, creature, model, buffers, RenderType.entityDecal(getTextureLocation(creature)),
                    partialTick, packedLight, WorldCanvas.WHITE);
            }
            RenderType veil = shaded(look.veil, getTextureLocation(creature));
            if (veil != null) {
                drawAgain(pose, creature, model, buffers, veil, partialTick, packedLight, white(strength(look.veil, creature, partialTick)));
            }
            if (look.overlay != null) {
                drawAgain(pose, creature, model, buffers, RenderTypeCompat.cutout(look.overlay), partialTick,
                    packedLight, WorldCanvas.WHITE);
            }
            ResourceLocation eyes = look.eyes.apply(creature);
            if (eyes != null) {
                drawAgain(pose, creature, model, buffers, RenderTypeCompat.glowingEyes(eyes), partialTick,
                    WorldCanvas.FULL_LIGHT, eyesColor(opacity(creature, partialTick)));
            }
        }

        private void drawAgain(PoseStack pose, T creature, BakedGeoModel model, MultiBufferSource buffers,
                               RenderType type, float partialTick, int light, int argb) {
            VertexConsumer vertices = buffers.getBuffer(type);
            //? if >=1.21 {
            /*renderer.reRender(model, pose, buffers, creature, type, vertices, partialTick, light,
                OverlayTexture.NO_OVERLAY, argb);
            *///?} else {
            Color color = new Color(argb);
            renderer.reRender(model, pose, buffers, creature, type, vertices, partialTick, light,
                OverlayTexture.NO_OVERLAY, color.getRedFloat(), color.getGreenFloat(), color.getBlueFloat(),
                color.getAlphaFloat());
            //?}
        }

        @Override
        public void renderForBone(PoseStack pose, T creature, GeoBone bone, RenderType renderType,
                                  MultiBufferSource buffers, VertexConsumer buffer, float partialTick, int packedLight,
                                  int packedOverlay) {
            if (creature.isInvisible() || !parts.bones().contains(bone.getName())) return;
            parts.draw(creature, bone, new WorldCanvas(pose, buffers, packedLight), partialTick);
            // The rest of the model goes on in the buffer that the parts have switched away from.
            buffers.getBuffer(renderType);
        }
    }
    //?}
}
