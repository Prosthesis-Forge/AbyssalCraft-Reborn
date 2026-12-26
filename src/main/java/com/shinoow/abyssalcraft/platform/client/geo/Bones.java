package com.shinoow.abyssalcraft.platform.client.geo;

/**
 * Moves the bones of a model for one frame, on top of its rest pose or running animation. Angles are in radians and
 * have the signs of vanilla model parts: a positive x swings a hanging limb backwards, a positive y turns to the right.
 */
public interface Bones {

    void turn(String bone, float x, float y, float z);

    /** Moves a bone up, in pixels of the model. */
    void raise(String bone, float pixels);

    /** Makes a bone and everything that hangs on it larger or smaller, from its pivot on. */
    void swell(String bone, float factor);

    /** Hides or shows a bone and everything that hangs on it. */
    void hide(String bone, boolean hidden);

    default void turnX(String bone, float angle) {
        turn(bone, angle, 0.0F, 0.0F);
    }

    default void turnY(String bone, float angle) {
        turn(bone, 0.0F, angle, 0.0F);
    }

    default void turnZ(String bone, float angle) {
        turn(bone, 0.0F, 0.0F, angle);
    }
}
