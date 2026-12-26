package com.shinoow.abyssalcraft.content.world.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import java.util.ArrayList;
import java.util.List;

/**
 * The way of a street. It follows the ground, climbs terraces on steps, and crosses gaps on bridges. Where it finds no
 * other side, the rest of a bridge hangs over the edge.
 *
 * @param start the middle of the first row
 */
record Street(BlockPos start, Direction direction, List<Row> rows) {

    /**
     * One step along the street.
     *
     * @param height the height of the surface
     * @param deck   how many layers a bridge has here, 0 on the ground; below 0 it is a broken one, and the further the more
     */
    record Row(int height, int deck) {
        static final Codec<Row> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("height").forGetter(Row::height),
            Codec.INT.optionalFieldOf("deck", 0).forGetter(Row::deck)
        ).apply(instance, Row::new));
    }

    static final Codec<Street> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        BlockPos.CODEC.fieldOf("start").forGetter(Street::start),
        Direction.CODEC.fieldOf("direction").forGetter(Street::direction),
        Row.CODEC.listOf().fieldOf("rows").forGetter(Street::rows)
    ).apply(instance, Street::new));

    /** The street reaches this far to both sides of its middle; a bridge has a rail besides. */
    static final int HALF_WIDTH = 2;
    /** A street fills hollows of this depth; deeper ones it crosses on a bridge. */
    static final int FOUNDATION = 5;

    private static final int SHORTEST = 14;
    private static final int LONGEST_BRIDGE = 26;
    /** The length of what is left of a bridge. */
    private static final int REMAINS = 5;
    /** A greater drop between two rows is an edge, not a slope. */
    private static final int CLIFF = 9;
    /** Every so many rows the height of the ground is asked, which costs time. */
    private static final int STRIDE = 2;
    /** So many rows before and behind decide on the height of a row. */
    private static final int SMOOTHING = 5;

    /** The street from here in one direction, or {@code null} if the ground ends too soon. */
    static Street plan(StructureSite site, BlockPos start, Direction direction, int length) {
        int[] ground = new int[length];
        for (int row = 0; row < length; row++) {
            if (row % STRIDE != 0) ground[row] = ground[row - 1];
            else ground[row] = site.ground(start.getX() + direction.getStepX() * row, start.getZ() + direction.getStepZ() * row).getY();
        }

        int[] way = new int[length];
        int end = 0;
        int last = start.getY();
        while (end < length) {
            int shore = Math.abs(ground[end] - last) <= CLIFF ? end : findShore(ground, end, last);
            if (shore < 0) break;
            for (int row = end; row < shore; row++) way[row] = last + (ground[shore] - last) * (row - end + 1) / (shore - end + 1);
            last = way[shore] = ground[shore];
            end = shore + 1;
        }
        if (end < SHORTEST) return null;

        int[] heights = smooth(way, end, start.getY());
        List<Row> rows = new ArrayList<>();
        for (int row = 0; row < end; row++) rows.add(new Row(heights[row], deck(ground, heights, end, row)));
        if (end < length) {
            for (int row = 1; row <= REMAINS; row++) rows.add(new Row(heights[end - 1], -row));
        }
        return new Street(start, direction, List.copyOf(rows));
    }

    /** The row at which the ground goes on after a gap, about as high as before it, or -1. */
    private static int findShore(int[] ground, int gap, int height) {
        for (int row = gap + 1; row < Math.min(gap + LONGEST_BRIDGE, ground.length - 3); row++) {
            boolean firm = true;
            for (int next = row; next <= row + 3; next++) firm &= Math.abs(ground[next] - height) <= 3 + (row - gap) / 3;
            if (firm) return row;
        }
        return -1;
    }

    /** Steps only where the ground really rises or falls, and never more than one block from row to row. */
    private static int[] smooth(int[] way, int end, int start) {
        int[] heights = new int[end];
        int height = start;
        for (int row = 0; row < end; row++) {
            int first = Math.max(0, row - SMOOTHING);
            int last = Math.min(end - 1, row + SMOOTHING);
            double mean = 0.0D;
            for (int other = first; other <= last; other++) mean += way[other];
            double difference = mean / (last - first + 1) - height;
            if (Math.abs(difference) > 0.75D) height += difference > 0.0D ? 1 : -1;
            heights[row] = height;
        }
        return heights;
    }

    /** The layers of a bridge in this row: it is an arch, thick at both ends. */
    private static int deck(int[] ground, int[] heights, int end, int row) {
        if (!hangs(ground, heights, row)) return 0;
        int first = row;
        int last = row;
        while (first > 0 && hangs(ground, heights, first - 1)) first--;
        while (last < end - 1 && hangs(ground, heights, last + 1)) last++;
        double side = Math.abs((row - first + 0.5D) / (last - first + 1) * 2.0D - 1.0D);
        return 1 + (int) Math.round(FOUNDATION * side * side * side);
    }

    private static boolean hangs(int[] ground, int[] heights, int row) {
        return ground[row] < heights[row] - FOUNDATION;
    }

    /** The middle of a row. */
    BlockPos at(int row) {
        return start.relative(direction, row).atY(rows.get(row).height());
    }

    int length() {
        return rows.size();
    }
}
