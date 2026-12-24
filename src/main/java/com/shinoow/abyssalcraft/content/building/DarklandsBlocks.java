package com.shinoow.abyssalcraft.content.building;

import com.shinoow.abyssalcraft.content.material.OreBlocks;
import com.shinoow.abyssalcraft.core.world.ChunkColumns;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;

/** The blocks of the Darklands and what they are elsewhere. */
public final class DarklandsBlocks {

    private static final Map<Block, Block> CLEANSED = new IdentityHashMap<>();
    private static final Map<Block, Block> CORRUPTED = new IdentityHashMap<>();

    static {
        pair(DecoBlocks.DARKLANDS_GRASS, Blocks.GRASS_BLOCK);
        pair(BaseBlocks.DARKSTONE, Blocks.STONE);
        pair(BaseBlocks.DARKSTONE_SLAB, Blocks.STONE_SLAB);
        pair(BaseBlocks.DARKSTONE_BUTTON, Blocks.STONE_BUTTON);
        pair(BaseBlocks.DARKSTONE_PRESSURE_PLATE, Blocks.STONE_PRESSURE_PLATE);
        pair(BaseBlocks.DARKSTONE_COBBLESTONE, Blocks.COBBLESTONE);
        pair(BaseBlocks.DARKSTONE_COBBLESTONE_SLAB, Blocks.COBBLESTONE_SLAB);
        pair(BaseBlocks.DARKSTONE_COBBLESTONE_STAIRS, Blocks.COBBLESTONE_STAIRS);
        pair(BaseBlocks.DARKSTONE_COBBLESTONE_WALL, Blocks.COBBLESTONE_WALL);
        pair(BaseBlocks.DARKSTONE_BRICK, Blocks.STONE_BRICKS);
        pair(BaseBlocks.CHISELED_DARKSTONE_BRICK, Blocks.CHISELED_STONE_BRICKS);
        pair(BaseBlocks.CRACKED_DARKSTONE_BRICK, Blocks.CRACKED_STONE_BRICKS);
        pair(BaseBlocks.DARKSTONE_BRICK_SLAB, Blocks.STONE_BRICK_SLAB);
        pair(BaseBlocks.DARKSTONE_BRICK_STAIRS, Blocks.STONE_BRICK_STAIRS);
        pair(BaseBlocks.DARKLANDS_OAK_LOG, Blocks.OAK_LOG);
        pair(BaseBlocks.DARKLANDS_OAK_LEAVES, Blocks.OAK_LEAVES);
        pair(BaseBlocks.DARKLANDS_OAK_SAPLING, Blocks.OAK_SAPLING);
        pair(BaseBlocks.DARKLANDS_OAK_PLANKS, Blocks.OAK_PLANKS);
        pair(BaseBlocks.DARKLANDS_OAK_SLAB, Blocks.OAK_SLAB);
        pair(BaseBlocks.DARKLANDS_OAK_STAIRS, Blocks.OAK_STAIRS);
        pair(BaseBlocks.DARKLANDS_OAK_FENCE, Blocks.OAK_FENCE);
        pair(BaseBlocks.DARKLANDS_OAK_FENCE_GATE, Blocks.OAK_FENCE_GATE);
        pair(BaseBlocks.DARKLANDS_OAK_DOOR, Blocks.OAK_DOOR);
        pair(BaseBlocks.DARKLANDS_OAK_BUTTON, Blocks.OAK_BUTTON);
        pair(BaseBlocks.DARKLANDS_OAK_PRESSURE_PLATE, Blocks.OAK_PRESSURE_PLATE);
        CLEANSED.put(BaseBlocks.GLOWING_DARKSTONE_BRICKS.get(), Blocks.CHISELED_STONE_BRICKS);
        CLEANSED.put(OreBlocks.ABYSSALNITE_ORE.get(), Blocks.IRON_ORE);
    }

    private DarklandsBlocks() {}

    private static void pair(Supplier<? extends Block> dark, Block plain) {
        CLEANSED.put(dark.get(), plain);
        CORRUPTED.put(plain, dark.get());
    }

    /** Turns ordinary blocks into those of the Darklands. */
    public static void corrupt(ServerLevel level, LevelChunk chunk, ChunkColumns columns) {
        swap(CORRUPTED, level, chunk, columns);
    }

    /** Turns the blocks of the Darklands into ordinary ones. */
    public static void cleanse(ServerLevel level, LevelChunk chunk, ChunkColumns columns) {
        swap(CLEANSED, level, chunk, columns);
    }

    private static void swap(Map<Block, Block> blocks, ServerLevel level, LevelChunk chunk, ChunkColumns columns) {
        columns.change(level, chunk, state -> blocks.containsKey(state.getBlock()),
            (state, pos) -> blocks.get(state.getBlock()).withPropertiesOf(state));
    }
}
