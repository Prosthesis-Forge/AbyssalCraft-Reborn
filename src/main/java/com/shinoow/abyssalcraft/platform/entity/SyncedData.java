package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.network.syncher.EntityDataAccessor;

/** Receives the start values of the fields of an entity that the server keeps in step on the clients. */
@FunctionalInterface
public interface SyncedData {

    <T> void define(EntityDataAccessor<T> field, T startValue);
}
