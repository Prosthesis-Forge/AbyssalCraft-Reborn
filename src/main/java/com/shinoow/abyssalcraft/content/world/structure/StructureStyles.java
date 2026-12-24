package com.shinoow.abyssalcraft.content.world.structure;

import java.util.List;

import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.ProcessorRule;
import net.minecraft.world.level.levelgen.structure.templatesystem.RandomBlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;

/** Which blocks of a template change while it is placed: bricks crack, graveyards take the ground of their dimension. */
final class StructureStyles {

    private StructureStyles() {}

    static List<StructureProcessor> of(String template, ServerLevelAccessor level) {
        if (template.startsWith("graveyard/")) return List.of(GraveyardTheme.of(level).materials());
        if (template.startsWith("chagaroth_lair/")) {
            return List.of(cracking(BaseBlocks.DREADSTONE_BRICK.get(), BaseBlocks.CRACKED_DREADSTONE_BRICK.get(), 0.4F));
        }
        if (template.startsWith("abyssal_stronghold/")) {
            return List.of(cracking(BaseBlocks.ABYSSAL_STONE_BRICK.get(), BaseBlocks.CRACKED_ABYSSAL_STONE_BRICK.get(), 0.2F));
        }
        // These two were laid with care: their cracks are part of the template.
        if (template.startsWith("darklands/") && !template.equals("darklands/circular_shrine")
            && !template.equals("darklands/dark_shrine")) {
            return List.of(cracking(BaseBlocks.DARKSTONE_BRICK.get(), BaseBlocks.CRACKED_DARKSTONE_BRICK.get(), 0.2F));
        }
        return List.of();
    }

    static StructureProcessor replacing(ProcessorRule... rules) {
        return new RuleProcessor(List.of(rules));
    }

    static ProcessorRule rule(Block from, Block to) {
        return new ProcessorRule(new BlockMatchTest(from), AlwaysTrueTest.INSTANCE, to.defaultBlockState());
    }

    private static StructureProcessor cracking(Block brick, Block cracked, float chance) {
        return replacing(new ProcessorRule(new RandomBlockMatchTest(brick, chance), AlwaysTrueTest.INSTANCE,
            cracked.defaultBlockState()));
    }
}
