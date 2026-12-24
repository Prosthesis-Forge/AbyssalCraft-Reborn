package com.shinoow.abyssalcraft.content.creature.client.boss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import com.shinoow.abyssalcraft.platform.client.ModelRenderCompat;
import com.shinoow.abyssalcraft.content.creature.boss.BossKind;
import com.shinoow.abyssalcraft.content.creature.boss.BossMob;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.texture.AutoGlowingTexture;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/** The parts of a boss that glow in the dark; Sacthoth glows only as bright as its surroundings. */
public final class BossGlowingGeoLayer extends GeoRenderLayer<BossMob> {

    public BossGlowingGeoLayer(GeoRenderer<BossMob> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, BossMob boss, BakedGeoModel bakedModel, RenderType renderType,
                       MultiBufferSource buffers, VertexConsumer buffer, float partialTick,
                       int packedLight, int packedOverlay) {
        RenderType glowType = AutoGlowingTexture.getRenderType(getTextureResource(boss));
        float alpha = boss.kind() == BossKind.SACTHOTH
            ? boss.getLightLevelDependentMagicValue() : 1.0F;
        ModelRenderCompat.renderAgain(getRenderer(), bakedModel, boss, poseStack, buffers, glowType, partialTick,
            LightTexture.FULL_BRIGHT, ModelRenderCompat.white(alpha));
    }
}
