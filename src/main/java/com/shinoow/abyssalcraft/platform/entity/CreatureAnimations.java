package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.world.entity.LivingEntity;

import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animation.Animation;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

/** Chooses which animation of its file a creature plays. All files use the same names. */
public final class CreatureAnimations {

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("misc.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("move.walk");
    private static final RawAnimation FLY = RawAnimation.begin().thenLoop("move.fly");
    private static final RawAnimation STRIKE = RawAnimation.begin().then("attack.strike", Animation.LoopType.PLAY_ONCE);
    private static final float SLOWEST_STEP = 0.05F;
    private static final int BLEND_TICKS = 5;

    private CreatureAnimations() {}

    /** Walks or stands, and strikes with every melee attack. */
    public static <T extends LivingEntity & GeoEntity> void walker(T creature,
                                                                   AnimatableManager.ControllerRegistrar controllers) {
        move(creature, controllers, WALK);
        controllers.add(new AnimationController<>(creature, "strike", 2, state -> {
            AnimationController<T> controller = state.getController();
            boolean striking = state.isCurrentAnimation(STRIKE) && !controller.hasAnimationFinished();
            if (creature.swinging || striking) return state.setAndContinue(STRIKE);
            controller.forceAnimationReset();
            return PlayState.STOP;
        }));
    }

    public static <T extends LivingEntity & GeoEntity> void flyer(T creature,
                                                                  AnimatableManager.ControllerRegistrar controllers) {
        move(creature, controllers, FLY);
    }

    private static <T extends LivingEntity & GeoEntity> void move(T creature,
                                                                  AnimatableManager.ControllerRegistrar controllers,
                                                                  RawAnimation moving) {
        controllers.add(new AnimationController<>(creature, "move", BLEND_TICKS, state ->
            state.setAndContinue(creature.walkAnimation.speed() > SLOWEST_STEP ? moving : IDLE)));
    }
}
