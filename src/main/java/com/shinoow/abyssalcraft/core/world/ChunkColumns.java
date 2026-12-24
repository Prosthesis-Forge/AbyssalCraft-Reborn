package com.shinoow.abyssalcraft.core.world;

import com.shinoow.abyssalcraft.platform.world.LevelCompat;

import java.util.BitSet;
import java.util.function.Predicate;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

/** Some of the 16 x 16 columns of blocks of a chunk. */
public final class ChunkColumns {

    /** What becomes of a block; null leaves it. */
    public interface Change {
        @Nullable
        BlockState apply(BlockState state, BlockPos pos);
    }

    private final BitSet columns = new BitSet(256);

    public void add(BlockPos pos) {
        columns.set(index(pos.getX(), pos.getZ()));
    }

    private static int index(int x, int z) {
        return (z & 15) << 4 | x & 15;
    }

    /** Whether any of them belongs to the cell of 4 x 4 columns that share a biome. */
    public boolean hasAnyInCell(int quartX, int quartZ) {
        for (int z = 0; z < 4; z++) {
            int start = index(quartX * 4, quartZ * 4 + z);
            int next = columns.nextSetBit(start);
            if (next >= 0 && next < start + 4) return true;
        }
        return false;
    }

    /**
     * Changes the blocks of these columns.
     *
     * @param affected which blocks may change at all; whole sections without them are passed over
     */
    public void change(ServerLevel level, LevelChunk chunk, Predicate<BlockState> affected, Change change) {
        LevelChunkSection[] sections = chunk.getSections();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int index = 0; index < sections.length; index++) {
            LevelChunkSection section = sections[index];
            if (section.hasOnlyAir() || !section.maybeHas(affected)) continue;
            int bottom = LevelCompat.bottom(level) + SectionPos.sectionToBlockCoord(index);
            for (int column = columns.nextSetBit(0); column >= 0; column = columns.nextSetBit(column + 1)) {
                int x = column & 15;
                int z = column >> 4;
                for (int y = 0; y < 16; y++) {
                    BlockState state = section.getBlockState(x, y, z);
                    if (!affected.test(state)) continue;
                    pos.set(chunk.getPos().getMinBlockX() + x, bottom + y, chunk.getPos().getMinBlockZ() + z);
                    BlockState changed = change.apply(state, pos);
                    // Without a word to the neighbours, or half a door would remove the other half.
                    if (changed != null) level.setBlock(pos, changed, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
            }
        }
    }
}
