package com.shinoow.abyssalcraft.platform.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;

import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** Draws a GeckoLib entity that decides itself how its model stands in the world. */
public abstract class GeoEntityRendererCompat<T extends Entity & GeoEntity> extends GeoEntityRenderer<T> {

    protected GeoEntityRendererCompat(EntityRendererProvider.Context context, GeoModel<T> model) {
        super(context, model);
    }

    /** Moves, turns and scales the model, starting at the feet of the entity. */
    protected abstract void place(T entity, PoseStack poseStack);

    //? if >=1.21 {
    /*@Override
    protected final void applyRotations(T entity, PoseStack poseStack, float ageInTicks, float yaw, float partialTick,
                                        float nativeScale) {
        place(entity, poseStack);
    }
    *///?} else {
    @Override
    protected final void applyRotations(T entity, PoseStack poseStack, float ageInTicks, float yaw, float partialTick) {
        place(entity, poseStack);
    }
    //?}
}
