package com.shinoow.abyssalcraft.platform.data;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.LevelReader;

import java.util.List;
import java.util.stream.Stream;

/** Registries that belong to a world, such as biomes and damage types. */
public final class RegistryCompat {

    private RegistryCompat() {}

    public static <T> Registry<T> registry(LevelReader level, ResourceKey<? extends Registry<T>> registry) {
        //? if >=26.1 {
        /*return level.registryAccess().lookupOrThrow(registry);
        *///?} else {
        return level.registryAccess().registryOrThrow(registry);
        //?}
    }

    public static <T> Holder<T> holder(LevelReader level, ResourceKey<? extends Registry<T>> registry, ResourceKey<T> key) {
        return holder(registry(level, registry), key);
    }

    /** Fails if there is no such entry. */
    public static <T> Holder<T> holder(Registry<T> registry, ResourceKey<T> key) {
        //? if >=26.1 {
        /*return registry.getOrThrow(key);
        *///?} else {
        return registry.getHolderOrThrow(key);
        //?}
    }

    public static <T> Stream<Holder.Reference<T>> entries(Registry<T> registry) {
        //? if >=26.1 {
        /*return registry.listElements();
        *///?} else {
        return registry.holders();
        //?}
    }

    /** All tags that somebody defines. */
    public static <T> Stream<TagKey<T>> tags(Registry<T> registry) {
        //? if >=26.1 {
        /*return registry.getTags().map(HolderSet.Named::key);
        *///?} else {
        return registry.getTagNames();
        //?}
    }

    /** All entries with the tag, none if nobody defines it. */
    public static <T> List<T> members(Registry<T> registry, TagKey<T> tag) {
        //? if >=26.1 {
        /*return registry.get(tag).stream().flatMap(HolderSet::stream).map(Holder::value).toList();
        *///?} else {
        return registry.getTag(tag).stream().flatMap(HolderSet::stream).map(Holder::value).toList();
        //?}
    }
}
