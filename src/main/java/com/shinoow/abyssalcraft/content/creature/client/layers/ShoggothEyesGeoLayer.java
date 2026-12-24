package com.shinoow.abyssalcraft.content.creature.client.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import com.shinoow.abyssalcraft.platform.client.ModelRenderCompat;
import com.shinoow.abyssalcraft.content.creature.client.ShoggothGeoRenderer;
import com.shinoow.abyssalcraft.content.creature.shoggoth.AbstractShoggoth;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public final class ShoggothEyesGeoLayer extends GeoRenderLayer<AbstractShoggoth> {

    public ShoggothEyesGeoLayer(GeoRenderer<AbstractShoggoth> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, AbstractShoggoth entity, BakedGeoModel bakedModel,
                       RenderType renderType, MultiBufferSource buffers, VertexConsumer buffer,
                       float partialTick, int packedLight, int packedOverlay) {
        if (entity.isInvisible()) return;
        ModelRenderCompat.renderAgain(getRenderer(), bakedModel, entity, poseStack, buffers,
            ModelRenderCompat.eyes(ShoggothGeoRenderer.texture(entity.getShoggothType(), true)), partialTick,
            LightTexture.FULL_BRIGHT, ModelRenderCompat.WHITE);
    }
}