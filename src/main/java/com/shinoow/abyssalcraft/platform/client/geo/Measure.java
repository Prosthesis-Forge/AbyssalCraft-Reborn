package com.shinoow.abyssalcraft.platform.client.geo;

/** A number that belongs to an entity in this frame, such as its size or opacity. */
@FunctionalInterface
public interface Measure<E> {

    float of(E entity, float partialTick);
}
