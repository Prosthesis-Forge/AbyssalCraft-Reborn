package com.shinoow.abyssalcraft.platform.client.geo;

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.core.ModInfo;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;

import net.minecraft.resources.ResourceLocation;

import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

/** A GeckoLib model whose bones are moved by a {@link Pose} after its animation. */
abstract class PosedGeoModel<A extends GeoAnimatable> extends GeoModel<A> implements Bones {

    /** GeckoLib wants an animation file for every model. */
    static final String NO_ANIMATIONS = "empty";

    private final ResourceLocation model;
    private final ResourceLocation animations;
    private final Function<A, ResourceLocation> skin;
    private final Set<String> missing = new HashSet<>();

    PosedGeoModel(String model, String animations, Function<A, ResourceLocation> skin) {
        this.model = geometry(model);
        this.animations = ACRef.id("animations/entity/" + animations + ".animation.json");
        this.skin = skin;
    }

    static ResourceLocation geometry(String model) {
        return ACRef.id("geo/" + model + ".geo.json");
    }

    abstract void pose(A animated, float partialTick);

    @Override
    public ResourceLocation getModelResource(A animated) {
        return model;
    }

    @Override
    public ResourceLocation getTextureResource(A animated) {
        return skin.apply(animated);
    }

    @Override
    public ResourceLocation getAnimationResource(A animated) {
        return animations;
    }

    @Override
    public void setCustomAnimations(A animated, long instanceId, AnimationState<A> state) {
        pose(animated, state.getPartialTick());
    }

    @Override
    public void turn(String name, float x, float y, float z) {
        GeoBone bone = bone(name);
        if (bone == null) return;
        bone.setRotX(bone.getRotX() - x);
        bone.setRotY(bone.getRotY() - y);
        bone.setRotZ(bone.getRotZ() + z);
        // All entities share the bones. A bone that still counts as changed would keep this pose for the next one.
        bone.resetStateChanges();
    }

    @Override
    public void raise(String name, float pixels) {
        GeoBone bone = bone(name);
        if (bone == null) return;
        bone.setPosY(bone.getPosY() + pixels);
        bone.resetStateChanges();
    }

    @Override
    public void hide(String name, boolean hidden) {
        GeoBone bone = bone(name);
        if (bone != null) bone.setHidden(hidden);
    }

    private GeoBone bone(String name) {
        GeoBone bone = getBone(name).orElse(null);
        if (bone == null && missing.add(name)) ModInfo.LOGGER.warn("The model {} has no bone {}", model, name);
        return bone;
    }
}
