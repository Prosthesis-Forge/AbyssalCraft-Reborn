package com.shinoow.abyssalcraft.content.creature.client.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import com.shinoow.abyssalcraft.content.creature.client.model.DragonModel;
import com.shinoow.abyssalcraft.content.creature.boss.BossKind;
import com.shinoow.abyssalcraft.content.creature.boss.BossMob;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.ModelRenderCompat;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

public final class DragonBossDeathLayer<T extends Mob> extends RenderLayer<T, DragonModel<T>> {

    private static final ResourceLocation EXPLODING =
        ACRef.id("textures/model/boss/dragonboss_exploding.png");
    private static final ResourceLocation BODY =
        ACRef.id("textures/model/boss/dragonboss.png");

    public DragonBossDeathLayer(RenderLayerParent<T, DragonModel<T>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight,
                       T entity, float limbSwing, float limbSwingAmount, float partialTick,
                       float ageInTicks, float netHeadYaw, float headPitch) {
        if (!(entity instanceof BossMob boss) || boss.kind() != BossKind.DRAGON_BOSS
                || boss.getACDeathTime() <= 0) return;

        VertexConsumer exploding = buffers.getBuffer(RenderType.dragonExplosionAlpha(EXPLODING));
        float progress = (boss.getACDeathTime() + partialTick) / 200.0F;
        ModelRenderCompat.render(getParentModel(), poseStack, exploding,
            packedLight, OverlayTexture.NO_OVERLAY, ModelRenderCompat.white(progress));
        VertexConsumer decal = buffers.getBuffer(RenderType.entityDecal(BODY));
        ModelRenderCompat.render(getParentModel(), poseStack, decal,
            packedLight, OverlayTexture.pack(0.0F, false), ModelRenderCompat.WHITE);
    }
}