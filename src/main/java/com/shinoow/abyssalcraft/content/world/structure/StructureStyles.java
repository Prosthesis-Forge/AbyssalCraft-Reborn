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

    /** Below this temperature it snows. */
    private static final float SNOWY = 0.15F;

    private StructureStyles() {}

    /** @param site a column in the part of the building that is placed now */
    static List<StructureProcessor> of(String template, ServerLevelAccessor level, BlockPos site) {
        if (template.startsWith("graveyard/")) return List.of(graveyard(GraveyardTheme.of(template), level, site));
        if (template.startsWith("shoggoth_lair/")) return List.of(lair(level, site));
        if (template.startsWith("chagaroth_lair/")) {
            return List.of(cracking(BaseBlocks.DREADSTONE_BRICK.get(), BaseBlocks.CRACKED_DREADSTONE_BRICK.get(), 0.15F));
        }
        if (template.startsWith("abyssal_stronghold/") || template.startsWith("abyssal_ruins/")) {
            return List.of(cracking(BaseBlocks.ABYSSAL_STONE_BRICK.get(), BaseBlocks.CRACKED_ABYSSAL_STONE_BRICK.get(), 0.2F));
        }
        if (template.startsWith("darklands/")) return List.of(darklands(level, site));
        return List.of();
    }

    /** What of a building stands in the ground, lies loose on it, or grows there. */
    private record Setting(Block ground, List<Block> soils, Block slab, Block rubble, List<Block> plants) {}

    private static StructureProcessor darklands(ServerLevelAccessor level, BlockPos site) {
        List<ProcessorRule> rules = new ArrayList<>();
        rules.add(sometimes(BaseBlocks.DARKSTONE_BRICK.get(), 0.12F, BaseBlocks.CRACKED_DARKSTONE_BRICK.get()));
        weather(rules, level, site, new Setting(DecoBlocks.DARKLANDS_GRASS.get(),
            List.of(Blocks.COARSE_DIRT, Blocks.ROOTED_DIRT, Blocks.GRAVEL), BaseBlocks.DARKSTONE_COBBLESTONE_SLAB.get(),
            Blocks.COBBLED_DEEPSLATE, List.of(Blocks.VINE)));
        return new RuleProcessor(rules);
    }

    private static StructureProcessor graveyard(GraveyardTheme theme, ServerLevelAccessor level, BlockPos site) {
        List<ProcessorRule> rules = new ArrayList<>();
        rules.add(sometimes(theme.brick(), 0.12F, theme.crackedBrick()));
        if (theme == GraveyardTheme.OVERWORLD) {
            weather(rules, level, site, new Setting(Blocks.GRASS_BLOCK,
                List.of(Blocks.COARSE_DIRT, Blocks.PODZOL, Blocks.ROOTED_DIRT, Blocks.GRAVEL), Blocks.COBBLESTONE_SLAB,
                Blocks.COBBLESTONE, List.of(Blocks.VINE, Blocks.FERN, Blocks.CORNFLOWER, Blocks.AZURE_BLUET,
                    Blocks.OXEYE_DAISY, Blocks.BROWN_MUSHROOM)));
        } else {
            BlockState ground = ground(level, site);
            if (ground.isCollisionShapeFullBlock(level, site)) rules.add(rule(theme.ground(), ground.getBlock()));
        }
        return new RuleProcessor(rules);
    }

    /** The ground at the sinkhole of a lair is that of its surroundings. */
    private static StructureProcessor lair(ServerLevelAccessor level, BlockPos site) {
        BlockState ground = ground(level, site);
        return replacing(rule(Blocks.COARSE_DIRT, ground.isCollisionShapeFullBlock(level, site) && !ground.is(BlockTags.DIRT)
            ? ground.getBlock() : Blocks.COARSE_DIRT));
    }

    private static BlockState ground(ServerLevelAccessor level, BlockPos site) {
        return level.getBlockState(level.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR_WG, site).below());
    }

    /**
     * No two ruins crumble in the same way. The ground between their stones is the ground around them, bare rock too;
     * sand buries what lies on it, moss covers it in wet woods, and nothing green grows in sand or snow.
     */
    private static void weather(List<ProcessorRule> rules, ServerLevelAccessor level, BlockPos site, Setting setting) {
        BlockState ground = ground(level, site);
        Holder<Biome> biome = level.getBiome(site);
        if (ground.is(BlockTags.SAND)) {
            Block sand = ground.getBlock();
            rules.add(rule(setting.ground, sand));
            for (Block soil : setting.soils) rules.add(rule(soil, sand));
            rules.add(rule(Blocks.DIRT, sand == Blocks.RED_SAND ? Blocks.RED_SANDSTONE : Blocks.SANDSTONE));
            rules.add(sometimes(setting.slab, 0.5F, sand));
            rules.add(sometimes(setting.rubble, 0.5F, sand));
        } else if (ground.is(BlockTags.DIRT)) {
            rules.add(rule(setting.ground, ground.getBlock()));
            if (biome.is(BiomeTags.IS_FOREST) || biome.is(Biomes.SWAMP)) {
                rules.add(sometimes(setting.slab, 0.4F, Blocks.MOSS_CARPET));
                rules.add(sometimes(setting.rubble, 0.3F, Blocks.MOSS_BLOCK));
                rules.add(rule(Blocks.GRAVEL, Blocks.MOSS_BLOCK));
            }
        } else if (ground.isCollisionShapeFullBlock(level, site)) {
            boolean darkstone = ground.is(BaseBlocks.DARKSTONE.get());
            rules.add(rule(setting.ground, darkstone ? BaseBlocks.DARKSTONE_COBBLESTONE.get() : ground.getBlock()));
            for (Block soil : setting.soils) if (soil != Blocks.GRAVEL) rules.add(rule(soil, ground.getBlock()));
            rules.add(rule(Blocks.DIRT, ground.getBlock()));
        }
        if (ground.is(BlockTags.SAND) || biome.value().getBaseTemperature() < SNOWY) {
            for (Block plant : setting.plants) rules.add(rule(plant, Blocks.AIR));
        }
        rules.add(sometimes(setting.slab, 0.2F, Blocks.AIR));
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
