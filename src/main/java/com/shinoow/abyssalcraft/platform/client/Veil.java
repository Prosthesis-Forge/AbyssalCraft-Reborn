package com.shinoow.abyssalcraft.platform.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.shinoow.abyssalcraft.platform.client.geo.Measure;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.Supplier;

//? if >=26.1 {
/*import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;

import java.util.List;
*///?} else {
import net.minecraft.client.renderer.MultiBufferSource;
//?}

/**
 * Draws the body of a creature again with a shader program. It covers the usual skin where the program wants it to.
 *
 * @param program  one of the programs for skins
 * @param strength handed to the program, from 0 to 1
 */
record Veil<T extends LivingEntity>(Supplier<? extends EntityType<? extends T>> type, String program, Measure<? super T> strength) {

    private static int white(float strength) {
        return Math.round(Math.max(0.0F, Math.min(strength, 1.0F)) * 255.0F) << 24 | 0xFFFFFF;
    }

    //? if >=26.1 {
    /*private static final ContextKey<Float> STRENGTH = new ContextKey<>(ACRef.id("veil"));

    /^* Notes the strength while the game takes down what a creature looks like. ^/
    @SuppressWarnings("unchecked")
    static void note(List<Veil<?>> veils, Entity entity, EntityRenderState state) {
        for (Veil<?> veil : veils) {
            if (veil.type.get() != entity.getType()) continue;
            state.setRenderData(STRENGTH, ((Veil<LivingEntity>) veil).strength.of((LivingEntity) entity, state.partialTick));
        }
    }

    static final class Layer<S extends LivingEntityRenderState, M extends EntityModel<S>> extends RenderLayer<S, M> {

        private final LivingEntityRenderer<?, S, M> renderer;
        private final String program;

        Layer(LivingEntityRenderer<?, S, M> renderer, Veil<?> veil) {
            super(renderer);
            this.renderer = renderer;
            this.program = veil.program;
        }

        @Override
        public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S creature, float yaw, float pitch) {
            Float strength = creature.getRenderData(STRENGTH);
            RenderType type = ShaderCompat.skin(program, renderer.getTextureLocation(creature));
            if (type == null || strength == null || creature.isInvisible) return;
            collector.order(1).submitModel(getParentModel(), creature, pose, type, light, OverlayTexture.NO_OVERLAY, white(strength),
                null, creature.outlineColor/^? if <26.4 {^/, null/^?}^/);
        }
    }
    *///?} else {
    static final class Layer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {

        private final LivingEntityRenderer<T, M> renderer;
        private final Veil<T> veil;

        Layer(LivingEntityRenderer<T, M> renderer, Veil<T> veil) {
            super(renderer);
            this.renderer = renderer;
            this.veil = veil;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, T creature, float steps, float stride,
                           float partialTick, float age, float yaw, float pitch) {
            RenderType type = ShaderCompat.skin(veil.program, renderer.getTextureLocation(creature));
            if (type == null || creature.isInvisible()) return;
            int color = white(veil.strength.of(creature, partialTick));
            getParentModel().renderToBuffer(pose, buffers.getBuffer(type), light, OverlayTexture.NO_OVERLAY,
                /*? if >=1.21 {*//*color*//*?} else {*/1.0F, 1.0F, 1.0F, (color >>> 24) / 255.0F/*?}*/);
        }
    }
    //?}
}
