package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProcessorRule;
import net.minecraft.world.level.levelgen.structure.templatesystem.RandomBlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;

import java.util.ArrayList;
import java.util.List;

/** Which blocks of a template change while it is placed: bricks crack, and every place adds its own ground and plants. */
final class StructureStyles {

    private StructureStyles() {}

    /** @param site a column in the part of the building that is placed now */
    static List<StructureProcessor> of(String template, ServerLevelAccessor level, BlockPos site) {
        if (template.startsWith("graveyard/")) return List.of(GraveyardTheme.of(level).materials());
        if (template.startsWith("chagaroth_lair/")) {
            return List.of(cracking(BaseBlocks.DREADSTONE_BRICK.get(), BaseBlocks.CRACKED_DREADSTONE_BRICK.get(), 0.4F));
        }
        if (template.startsWith("abyssal_stronghold/")) {
            return List.of(cracking(BaseBlocks.ABYSSAL_STONE_BRICK.get(), BaseBlocks.CRACKED_ABYSSAL_STONE_BRICK.get(), 0.2F));
        }
        if (template.startsWith("darklands/")) return List.of(darklands(level, site));
        return List.of();
    }

    /**
     * No two ruins crumble in the same way. The ground between their stones is the ground around them, bare rock too;
     * sand buries what lies on it, and in wet woods moss covers it.
     */
    private static StructureProcessor darklands(ServerLevelAccessor level, BlockPos site) {
        BlockState ground = level.getBlockState(level.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR_WG, site).below());
        Holder<Biome> biome = level.getBiome(site);
        Block loose = BaseBlocks.DARKSTONE_COBBLESTONE_SLAB.get();
        List<ProcessorRule> rules = new ArrayList<>();
        rules.add(sometimes(BaseBlocks.DARKSTONE_BRICK.get(), 0.12F, BaseBlocks.CRACKED_DARKSTONE_BRICK.get()));
        if (ground.is(BlockTags.SAND)) {
            Block sand = ground.getBlock();
            for (Block soil : List.of(DecoBlocks.DARKLANDS_GRASS.get(), Blocks.COARSE_DIRT, Blocks.ROOTED_DIRT, Blocks.GRAVEL)) {
                rules.add(rule(soil, sand));
            }
            rules.add(rule(Blocks.DIRT, Blocks.SANDSTONE));
            rules.add(rule(Blocks.VINE, Blocks.AIR));
            rules.add(sometimes(loose, 0.5F, sand));
            rules.add(sometimes(Blocks.COBBLED_DEEPSLATE, 0.5F, sand));
        } else if (ground.is(BaseBlocks.DARKSTONE.get())) {
            rules.add(rule(DecoBlocks.DARKLANDS_GRASS.get(), BaseBlocks.DARKSTONE_COBBLESTONE.get()));
            for (Block soil : List.of(Blocks.COARSE_DIRT, Blocks.ROOTED_DIRT, Blocks.DIRT)) {
                rules.add(rule(soil, BaseBlocks.DARKSTONE.get()));
            }
        } else {
            if (ground.is(BlockTags.DIRT)) rules.add(rule(DecoBlocks.DARKLANDS_GRASS.get(), ground.getBlock()));
            if (biome.is(BiomeTags.IS_FOREST) || biome.is(Biomes.SWAMP)) {
                rules.add(sometimes(loose, 0.4F, Blocks.MOSS_CARPET));
                rules.add(sometimes(Blocks.COBBLED_DEEPSLATE, 0.3F, Blocks.MOSS_BLOCK));
                rules.add(rule(Blocks.GRAVEL, Blocks.MOSS_BLOCK));
            }
        }
        rules.add(sometimes(loose, 0.2F, Blocks.AIR));
        return new RuleProcessor(rules);
    }

    static StructureProcessor replacing(ProcessorRule... rules) {
        return new RuleProcessor(List.of(rules));
    }

    static ProcessorRule rule(Block from, Block to) {
        return new ProcessorRule(new BlockMatchTest(from), AlwaysTrueTest.INSTANCE, to.defaultBlockState());
    }

    private static ProcessorRule sometimes(Block from, float chance, Block to) {
        return new ProcessorRule(new RandomBlockMatchTest(from, chance), AlwaysTrueTest.INSTANCE, to.defaultBlockState());
    }

    private static StructureProcessor cracking(Block brick, Block cracked, float chance) {
        return replacing(sometimes(brick, chance, cracked));
    }
}
