package com.shinoow.abyssalcraft.content.creature.client.boss;

import net.minecraft.resources.ResourceLocation;

import com.shinoow.abyssalcraft.content.creature.boss.BossMob;
import com.shinoow.abyssalcraft.platform.ACRef;

import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;

/** Model, texture and animation of Cha'garoth. */
public class ChagarothGeoModel extends GeoModel<BossMob> {

    private static final ResourceLocation MODEL = ACRef.id("geo/entity/chagaroth.geo.json");
    private static final ResourceLocation TEXTURE = ACRef.id("textures/model/boss/chagaroth.png");
    private static final ResourceLocation ANIMATION = ACRef.id("animations/entity/empty.animation.json");

    @Override
    public ResourceLocation getModelResource(BossMob animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(BossMob animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(BossMob animatable) {
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(BossMob animatable, long instanceId, AnimationState<BossMob> animationState) {
        BossAnimations.apply("chagaroth", this::getBone, animatable, animationState.getPartialTick());
    }
}
