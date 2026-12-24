package com.shinoow.abyssalcraft.content.creature.client.mob;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import com.shinoow.abyssalcraft.platform.client.ModelRenderCompat;
import com.shinoow.abyssalcraft.content.creature.mob.LegacyHostileMob;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

final class LegacyShadowEyesGeoLayer extends GeoRenderLayer<LegacyHostileMob> {

    private final ResourceLocation texture;

    LegacyShadowEyesGeoLayer(GeoRenderer<LegacyHostileMob> renderer, ResourceLocation texture) {
        super(renderer);
        this.texture = texture;
    }

    @Override
    public void render(PoseStack poseStack, LegacyHostileMob entity, BakedGeoModel bakedModel,
                       RenderType renderType, MultiBufferSource buffers, VertexConsumer buffer,
                       float partialTick, int packedLight, int packedOverlay) {
        if (entity.isInvisible()) return;
        ModelRenderCompat.renderAgain(getRenderer(), bakedModel, entity, poseStack, buffers,
            ModelRenderCompat.eyes(texture), partialTick,
            LightTexture.FULL_BRIGHT, ModelRenderCompat.WHITE);
    }
}