package com.shinoow.abyssalcraft.content.creature.client.boss;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import com.shinoow.abyssalcraft.content.creature.boss.BossKind;
import com.shinoow.abyssalcraft.content.creature.boss.BossMob;
import com.shinoow.abyssalcraft.core.client.hud.ClientVarsManager;
import com.shinoow.abyssalcraft.platform.client.DeathRayRenderCompat;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public final class BossDeathRayGeoLayer extends GeoRenderLayer<BossMob> {

    public BossDeathRayGeoLayer(GeoRenderer<BossMob> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, BossMob boss, BakedGeoModel bakedModel, RenderType renderType,
                       MultiBufferSource buffers, VertexConsumer buffer, float partialTick,
                       int packedLight, int packedOverlay) {
        if (boss.kind() != BossKind.JZAHAR || boss.getACDeathTime() <= 400) return;

        float progress = (boss.getACDeathTime() + partialTick) / 400.0F;
        poseStack.pushPose();
        poseStack.scale(0.25F, 0.25F, 0.25F);
        int color = ClientVarsManager.get().jzaharDeathColor();
        DeathRayRenderCompat.render(poseStack, buffers, progress, 30,
            color >> 16 & 255, color >> 8 & 255, color & 255, 1.0F, 1.0F, false);
        poseStack.popPose();
    }
}