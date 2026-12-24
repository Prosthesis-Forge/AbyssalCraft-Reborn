package com.shinoow.abyssalcraft.content.world.structure;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.fluid.ModFluids;
import com.shinoow.abyssalcraft.platform.ACRef;

/**
 * The blocks and chests that turn a vanilla stronghold or mineshaft into one of the mod. A palette holds for the
 * structure that the current thread is placing.
 */
public enum StructurePalette {
    DREADLANDS_MINESHAFT(StructurePalette::dreadwood, Map.of("chests/abandoned_mineshaft", "chests/mineshaft")),
    ABYSSAL_STRONGHOLD(StructurePalette::abyssalStone, Map.of(
        "chests/stronghold_corridor", "chests/stronghold_corridor", "chests/stronghold_crossing", "chests/stronghold_crossing"));

    private static final ThreadLocal<StructurePalette> ACTIVE = new ThreadLocal<>();

    private final String structure = name().toLowerCase(Locale.ROOT);
    private final Consumer<Map<Block, Block>> source;
    private final Map<String, String> chests;
    private volatile Map<Block, Block> blocks;

    StructurePalette(Consumer<Map<Block, Block>> source, Map<String, String> chests) {
        this.source = source;
        this.chests = chests;
    }

    /** Starts a structure of the mod; {@link #end()} must follow. */
    public static void begin(String structure) {
        for (StructurePalette palette : values()) {
            if (palette.structure.equals(structure)) ACTIVE.set(palette);
        }
    }

    public static void end() {
        ACTIVE.remove();
    }

    @Nullable
    public static StructurePalette active() {
        return ACTIVE.get();
    }

    public static BlockState replace(BlockState state) {
        StructurePalette palette = ACTIVE.get();
        if (palette == null) return state;
        Block replacement = palette.blocks().get(state.getBlock());
        return replacement == null ? state : replacement.withPropertiesOf(state);
    }

    public static ResourceLocation replaceChest(ResourceLocation loot) {
        StructurePalette palette = ACTIVE.get();
        String replacement = palette == null ? null : palette.chests.get(loot.getPath());
        return replacement == null ? loot : ACRef.id(replacement);
    }

    private Map<Block, Block> blocks() {
        if (blocks == null) {
            Map<Block, Block> filled = new HashMap<>();
            source.accept(filled);
            blocks = filled;
        }
        return blocks;
    }

    private static void dreadwood(Map<Block, Block> blocks) {
        blocks.put(Blocks.OAK_PLANKS, BaseBlocks.DREADWOOD_PLANKS.get());
        blocks.put(Blocks.DARK_OAK_PLANKS, BaseBlocks.DREADWOOD_PLANKS.get());
        blocks.put(Blocks.OAK_FENCE, BaseBlocks.DREADWOOD_FENCE.get());
        blocks.put(Blocks.DARK_OAK_FENCE, BaseBlocks.DREADWOOD_FENCE.get());
    }

    private static void abyssalStone(Map<Block, Block> blocks) {
        for (Block brick : new Block[] {Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.INFESTED_STONE_BRICKS,
            Blocks.INFESTED_MOSSY_STONE_BRICKS, Blocks.INFESTED_CHISELED_STONE_BRICKS}) {
            blocks.put(brick, BaseBlocks.ABYSSAL_STONE_BRICK.get());
        }
        blocks.put(Blocks.CRACKED_STONE_BRICKS, BaseBlocks.CRACKED_ABYSSAL_STONE_BRICK.get());
        blocks.put(Blocks.INFESTED_CRACKED_STONE_BRICKS, BaseBlocks.CRACKED_ABYSSAL_STONE_BRICK.get());
        blocks.put(Blocks.STONE_BRICK_SLAB, BaseBlocks.ABYSSAL_STONE_BRICK_SLAB.get());
        blocks.put(Blocks.STONE_BRICK_STAIRS, BaseBlocks.ABYSSAL_STONE_BRICK_STAIRS.get());
        blocks.put(Blocks.COBBLESTONE_STAIRS, BaseBlocks.ABYSSAL_COBBLESTONE_STAIRS.get());
        blocks.put(Blocks.IRON_BARS, BaseBlocks.ABYSSAL_STONE_BRICK_FENCE.get());
        blocks.put(Blocks.STONE_BUTTON, BaseBlocks.ABYSSAL_STONE_BUTTON.get());
        blocks.put(Blocks.OAK_DOOR, BaseBlocks.DARKLANDS_OAK_DOOR.get());
        blocks.put(Blocks.OAK_PLANKS, BaseBlocks.DARKLANDS_OAK_PLANKS.get());
        blocks.put(Blocks.LAVA, ModFluids.CORALIUM.block());
    }
}
