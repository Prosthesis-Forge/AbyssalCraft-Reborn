package com.shinoow.abyssalcraft.content.ritual;

import java.util.List;
import java.util.OptionalInt;

import com.shinoow.abyssalcraft.core.world.DimensionDataRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** Turns a ring of material blocks into a ritual altar with its pedestals. */
public final class RitualAltarFormation {

    public static final List<BlockPos> PEDESTAL_OFFSETS = List.of(
        new BlockPos(-3, 0, 0), new BlockPos(0, 0, -3),
        new BlockPos(3, 0, 0), new BlockPos(0, 0, 3),
        new BlockPos(-2, 0, 2), new BlockPos(-2, 0, -2),
        new BlockPos(2, 0, 2), new BlockPos(2, 0, -2));

    private RitualAltarFormation() {}

    public static boolean canCreate(Level level, BlockPos center, int bookType) {
        AltarStone stone = AltarStone.of(level.getBlockState(center));
        if (stone == null || bookType < stone.bookType()) return false;
        OptionalInt dimensionBookType = DimensionDataRegistry.instance().ritualBookType(level.dimension());
        if (dimensionBookType.isEmpty() || dimensionBookType.getAsInt() != stone.bookType()) return false;
        return PEDESTAL_OFFSETS.stream().map(offset -> AltarStone.of(level.getBlockState(center.offset(offset))))
            .allMatch(pedestal -> pedestal != null && pedestal.bookType() == stone.bookType());
    }

    /** Shapes the nine blocks, each of which keeps its stone. */
    public static void create(Level level, BlockPos center) {
        if (level.isClientSide()) return;
        shape(level, center, RitualBlocks.RITUAL_ALTAR.get(), AltarStone.of(level.getBlockState(center)));
        for (BlockPos offset : PEDESTAL_OFFSETS) {
            BlockPos pedestal = center.offset(offset);
            shape(level, pedestal, RitualBlocks.RITUAL_PEDESTAL.get(), AltarStone.of(level.getBlockState(pedestal)));
        }
    }

    /** Puts a whole altar of one stone into the world, whatever is there. */
    public static void place(Level level, BlockPos center, AltarStone stone) {
        shape(level, center, RitualBlocks.RITUAL_ALTAR.get(), stone);
        for (BlockPos offset : PEDESTAL_OFFSETS) shape(level, center.offset(offset), RitualBlocks.RITUAL_PEDESTAL.get(), stone);
    }

    private static void shape(Level level, BlockPos pos, Block block, AltarStone stone) {
        level.setBlockAndUpdate(pos, block.defaultBlockState().setValue(AltarStone.PROPERTY, stone));
    }
}
