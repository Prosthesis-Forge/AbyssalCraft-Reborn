package com.shinoow.abyssalcraft.platform.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.world.entity.Entity;

/** A model that can be drawn half transparent. */
public abstract class AlphaModelCompat<T extends Entity> extends HierarchicalModel<T> {

    private float alpha = 1.0F;

    public final void setAlpha(float alpha) {
        this.alpha = alpha;
    }

    //? if >=1.21 {
    /*@Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
        root().render(poseStack, consumer, packedLight, packedOverlay,
            Math.round((color >>> 24) * alpha) << 24 | color & 0x00FFFFFF);
    }
    *///?} else {
    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        root().render(poseStack, consumer, packedLight, packedOverlay, red, green, blue, alpha * this.alpha);
    }
    //?}
}
