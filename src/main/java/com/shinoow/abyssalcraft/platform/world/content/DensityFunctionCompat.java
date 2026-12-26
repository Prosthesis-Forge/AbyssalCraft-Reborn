package com.shinoow.abyssalcraft.platform.world.content;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import net.minecraft.core.registries.Registries;

//? if >=26.4 {
/*import net.minecraft.util.Interval;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
*///?} else {
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;

import java.lang.ref.WeakReference;
import java.util.IdentityHashMap;
import java.util.Map;
//?}

//? if <1.21 {
import com.mojang.serialization.Codec;
//?}

/** Registers density functions: some that are computed from nothing but the position, and one that only passes others on. */
public final class DensityFunctionCompat {

    private DensityFunctionCompat() {}

    /** The value at a block. */
    @FunctionalInterface
    public interface Shape {
        double at(int x, int y, int z);
    }

    //? if >=1.21 {
    /*public static final ModRegistrar<MapCodec<? extends DensityFunction>> FUNCTIONS =
        ModRegistrar.of(Registries.DENSITY_FUNCTION_TYPE, ModInfo.MOD_ID);
    *///?} else {
    public static final ModRegistrar<Codec<? extends DensityFunction>> FUNCTIONS =
        ModRegistrar.of(Registries.DENSITY_FUNCTION_TYPE, ModInfo.MOD_ID);
    //?}

    /** Registers a function whose values never leave the range from {@code lowest} to {@code highest}. */
    public static void register(String name, double lowest, double highest, Shape shape) {
        FUNCTIONS.register(name, () -> new Function(shape, lowest, highest).codec/*? if <1.21 {*/.codec()/*?}*/);
    }

    /**
     * Registers {@code shared}, which goes around a function that others use more than once. Up to 26.1, the game copies
     * all functions for every chunk and for every height it is asked for, and it copies a function anew wherever it is
     * used. A shared one is copied once, and what it caches is computed once. Later versions share by themselves.
     */
    public static void registerShared() {
        //? if <26.4
        FUNCTIONS.register("shared", () -> Shared.CODEC/*? if <1.21 {*/.codec()/*?}*/);
    }

    //? if >=26.4 {
    /*private static final class Function implements DensityFunction, DensitySampler {
        private final Shape shape;
        private final Interval range;
        private final MapCodec<Function> codec = MapCodec.unit(this);

        private Function(Shape shape, double lowest, double highest) {
            this.shape = shape;
            this.range = Interval.of((float) lowest, (float) highest);
        }

        @Override
        public DensitySampler compileSampler(CompileContext context) {
            return this;
        }

        @Override
        public float sampleValue(SamplerContext context, int x, int y, int z) {
            return (float) shape.at(x, y, z);
        }

        @Override
        public void sampleVolume(SamplerContext context, DensityBuffer values, DensityVolume volume) {
            DensitySampler.sampleVolumeNaive(context, values, volume, this);
        }

        @Override
        public DensityFunction rewriteChildren(DfRewriteRule rule) {
            return this;
        }

        @Override
        public Interval range() {
            return range;
        }

        @Override
        public int domainAxes() {
            return ALL_AXES;
        }

        @Override
        public MapCodec<Function> codec() {
            return codec;
        }
    }
    *///?} else {
    private static final class Function implements DensityFunction.SimpleFunction {
        private final Shape shape;
        private final double lowest;
        private final double highest;
        private final MapCodec<Function> codec = MapCodec.unit(this);
        private final KeyDispatchDataCodec<Function> key = KeyDispatchDataCodec.of(codec);

        private Function(Shape shape, double lowest, double highest) {
            this.shape = shape;
            this.lowest = lowest;
            this.highest = highest;
        }

        @Override
        public double compute(FunctionContext context) {
            return shape.at(context.blockX(), context.blockY(), context.blockZ());
        }

        @Override
        public double minValue() {
            return lowest;
        }

        @Override
        public double maxValue() {
            return highest;
        }

        @Override
        public KeyDispatchDataCodec<Function> codec() {
            return key;
        }
    }

    /** Not a record: a copy is only the same as itself, so the game does not have to compare all that is inside. */
    private static final class Shared implements DensityFunction {
        private static final MapCodec<Shared> CODEC =
            DensityFunction.HOLDER_HELPER_CODEC.fieldOf("argument").xmap(Shared::new, shared -> shared.function);
        private static final KeyDispatchDataCodec<Shared> KEY = KeyDispatchDataCodec.of(CODEC);
        /** What this thread copied last. Chunks are prepared on many threads at once. */
        private static final ThreadLocal<WeakReference<Copies>> LAST = ThreadLocal.withInitial(() -> new WeakReference<>(null));

        /** The copies that a visitor made. */
        private record Copies(Visitor visitor, Map<Shared, DensityFunction> made) {}

        private final DensityFunction function;

        private Shared(DensityFunction function) {
            this.function = function;
        }

        @Override
        public DensityFunction mapAll(Visitor visitor) {
            Copies copies = LAST.get().get();
            if (copies == null || copies.visitor != visitor) {
                copies = new Copies(visitor, new IdentityHashMap<>());
                LAST.set(new WeakReference<>(copies));
            }
            DensityFunction copy = copies.made.get(this);
            if (copy == null) {
                DensityFunction changed = function.mapAll(visitor);
                // The game copies the terrain of a chunk twice. What the second time does not change must stay the same.
                copy = visitor.apply(changed.equals(function) ? this : new Shared(changed));
                copies.made.put(this, copy);
            }
            return copy;
        }

        @Override
        public double compute(FunctionContext context) {
            return function.compute(context);
        }

        @Override
        public void fillArray(double[] values, ContextProvider contexts) {
            function.fillArray(values, contexts);
        }

        @Override
        public double minValue() {
            return function.minValue();
        }

        @Override
        public double maxValue() {
            return function.maxValue();
        }

        @Override
        public KeyDispatchDataCodec<Shared> codec() {
            return KEY;
        }
    }
    //?}
}
