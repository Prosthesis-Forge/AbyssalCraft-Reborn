package com.shinoow.abyssalcraft.content.creature.client.boss;

import java.util.Map;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import com.shinoow.abyssalcraft.content.creature.boss.BossMob;
import com.shinoow.abyssalcraft.platform.ACRef;

import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.core.animation.AnimationState;

/** Model, texture and animation of J'zahar and Sacthoth. */
public class BossGeoModel extends GeoModel<BossMob> {

    private static final ResourceLocation ANIMATION = ACRef.id("animations/entity/empty.animation.json");

    /** Boss id -> texture (paths are not uniform, so mapped explicitly). */
    private static final Map<String, ResourceLocation> TEXTURES = Map.of(
        "jzahar", ACRef.id("textures/model/boss/jzahar.png"),
        "shadowboss", ACRef.id("textures/model/boss/sacthoth.png"));

    @Override
    public ResourceLocation getModelResource(BossMob animatable) {
        return ACRef.id("geo/entity/" + id(animatable) + ".geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(BossMob animatable) {
        return TEXTURES.getOrDefault(id(animatable), ACRef.id("textures/model/boss/chagaroth.png"));
    }

    @Override
    public ResourceLocation getAnimationResource(BossMob animatable) {
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(BossMob animatable, long instanceId, AnimationState<BossMob> animationState) {
        BossAnimations.apply(id(animatable), this::getBone, animatable, animationState.getPartialTick());
    }

    private static String id(BossMob animatable) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(animatable.getType()).getPath();
    }
}
