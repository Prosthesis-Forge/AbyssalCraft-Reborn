package com.shinoow.abyssalcraft.content.creature.client.effect;

import com.shinoow.abyssalcraft.content.creature.client.look.DreadTentacle;
import com.shinoow.abyssalcraft.content.creature.misc.CompassTentacle;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** A tentacle out of the ground whose tip bends to where the compass spell points. */
public final class CompassTentacleRenderer extends EntityRenderer<CompassTentacle> {

    private static final float SCALE = 2.4F;

    public CompassTentacleRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.25F;
    }

    @Override
    public void render(CompassTentacle tentacle, float yaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-tentacle.getYRot()));
        poseStack.scale(SCALE, SCALE, SCALE);
        DreadTentacle.COMPASS.draw(poseStack, buffers, packedLight, tentacle, partialTick);
        poseStack.popPose();
        super.render(tentacle, yaw, partialTick, poseStack, buffers, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(CompassTentacle tentacle) {
        return DreadTentacle.COMPASS.skin();
    }
}
