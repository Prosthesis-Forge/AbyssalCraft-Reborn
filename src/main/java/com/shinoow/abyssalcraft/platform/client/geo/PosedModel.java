package com.shinoow.abyssalcraft.platform.client.geo;

import com.shinoow.abyssalcraft.platform.client.ModelRenderCompat;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

/** A model that grows on an entity and is not the entity's own, such as a tentacle. */
public final class PosedModel<E extends Entity> {

    private final ResourceLocation skin;
    private final RenderType renderType;
    private final Pose<? super E> pose;
    private final Holder holder = new Holder();
    private final GeoObjectRenderer<Holder> renderer;
    private E entity;

    /** @param model the geometry file without folder {@code geo} and ending, such as {@code effect/dread_tentacle} */
    public PosedModel(String model, ResourceLocation skin, Pose<? super E> pose) {
        this.skin = skin;
        this.renderType = RenderType.entityCutoutNoCull(skin);
        this.pose = pose;
        this.renderer = new GeoObjectRenderer<>(new PosedGeoModel<>(model, PosedGeoModel.NO_ANIMATIONS, held -> skin) {
            @Override
            void pose(Holder held, float partialTick) {
                PosedModel.this.pose.apply(this, entity, partialTick);
            }
        });
    }

    public ResourceLocation skin() {
        return skin;
    }

    /** Draws the model with its origin at the current place. Up is up, and north is the front. */
    public void draw(PoseStack poseStack, MultiBufferSource buffers, int packedLight, E entity, float partialTick) {
        this.entity = entity;
        poseStack.pushPose();
        // The object renderer moves the model into the middle of a block.
        poseStack.translate(-0.5F, -0.51F, -0.5F);
        ModelRenderCompat.render(renderer, holder, poseStack, buffers, renderType, packedLight, partialTick);
        poseStack.popPose();
        this.entity = null;
    }

    /** Draws the model on a part of a vanilla model, whose y axis points down. */
    public void drawOnPart(PoseStack poseStack, MultiBufferSource buffers, int packedLight, E entity,
                           float partialTick) {
        poseStack.pushPose();
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        draw(poseStack, buffers, packedLight, entity, partialTick);
        poseStack.popPose();
    }

    private static final class Holder implements SingletonGeoAnimatable {

        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}

        @Override
        public AnimatableInstanceCache getAnimatableInstanceCache() {
            return cache;
        }

        /** Only animations need the time, and the model has none. */
        @Override
        public double getTick(Object context) {
            return 0.0D;
        }
    }
}
