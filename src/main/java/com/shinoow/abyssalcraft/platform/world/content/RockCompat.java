package com.shinoow.abyssalcraft.platform.world.content;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.mixin.world.RockContextAccessor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

//? if >=26.4 {
/*import net.minecraft.world.level.levelgen.material.MaterialRuleContext;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;
import net.minecraft.world.level.levelgen.material.rule.RuleEvaluator;
*///?} else {
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.SurfaceRules;
//?}

/**
 * A surface rule for all the rock of a dimension: a rule for its bottom, one for what covers it, and in between layers of
 * other rock, which rise and fall a little with the depth of the soil. The rules of the game can do the same, but they ask
 * all their questions about every block of the ground, which takes a quarter of the time of a new chunk.
 *
 * @param <R> what the game calls a surface rule
 * @param bottom asked for the blocks below the height {@code reach}
 * @param cover  asked for the blocks that are at most {@code reach} blocks below an open space
 */
public record RockCompat<R>(Optional<Part<R>> bottom, Part<R> cover, List<Layer> layers) {

    private static final String NAME = "rock";

    private record Part<R>(int reach, R rule) {

        private static <R> Codec<Part<R>> codec(Codec<R> rule) {
            return RecordCodecBuilder.create(part -> part.group(
                Codec.INT.fieldOf("reach").forGetter(Part::reach),
                rule.fieldOf("rule").forGetter(Part::rule)
            ).apply(part, Part::new));
        }
    }

    /** Layers from the block {@code from} on, {@code thickness} blocks high. */
    private record Layer(int from, int thickness, Block block) {
        private static final Codec<Layer> CODEC = RecordCodecBuilder.create(layer -> layer.group(
            Codec.INT.fieldOf("from").forGetter(Layer::from),
            Codec.INT.fieldOf("thickness").forGetter(Layer::thickness),
            BuiltInRegistries.BLOCK.byNameCodec().fieldOf("block").forGetter(Layer::block)
        ).apply(layer, Layer::new));
    }

    /** A rule that is ready for a chunk. It gives {@code null} where the ground stays as it is. */
    @FunctionalInterface
    private interface Asked {
        BlockState at(int x, int y, int z);
    }

    private static <R> MapCodec<RockCompat<R>> codec(Codec<R> rule) {
        return RecordCodecBuilder.mapCodec(rock -> rock.group(
            Part.codec(rule).optionalFieldOf("bottom").forGetter(RockCompat::bottom),
            Part.codec(rule).fieldOf("cover").forGetter(RockCompat::cover),
            Layer.CODEC.listOf().fieldOf("layers").forGetter(RockCompat::layers)
        ).apply(rock, RockCompat::new));
    }

    private Asked prepare(Object context, Function<R, Asked> rules) {
        RockContextAccessor block = (RockContextAccessor) context;
        int bottomReach = bottom.map(Part::reach).orElse(Integer.MIN_VALUE);
        Asked bottomRule = bottom.map(Part::rule).map(rules).orElse(null);
        int coverReach = cover.reach();
        Asked coverRule = rules.apply(cover.rule());
        int lowest = layers.stream().mapToInt(Layer::from).min().orElse(0);
        BlockState[] rock = column(lowest);
        return (x, y, z) -> {
            BlockState state = y < bottomReach ? bottomRule.at(x, y, z) : null;
            if (state == null && block.abyssalcraft$stoneDepthAbove() <= coverReach) state = coverRule.at(x, y, z);
            if (state != null) return state;
            int height = y - lowest - block.abyssalcraft$surfaceDepth();
            return height >= 0 && height < rock.length ? rock[height] : null;
        };
    }

    /** The rock at every height, beginning with the lowest layer. */
    private BlockState[] column(int lowest) {
        BlockState[] rock = new BlockState[layers.stream().mapToInt(layer -> layer.from() + layer.thickness() - lowest).max().orElse(0)];
        for (Layer layer : layers) {
            for (int y = 0; y < layer.thickness(); y++) rock[layer.from() - lowest + y] = layer.block().defaultBlockState();
        }
        return rock;
    }

    //? if >=26.4 {
    /*public static final ModRegistrar<MapCodec<? extends MaterialRule>> RULES =
        ModRegistrar.of(Registries.MATERIAL_RULE_TYPE, ModInfo.MOD_ID);

    static {
        RULES.register(NAME, () -> Rule.CODEC);
    }

    private record Rule(RockCompat<MaterialRule> rock) implements MaterialRule {
        private static final MapCodec<Rule> CODEC = RockCompat.codec(MaterialRule.CODEC).xmap(Rule::new, Rule::rock);

        @Override
        public RuleEvaluator compile(MaterialRuleContext context) {
            return rock.prepare(context, rule -> rule.compile(context)::tryApply)::at;
        }

        @Override
        public MapCodec<Rule> codec() {
            return CODEC;
        }
    }
    *///?} else {
    //? if >=1.21 {
    /*public static final ModRegistrar<MapCodec<? extends SurfaceRules.RuleSource>> RULES =
        ModRegistrar.of(Registries.MATERIAL_RULE, ModInfo.MOD_ID);
    *///?} else {
    public static final ModRegistrar<Codec<? extends SurfaceRules.RuleSource>> RULES =
        ModRegistrar.of(Registries.MATERIAL_RULE, ModInfo.MOD_ID);
    //?}

    static {
        RULES.register(NAME, () -> Rules.Rule.CODEC/*? if <1.21 {*/.codec()/*?}*/);
    }

    /** Only its own kind may use the parts of a surface rule. */
    private static final class Rules extends SurfaceRules {

        private record Rule(RockCompat<RuleSource> rock) implements RuleSource {
            private static final MapCodec<Rule> CODEC = RockCompat.codec(RuleSource.CODEC).xmap(Rule::new, Rule::rock);
            private static final KeyDispatchDataCodec<Rule> KEY = KeyDispatchDataCodec.of(CODEC);

            @Override
            public SurfaceRule apply(Context context) {
                return rock.prepare(context, rule -> rule.apply(context)::tryApply)::at;
            }

            @Override
            public KeyDispatchDataCodec<Rule> codec() {
                return KEY;
            }
        }
    }
    //?}
}
