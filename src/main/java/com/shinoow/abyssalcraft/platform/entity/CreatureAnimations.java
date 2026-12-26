package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.world.entity.LivingEntity;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

//? if >=26.1 {
/*import com.geckolib.animation.object.LoopType;
import com.geckolib.animation.state.AnimationTest;
*///?} else {
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.animation.AnimationState;
//?}

/**
 * Chooses which animation of its file a creature plays. All files use the same names: {@code misc.idle},
 * {@code move.walk}, {@code move.run}, {@code move.fly} and {@code misc.death}, and those of the moves.
 */
public final class CreatureAnimations {

    /** What a creature does besides walking: an animation, and a number that is another one each time it begins anew. */
    public record Cue(String animation, boolean loops, int count) {}

    /** How a creature gets around, which decides about the animations that its file needs besides {@code misc.idle}. */
    public enum Gait {
        /** Has {@code move.walk} for every speed. */
        WALKS,
        /** Has {@code move.run} besides, for a chase. */
        RUNS,
        /** Has only {@code move.fly}. */
        FLIES
    }

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("misc.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("move.walk");
    private static final RawAnimation RUN = RawAnimation.begin().thenLoop("move.run");
    private static final RawAnimation DIE = RawAnimation.begin().thenPlayAndHold("misc.death");
    private static final RawAnimation FLY = RawAnimation.begin().thenLoop("move.fly");
    private static final RawAnimation STRIKE = RawAnimation.begin().then("attack.strike", /*? if >=26.1 {*//*LoopType*//*?} else {*/Animation.LoopType/*?}*/.PLAY_ONCE);
    private static final float SLOWEST_STEP = 0.05F;
    /** The speed of the legs from which on a creature runs. */
    private static final float RUNNING = 0.55F;
    private static final int BLEND_TICKS = 5;
    private static final int QUICK_BLEND_TICKS = 3;

    private CreatureAnimations() {}

    /** Walks or stands, and strikes with every melee attack. */
    public static <T extends LivingEntity & GeoEntity> void walker(T creature,
                                                                   AnimatableManager.ControllerRegistrar controllers) {
        move(creature, controllers, WALK);
        controllers.add(new AnimationController<>(/*? if <26.1 {*/creature, /*?}*/"strike", 2, state -> {
            AnimationController<?> controller = state./*? if >=26.1 {*//*controller*//*?} else {*/getController/*?}*/();
            boolean striking = state.isCurrentAnimation(STRIKE) && !controller.hasAnimationFinished();
            if (EntityCompat.isSwinging(creature) || striking) return state.setAndContinue(STRIKE);
            controller./*? if >=26.1 {*//*reset*//*?} else {*/forceAnimationReset/*?}*/();
            return PlayState.STOP;
        }));
    }

    public static <T extends LivingEntity & GeoEntity> void flyer(T creature,
                                                                  AnimatableManager.ControllerRegistrar controllers) {
        move(creature, controllers, FLY);
    }

    /**
     * Gets around, and plays what the creature does over that.
     *
     * @param dies whether the file has {@code misc.death}; the look of the creature then has to stay upright
     * @param cue  what the creature does now, or null
     */
    public static <T extends LivingEntity & GeoEntity> void performer(T creature,
                                                                      AnimatableManager.ControllerRegistrar controllers,
                                                                      Gait gait, boolean dies, Supplier<Cue> cue) {
        controllers.add(new AnimationController<>(/*? if <26.1 {*/creature, /*?}*/"move", BLEND_TICKS, state -> {
            if (dies && creature.isDeadOrDying()) return state.setAndContinue(DIE);
            float speed = creature.walkAnimation.speed();
            return state.setAndContinue(gait == Gait.FLIES ? FLY : speed <= SLOWEST_STEP ? IDLE
                : gait == Gait.RUNS && speed > RUNNING ? RUN : WALK);
        }));
        controllers.add(new AnimationController<>(/*? if <26.1 {*/creature, /*?}*/"act", QUICK_BLEND_TICKS, new Acting<>(cue)));
    }

    /** Plays something over everything else, on those bones that its animation moves. It needs a name of its own. */
    public static <T extends LivingEntity & GeoEntity> void over(T creature, AnimatableManager.ControllerRegistrar controllers,
                                                                 String name, Supplier<Cue> cue) {
        controllers.add(new AnimationController<>(/*? if <26.1 {*/creature, /*?}*/name, BLEND_TICKS, new Acting<>(cue)));
    }

    /** Plays each cue from its beginning. */
    private static final class Acting<T extends GeoAnimatable> implements AnimationController.AnimationStateHandler<T> {

        private final Map<String, RawAnimation> animations = new HashMap<>();
        private final Supplier<Cue> cue;
        private int played;

        private Acting(Supplier<Cue> cue) {
            this.cue = cue;
        }

        @Override
        public PlayState handle(/*? if >=26.1 {*//*AnimationTest*//*?} else {*/AnimationState/*?}*/<T> state) {
            Cue now = cue.get();
            if (now == null) return PlayState.STOP;
            if (now.count() != played) {
                played = now.count();
                state./*? if >=26.1 {*//*controller().reset*//*?} else {*/getController().forceAnimationReset/*?}*/();
            }
            return state.setAndContinue(animations.computeIfAbsent(now.animation(), name -> now.loops()
                ? RawAnimation.begin().thenLoop(name) : RawAnimation.begin().thenPlayAndHold(name)));
        }
    }

    private static <T extends LivingEntity & GeoEntity> void move(T creature,
                                                                  AnimatableManager.ControllerRegistrar controllers,
                                                                  RawAnimation moving) {
        controllers.add(new AnimationController<>(/*? if <26.1 {*/creature, /*?}*/"move", BLEND_TICKS, state ->
            state.setAndContinue(creature.walkAnimation.speed() > SLOWEST_STEP ? moving : IDLE)));
    }
}
