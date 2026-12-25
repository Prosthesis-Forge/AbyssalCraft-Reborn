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
//?}

//? if <1.21 {
import com.mojang.serialization.Codec;
//?}

/** Registers density functions that are computed from nothing but the position. */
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
    //?}
}
