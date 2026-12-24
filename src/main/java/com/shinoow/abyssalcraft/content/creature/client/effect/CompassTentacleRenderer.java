package com.shinoow.abyssalcraft.content.creature.client.effect;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import com.shinoow.abyssalcraft.platform.client.GeoEntityRendererCompat;
import com.shinoow.abyssalcraft.content.creature.misc.CompassTentacle;

import net.minecraft.client.renderer.entity.EntityRendererProvider;


public final class CompassTentacleRenderer extends GeoEntityRendererCompat<CompassTentacle> {

    public CompassTentacleRenderer(EntityRendererProvider.Context context) {
        super(context, new CompassTentacleGeoModel());
        this.shadowRadius = 0.25F;
    }

    @Override
    protected void place(CompassTentacle entity, PoseStack poseStack) {
        poseStack.translate(0.1F, 1.3F, -0.1F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(entity.getYRot()));
        poseStack.scale(2.4F, 2.4F, 2.4F);
    }
}
