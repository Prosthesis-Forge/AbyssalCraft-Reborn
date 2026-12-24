package com.shinoow.abyssalcraft.platform.data;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.LevelReader;

/** Registries that belong to a world, such as biomes and damage types. */
public final class RegistryCompat {

    private RegistryCompat() {}

    public static <T> Registry<T> registry(LevelReader level, ResourceKey<? extends Registry<T>> registry) {
        return level.registryAccess().registryOrThrow(registry);
    }

    public static <T> Holder<T> holder(LevelReader level, ResourceKey<? extends Registry<T>> registry, ResourceKey<T> key) {
        return registry(level, registry).getHolderOrThrow(key);
    }
}
