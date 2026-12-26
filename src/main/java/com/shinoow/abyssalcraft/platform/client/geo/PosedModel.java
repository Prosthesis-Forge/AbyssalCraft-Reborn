package com.shinoow.abyssalcraft.platform.client.geo;

import com.shinoow.abyssalcraft.platform.client.WorldCanvas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

//? if >=26.1 {
/*import com.geckolib.constant.DataTickets;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
*///?} else {
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.shinoow.abyssalcraft.platform.client.RenderTypeCompat;
import net.minecraft.client.renderer.RenderType;
//?}

/** A model that grows on an entity and is not the entity's own, such as a tentacle. */
public final class PosedModel<E extends Entity> {

    private final Holder<E> holder = new Holder<>();
    private boolean glowing;
    //? if >=26.1 {
    /*private final GeoObjectRenderer<Holder<E>, Void, GeoRenderState> renderer;
    *///?} else {
    private final RenderType renderType;
    private final GeoObjectRenderer<Holder<E>> renderer;
    //?}

    /** @param model the geometry file without folder {@code geo} and ending, such as {@code effect/dread_tentacle} */
    public PosedModel(String model, ResourceLocation skin, Pose<? super E> pose) {
        PosedGeoModel<Holder<E>> posed = new PosedGeoModel<>(model, PosedGeoModel.NO_ANIMATIONS, held -> skin,
            (bones, held, partialTick) -> pose.apply(bones, held.entity, partialTick));
        //? if >=26.1 {
        /*this.renderer = new GeoObjectRenderer<>(posed) {
            @Override
            public void adjustModelBonesForRender(RenderPassInfo<GeoRenderState> info, BoneSnapshots bones) {
                posed.pose(info.renderState(), bones);
            }
        };
        *///?} else {
        this.renderType = RenderTypeCompat.cutout(skin);
        this.renderer = new GeoObjectRenderer<>(posed);
        //?}
    }

    /** Makes the model as bright in the dark as in daylight. */
    public PosedModel<E> glowing() {
        glowing = true;
        return this;
    }

    /** Draws the model with its origin at the current place. Up is up, and north is the front. */
    public void draw(WorldCanvas canvas, E entity, float partialTick) {
        int light = glowing ? WorldCanvas.FULL_LIGHT : canvas.light();
        holder.entity = entity;
        canvas.pose().pushPose();
        // The object renderer moves the model into the middle of a block.
        canvas.pose().translate(-0.5F, -0.51F, -0.5F);
        //? if >=26.1 {
        /*GeoRenderState state = renderer.fillRenderState(holder, null, renderer.createRenderState(holder, null), partialTick);
        state.addGeckolibData(DataTickets.PACKED_LIGHT, light);
        canvas.add((place, collector, camera) -> renderer.performRenderPass(state, place, collector, camera));
        *///?} else {
        VertexConsumer vertices = canvas.buffers().getBuffer(renderType);
        renderer.render(canvas.pose(), holder, canvas.buffers(), renderType, vertices, light/*? if >=1.21 {*//*, partialTick*//*?}*/);
        //?}
        canvas.pose().popPose();
        holder.entity = null;
    }

    /** Draws the model on a part of a vanilla model, whose y axis points down. */
    public void drawOnPart(WorldCanvas canvas, E entity, float partialTick) {
        canvas.pose().pushPose();
        canvas.pose().scale(-1.0F, -1.0F, 1.0F);
        draw(canvas, entity, partialTick);
        canvas.pose().popPose();
    }

    /** Stands in for the entity, which GeckoLib knows nothing about. */
    private static final class Holder<E> implements SingletonGeoAnimatable {

        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
        private E entity;

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}

        @Override
        public AnimatableInstanceCache getAnimatableInstanceCache() {
            return cache;
        }

        //? if <26.1 {
        /** Only animations need the time, and the model has none. */
        @Override
        public double getTick(Object context) {
            return 0.0D;
        }
        //?}
    }
}
