package com.shinoow.abyssalcraft.content.world.darklands;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import com.shinoow.abyssalcraft.core.world.ACBiomes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.placement.CaveSurface;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

/** The ground of the Darklands and of the infested swamp in the Overworld. */
public final class DarklandsSurfaceRules {

    /** The mountains are darkstone from here upwards. */
    private static final int MOUNTAIN_FOOT = 64;
    /** Thin layers of deepslate in the mountains, and layers of darkstone in the stone below them. */
    private static final int[] LAYERS_IN_MOUNTAINS = {72, 85, 93, 108, 121, 129, 146, 163, 172, 190};
    private static final int[] LAYERS_BELOW = {57, 50, 38, 29, 14, 1};

    private DarklandsSurfaceRules() {}

    /** @param biomes the condition that a position lies in one of several biomes */
    public static SurfaceRules.RuleSource overworld(Function<List<ResourceKey<Biome>>, SurfaceRules.ConditionSource> biomes) {
        SurfaceRules.RuleSource darkstone = state(BaseBlocks.DARKSTONE.get());
        SurfaceRules.RuleSource grass = SurfaceRules.ifTrue(ground(false), SurfaceRules.sequence(
            SurfaceRules.ifTrue(SurfaceRules.waterBlockCheck(-1, 0), state(DecoBlocks.DARKLANDS_GRASS.get())),
            state(Blocks.DIRT)));
        SurfaceRules.RuleSource bareRock = SurfaceRules.ifTrue(ground(true), darkstone);
        SurfaceRules.ConditionSource bare = SurfaceRules.noiseCondition(Noises.SURFACE, 0.0D);

        return SurfaceRules.sequence(
            SurfaceRules.ifTrue(biomes.apply(List.of(ACBiomes.MOUNTAINS)), SurfaceRules.sequence(
                SurfaceRules.ifTrue(above(MOUNTAIN_FOOT, 0),
                    SurfaceRules.sequence(layers(Blocks.DEEPSLATE, 2, LAYERS_IN_MOUNTAINS), darkstone)),
                layers(BaseBlocks.DARKSTONE.get(), 3, LAYERS_BELOW))),
            // Caves keep the ground of the Overworld.
            SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(), SurfaceRules.sequence(
                SurfaceRules.ifTrue(biomes.apply(List.of(ACBiomes.MOUNTAINS)), bareRock),
                SurfaceRules.ifTrue(biomes.apply(List.of(ACBiomes.HILLS)),
                    SurfaceRules.sequence(SurfaceRules.ifTrue(bare, bareRock), grass, bareRock)),
                SurfaceRules.ifTrue(biomes.apply(List.of(ACBiomes.DARKLANDS, ACBiomes.FOREST, ACBiomes.PLAINS,
                    ACBiomes.CORALIUM_INFESTED_SWAMP)), grass)))
        );
    }

    /** Layers that go up and down with the thickness of the soil. */
    private static SurfaceRules.RuleSource layers(Block block, int thickness, int... heights) {
        return SurfaceRules.sequence(Arrays.stream(heights).mapToObj(height -> SurfaceRules.ifTrue(above(height, 1),
                SurfaceRules.ifTrue(SurfaceRules.not(above(height + thickness, 1)), state(block))))
            .toArray(SurfaceRules.RuleSource[]::new));
    }

    private static SurfaceRules.ConditionSource above(int height, int waves) {
        return SurfaceRules.yBlockCheck(VerticalAnchor.absolute(height), waves);
    }

    /** The top layer of the ground, or all of its soft layers. */
    private static SurfaceRules.ConditionSource ground(boolean deep) {
        return SurfaceRules.stoneDepthCheck(0, deep, CaveSurface.FLOOR);
    }

    private static SurfaceRules.RuleSource state(Block block) {
        return SurfaceRules.state(block.defaultBlockState());
    }
}
