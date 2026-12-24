package com.shinoow.abyssalcraft.content.world.darklands;

import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import com.shinoow.abyssalcraft.core.world.ACBiomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.SurfaceRules;
import net.minecraft.world.level.levelgen.VerticalAnchor;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;

/** The ground of the Darklands and of the infested swamp in the Overworld. */
public final class DarklandsSurfaceRules {

    /** The mountains are darkstone throughout from here upwards. */
    private static final int MOUNTAIN_FOOT = 64;

    private DarklandsSurfaceRules() {}

    public static SurfaceRules.RuleSource overworld() {
        SurfaceRules.RuleSource darkstone = state(BaseBlocks.DARKSTONE.get());
        SurfaceRules.RuleSource grass = SurfaceRules.ifTrue(SurfaceRules.ON_FLOOR, SurfaceRules.sequence(
            SurfaceRules.ifTrue(SurfaceRules.waterBlockCheck(-1, 0), state(DecoBlocks.DARKLANDS_GRASS.get())),
            state(Blocks.DIRT)));
        SurfaceRules.RuleSource bareRock = SurfaceRules.ifTrue(SurfaceRules.UNDER_FLOOR, darkstone);
        SurfaceRules.ConditionSource bare = SurfaceRules.noiseCondition(Noises.SURFACE, 0.0D);

        return SurfaceRules.sequence(
            SurfaceRules.ifTrue(SurfaceRules.isBiome(ACBiomes.MOUNTAINS),
                SurfaceRules.ifTrue(SurfaceRules.yBlockCheck(VerticalAnchor.absolute(MOUNTAIN_FOOT), 0), darkstone)),
            // Caves keep the ground of the Overworld.
            SurfaceRules.ifTrue(SurfaceRules.abovePreliminarySurface(), SurfaceRules.sequence(
                SurfaceRules.ifTrue(SurfaceRules.isBiome(ACBiomes.MOUNTAINS), bareRock),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(ACBiomes.HILLS),
                    SurfaceRules.sequence(SurfaceRules.ifTrue(bare, bareRock), grass, bareRock)),
                SurfaceRules.ifTrue(SurfaceRules.isBiome(ACBiomes.DARKLANDS, ACBiomes.FOREST, ACBiomes.PLAINS,
                    ACBiomes.CORALIUM_INFESTED_SWAMP), grass)))
        );
    }

    private static SurfaceRules.RuleSource state(Block block) {
        return SurfaceRules.state(block.defaultBlockState());
    }
}
