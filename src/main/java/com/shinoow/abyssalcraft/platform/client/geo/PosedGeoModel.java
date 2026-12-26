package com.shinoow.abyssalcraft.platform.client.geo;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;

//? if >=26.1 {
/*import com.geckolib.animation.state.BoneSnapshot;
import com.geckolib.cache.GeckoLibResources;
import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
*///?} else {
import software.bernie.geckolib.cache.GeckoLibCache;
import software.bernie.geckolib.core.animation.AnimationState;
//?}

/** A GeckoLib model whose bones are moved by a {@link Pose} after its animation. */
final class PosedGeoModel<A extends GeoAnimatable> extends GeoModel<A> {

    /** GeckoLib wants an animation file for every model. */
    static final String NO_ANIMATIONS = "empty";

    private final ResourceLocation model;
    private final ResourceLocation animations;
    private final Function<? super A, ResourceLocation> skin;
    private final Pose<? super A> pose;
    /** The bones that a pose has asked for in vain. Each is reported once. */
    private final Set<String> missing = new HashSet<>();

    PosedGeoModel(String model, String animations, Function<? super A, ResourceLocation> skin, Pose<? super A> pose) {
        this.model = geometry(model);
        this.animations = /*? if >=26.1 {*//*ACRef.id("entity/" + animations)*//*?} else {*/ACRef.id("animations/entity/" + animations + ".animation.json")/*?}*/;
        this.skin = skin;
        this.pose = pose;
    }

    static ResourceLocation geometry(String model) {
        return /*? if >=26.1 {*//*ACRef.id(model)*//*?} else {*/ACRef.id("geo/" + model + ".geo.json")/*?}*/;
    }

    /** One bone of any model, in its rest pose, or null. */
    @Nullable
    static GeoBone bone(ResourceLocation model, String name) {
        //? if >=26.1 {
        /*BakedGeoModel baked = GeckoLibResources.getBakedModels().getModel(model);
        *///?} else {
        BakedGeoModel baked = GeckoLibCache.getBakedModels().get(model);
        //?}
        return baked == null ? null : baked.getBone(name).orElse(null);
    }

    /** One bone of this model, or null. */
    @Nullable
    GeoBone bone(String name) {
        return bone(model, name);
    }

    @Override
    public ResourceLocation getAnimationResource(A animated) {
        return animations;
    }

    private void reportMissing(String bone) {
        if (missing.add(bone)) ModInfo.LOGGER.warn("The model {} has no bone {}", model, bone);
    }

    //? if >=26.1 {
    /*private static final DataTicket<ResourceLocation> SKIN =
        DataTickets.create("abyssalcraft_skin", ResourceLocation.class);
    private static final DataTicket<Moves> MOVES = DataTickets.create("abyssalcraft_moves", Moves.class);

    @Override
    public ResourceLocation getModelResource(GeoRenderState state) {
        return model;
    }

    @Override
    public ResourceLocation getTextureResource(GeoRenderState state) {
        return state.getGeckolibData(SKIN);
    }

    @Override
    public void addAdditionalStateData(A animated, @Nullable Object related, GeoRenderState state) {
        Moves moves = new Moves(new ArrayList<>());
        pose.apply(moves, animated, state.getOrDefaultGeckolibData(DataTickets.PARTIAL_TICK, 1.0F));
        state.addGeckolibData(SKIN, skin.apply(animated));
        state.addGeckolibData(MOVES, moves);
    }

    /^* Takes the pose that was computed for the state. ^/
    void pose(GeoRenderState state, BoneSnapshots bones) {
        Moves moves = state.getGeckolibData(MOVES);
        if (moves == null) return;
        for (Move move : moves.all()) {
            bones.get(move.bone()).ifPresentOrElse(move.change(), () -> reportMissing(move.bone()));
        }
    }

    private record Move(String bone, Consumer<BoneSnapshot> change) {}

    /^* Remembers a pose until the bones are drawn. ^/
    private record Moves(List<Move> all) implements Bones {

        @Override
        public void turn(String name, float x, float y, float z) {
            all.add(new Move(name, bone -> bone.setRotation(bone.getRotX() - x, bone.getRotY() - y, bone.getRotZ() + z)));
        }

        @Override
        public void raise(String name, float pixels) {
            all.add(new Move(name, bone -> bone.setTranslateY(bone.getTranslateY() + pixels)));
        }

        @Override
        public void swell(String name, float factor) {
            all.add(new Move(name, bone -> bone.setScale(bone.getScaleX() * factor, bone.getScaleY() * factor, bone.getScaleZ() * factor)));
        }

        @Override
        public void hide(String name, boolean hidden) {
            all.add(new Move(name, bone -> bone.skipRender(hidden).skipChildrenRender(hidden)));
        }
    }
    *///?} else {
    private final Bones bones = new Bones() {
        @Override
        public void turn(String name, float x, float y, float z) {
            GeoBone bone = known(name);
            if (bone == null) return;
            bone.setRotX(bone.getRotX() - x);
            bone.setRotY(bone.getRotY() - y);
            bone.setRotZ(bone.getRotZ() + z);
            // All entities share the bones. A bone that still counts as changed would keep this pose for the next one.
            bone.resetStateChanges();
        }

        @Override
        public void raise(String name, float pixels) {
            GeoBone bone = known(name);
            if (bone == null) return;
            bone.setPosY(bone.getPosY() + pixels);
            bone.resetStateChanges();
        }

        @Override
        public void swell(String name, float factor) {
            GeoBone bone = known(name);
            if (bone == null) return;
            bone.setScaleX(bone.getScaleX() * factor);
            bone.setScaleY(bone.getScaleY() * factor);
            bone.setScaleZ(bone.getScaleZ() * factor);
            bone.resetStateChanges();
        }

        @Override
        public void hide(String name, boolean hidden) {
            GeoBone bone = known(name);
            if (bone != null) bone.setHidden(hidden);
        }

        private GeoBone known(String name) {
            GeoBone bone = getBone(name).orElse(null);
            if (bone == null) reportMissing(name);
            return bone;
        }
    };

    @Override
    public ResourceLocation getModelResource(A animated) {
        return model;
    }

    @Override
    public ResourceLocation getTextureResource(A animated) {
        return skin.apply(animated);
    }

    @Override
    public void setCustomAnimations(A animated, long instanceId, AnimationState<A> state) {
        pose.apply(bones, animated, state.getPartialTick());
    }
    //?}
}
