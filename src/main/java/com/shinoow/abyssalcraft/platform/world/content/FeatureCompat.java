package com.shinoow.abyssalcraft.platform.world.content;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;

//? if >=26.4 {
/*import net.minecraft.world.level.chunk.ChunkGenerator;
*///?} else {
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
//?}

/** Registers the features that need code: each is a method, and its settings are read from its file. */
public final class FeatureCompat {

    /** The settings of a feature that places one kind of block. */
    public static final MapCodec<BlockState> BLOCK = BlockState.CODEC.fieldOf("state");

    private FeatureCompat() {}

    /** Places one feature and says whether it placed anything. */
    @FunctionalInterface
    public interface Placer<S> {
        boolean place(WorldGenLevel level, RandomSource random, BlockPos origin, S settings);
    }

    /** Places one feature that has no settings. */
    @FunctionalInterface
    public interface PlainPlacer {
        boolean place(WorldGenLevel level, RandomSource random, BlockPos origin);
    }

    //? if >=26.4 {
    /*public static final ModRegistrar<MapCodec<? extends Feature>> FEATURES = ModRegistrar.of(Registries.FEATURE_TYPE, ModInfo.MOD_ID);

    public static <S> void register(String name, MapCodec<S> settings, Placer<S> placer) {
        FEATURES.register(name, () -> new Kind<>(settings, placer).codec);
    }

    /^* A feature type. Its codec reads features that know their type and their settings. ^/
    private static final class Kind<S> {
        private final Placer<S> placer;
        private final MapCodec<Configured<S>> codec;

        private Kind(MapCodec<S> settings, Placer<S> placer) {
            this.placer = placer;
            this.codec = settings.xmap(read -> new Configured<>(this, read), Configured::settings);
        }
    }

    private record Configured<S>(Kind<S> kind, S settings) implements Feature {
        @Override
        public MapCodec<Configured<S>> codec() {
            return kind.codec;
        }

        @Override
        public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
            return kind.placer.place(level, random, origin, settings);
        }
    }
    *///?} else {
    public static final ModRegistrar<Feature<?>> FEATURES = ModRegistrar.of(Registries.FEATURE, ModInfo.MOD_ID);

    public static <S> void register(String name, MapCodec<S> settings, Placer<S> placer) {
        FEATURES.register(name, () -> new Kind<>(settings, placer));
    }

    private record Settings<S>(S value) implements FeatureConfiguration {}

    private static final class Kind<S> extends Feature<Settings<S>> {
        private final Placer<S> placer;

        private Kind(MapCodec<S> settings, Placer<S> placer) {
            super(settings.xmap(Settings::new, Settings<S>::value).codec());
            this.placer = placer;
        }

        @Override
        public boolean place(FeaturePlaceContext<Settings<S>> context) {
            return placer.place(context.level(), context.random(), context.origin(), context.config().value());
        }
    }
    //?}

    /** Registers a feature without settings. */
    public static void register(String name, PlainPlacer placer) {
        register(name, MapCodec.unit(true), (level, random, origin, none) -> placer.place(level, random, origin));
    }
}
