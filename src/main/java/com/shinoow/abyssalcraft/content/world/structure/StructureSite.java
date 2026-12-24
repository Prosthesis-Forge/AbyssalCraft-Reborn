package com.shinoow.abyssalcraft.content.world.structure;

import java.util.Optional;
import java.util.function.Consumer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;

/**
 * The chunk in which a structure may start. Nothing is generated yet: only the shape of the terrain is known, not its
 * grass or sand. Every height costs a column of terrain noise, so roll the dice before asking for one.
 */
record StructureSite(Structure.GenerationContext context) {

    /** Decides whether a structure starts in a chunk, and where. */
    @FunctionalInterface
    interface Finder {
        Optional<Structure.GenerationStub> find(StructureSite site);
    }

    ChunkPos chunk() {
        return context.chunkPos();
    }

    RandomSource random() {
        return context.random();
    }

    Vec3i sizeOf(String template) {
        return context.structureTemplateManager().getOrCreate(ACRef.id(template)).getSize();
    }

    /** The ground in the middle of the chunk. */
    BlockPos middle() {
        return ground(chunk().getMiddleBlockX(), chunk().getMiddleBlockZ());
    }

    /** The ground somewhere in the chunk. */
    BlockPos anywhere() {
        return ground(chunk().getBlockX(random().nextInt(16)), chunk().getBlockZ(random().nextInt(16)));
    }

    /** The ground at most {@code reach} blocks from the middle of the chunk. */
    BlockPos nearMiddle(int reach) {
        return ground(chunk().getMiddleBlockX() + random().nextInt(2 * reach + 1) - reach,
            chunk().getMiddleBlockZ() + random().nextInt(2 * reach + 1) - reach);
    }

    /** The highest block of a column. Below the bottom of the level, there is no ground. */
    BlockPos ground(int x, int z) {
        return new BlockPos(x, height(x, z, Heightmap.Types.WORLD_SURFACE_WG), z);
    }

    boolean isSolid(BlockPos ground) {
        if (ground.getY() < LevelCompat.bottom(context.heightAccessor())) return false;
        return ground.getY() >= context.chunkGenerator().getSeaLevel()
            || height(ground.getX(), ground.getZ(), Heightmap.Types.OCEAN_FLOOR_WG) == ground.getY();
    }

    /** Whether the ground is solid here and to all four sides, and differs in height by {@code tolerance} at most. */
    boolean isLevel(BlockPos ground, int radius, int tolerance) {
        return isLevel(ground, radius, radius, tolerance);
    }

    boolean isLevel(BlockPos ground, int halfWidth, int halfLength, int tolerance) {
        return isSolid(ground)
            && matches(ground, halfWidth, 0, tolerance) && matches(ground, -halfWidth, 0, tolerance)
            && matches(ground, 0, halfLength, tolerance) && matches(ground, 0, -halfLength, tolerance);
    }

    private boolean matches(BlockPos centre, int x, int z, int tolerance) {
        BlockPos ground = ground(centre.getX() + x, centre.getZ() + z);
        return Math.abs(ground.getY() - centre.getY()) <= tolerance && isSolid(ground);
    }

    private int height(int x, int z, Heightmap.Types type) {
        return context.chunkGenerator().getFirstOccupiedHeight(x, z, type, context.heightAccessor(), context.randomState());
    }

    Optional<Structure.GenerationStub> build(BlockPos origin, Rotation rotation, Consumer<StructureLayout> parts) {
        return Optional.of(new Structure.GenerationStub(origin, builder -> parts.accept(
            new StructureLayout(context.structureTemplateManager(), builder::addPiece, origin, rotation))));
    }
}
