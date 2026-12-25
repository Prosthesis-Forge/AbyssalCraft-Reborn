package com.shinoow.abyssalcraft.platform.client.geo;

/** Computes how a model stands in this frame. */
@FunctionalInterface
public interface Pose<E> {

    void apply(Bones bones, E entity, float partialTick);
}
