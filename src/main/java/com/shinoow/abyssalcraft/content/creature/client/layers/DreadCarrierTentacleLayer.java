package com.shinoow.abyssalcraft.content.creature.client.layers;

import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.content.creature.client.look.DreadTentacle;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;

/** The tentacle on the back of an animal with a vanilla model. The place is in pixels of that model. */
public final class DreadCarrierTentacleLayer<T extends LivingEntity, M extends EntityModel<T>>
        extends RenderLayer<T, M> {

    private final float y;
    private final float z;

    public DreadCarrierTentacleLayer(RenderLayerParent<T, M> parent, float y, float z) {
        super(parent);
        this.y = y / 16.0F;
        this.z = z / 16.0F;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int packedLight, T carrier, float limbSwing,
                       float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw,
                       float headPitch) {
        if (carrier.isInvisible() || !carrier.getType().is(CreatureKinds.DREAD_CARRIERS)) return;
        poseStack.pushPose();
        poseStack.translate(0.0F, y, z);
        DreadTentacle.CARRIED.drawOnPart(poseStack, buffers, packedLight, carrier, partialTick);
        poseStack.popPose();
    }
}
