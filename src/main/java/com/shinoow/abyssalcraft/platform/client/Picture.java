package com.shinoow.abyssalcraft.platform.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;

//? if >=26.1 {
/*import com.shinoow.abyssalcraft.platform.entity.ACSimpleEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
*///?} else {
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlas;
//?}

/** What an entity or a block entity looks like that has no animated model of its own. */
@FunctionalInterface
public interface Picture<T> {

    /** Draws it on a canvas that starts at the feet of the entity or the lower corner of the block. */
    void draw(T subject, float partialTick, WorldCanvas canvas);

    static <T extends Entity> EntityRendererProvider<T> ofEntity(float shadow, Picture<? super T> picture) {
        return context -> new OfEntity<>(context, shadow, picture);
    }

    //? if >=26.1 {
    /*static <T extends BlockEntity> BlockEntityRendererProvider<T, OfBlock.State> ofBlock(Picture<? super T> picture) {
        return context -> new OfBlock<>(picture);
    }

    final class OfEntity<T extends Entity> extends EntityRenderer<T, OfEntity.State> {

        static final class State extends EntityRenderState {
            private WorldCanvas canvas;
        }

        private final Picture<? super T> picture;

        private OfEntity(EntityRendererProvider.Context context, float shadow, Picture<? super T> picture) {
            super(context);
            this.picture = picture;
            this.shadowRadius = shadow;
        }

        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        protected AABB getBoundingBoxForCulling(T entity/^? if >=26.4 {^//^, float partialTick^//^?}^/) {
            return entity instanceof ACSimpleEntity simple ? simple.drawnBox()
                : super.getBoundingBoxForCulling(entity/^? if >=26.4 {^//^, partialTick^//^?}^/);
        }

        @Override
        public void extractRenderState(T entity, State state, float partialTick) {
            super.extractRenderState(entity, state, partialTick);
            state.canvas = new WorldCanvas(state.lightCoords);
            picture.draw(entity, partialTick, state.canvas);
        }

        @Override
        public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            state.canvas.submit(pose, collector, camera);
            super.submit(state, pose, collector, camera);
        }
    }

    final class OfBlock<T extends BlockEntity> implements BlockEntityRenderer<T, OfBlock.State> {

        static final class State extends BlockEntityRenderState {
            private WorldCanvas canvas;
        }

        private final Picture<? super T> picture;

        private OfBlock(Picture<? super T> picture) {
            this.picture = picture;
        }

        @Override
        public State createRenderState() {
            return new State();
        }

        @Override
        public void extractRenderState(T block, State state, float partialTick, Vec3 camera,
                                       ModelFeatureRenderer.@Nullable CrumblingOverlay cracks) {
            BlockEntityRenderer.super.extractRenderState(block, state, partialTick, camera, cracks);
            state.canvas = new WorldCanvas(state.lightCoords);
            picture.draw(block, partialTick, state.canvas);
        }

        @Override
        public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
            state.canvas.submit(pose, collector, camera);
        }
    }
    *///?} else {
    static <T extends BlockEntity> BlockEntityRendererProvider<T> ofBlock(Picture<? super T> picture) {
        return context -> new OfBlock<>(picture);
    }

    final class OfEntity<T extends Entity> extends EntityRenderer<T> {

        private final Picture<? super T> picture;

        private OfEntity(EntityRendererProvider.Context context, float shadow, Picture<? super T> picture) {
            super(context);
            this.picture = picture;
            this.shadowRadius = shadow;
        }

        @Override
        public void render(T entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers,
                           int light) {
            pose.pushPose();
            picture.draw(entity, partialTick, new WorldCanvas(pose, buffers, light));
            pose.popPose();
            super.render(entity, yaw, partialTick, pose, buffers, light);
        }

        /** Nothing asks for it, because a picture brings its textures along. */
        @Override
        public ResourceLocation getTextureLocation(T entity) {
            return TextureAtlas.LOCATION_BLOCKS;
        }
    }

    record OfBlock<T extends BlockEntity>(Picture<? super T> picture) implements BlockEntityRenderer<T> {
        @Override
        public void render(T block, float partialTick, PoseStack pose, MultiBufferSource buffers, int light,
                           int overlay) {
            pose.pushPose();
            picture.draw(block, partialTick, new WorldCanvas(pose, buffers, light));
            pose.popPose();
        }
    }
    //?}
}
