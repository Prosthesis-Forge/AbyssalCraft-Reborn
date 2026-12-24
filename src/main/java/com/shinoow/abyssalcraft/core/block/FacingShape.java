package com.shinoow.abyssalcraft.core.block;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The shape of a block for each of the four sides that it can face. */
public final class FacingShape {

    private static final double SIZE = 16.0D;

    private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

    /** Takes the box of the block that faces north, in sixteenths of a block. */
    public FacingShape(double x1, double y1, double z1, double x2, double y2, double z2) {
        shapes.put(Direction.NORTH, Block.box(x1, y1, z1, x2, y2, z2));
        shapes.put(Direction.SOUTH, Block.box(SIZE - x2, y1, SIZE - z2, SIZE - x1, y2, SIZE - z1));
        shapes.put(Direction.EAST, Block.box(SIZE - z2, y1, x1, SIZE - z1, y2, x2));
        shapes.put(Direction.WEST, Block.box(z1, y1, SIZE - x2, z2, y2, SIZE - x1));
    }

    public VoxelShape facing(Direction side) {
        return shapes.get(side);
    }
}
