package com.shinoow.abyssalcraft.content.creature.client.layers;

import com.mojang.blaze3d.vertex.PoseStack;

import com.shinoow.abyssalcraft.platform.client.ModelRenderCompat;
import com.shinoow.abyssalcraft.content.creature.client.model.DemonSheepModel;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

public final class DemonSheepWoolLayer<T extends Mob> extends RenderLayer<T, DemonSheepModel<T>> {

    private final DemonSheepModel<T> wool;
    private final ResourceLocation texture;

    public DemonSheepWoolLayer(RenderLayerParent<T, DemonSheepModel<T>> parent,
                               DemonSheepModel<T> wool, ResourceLocation texture) {
        super(parent);
        this.wool = wool;
        this.texture = texture;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (entity.isInvisible()) return;
        getParentModel().copyPropertiesTo(wool);
        wool.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
        wool.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        ModelRenderCompat.render(wool, poseStack, buffer.getBuffer(RenderType.entityCutoutNoCull(texture)), packedLight,
            LivingEntityRenderer.getOverlayCoords(entity, 0.0F), ModelRenderCompat.WHITE);
    }
}