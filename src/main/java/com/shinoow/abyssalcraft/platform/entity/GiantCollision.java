package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;

/** Finds the blocks in the way of a body that is many blocks large. It passes over sections of air as a whole. */
final class GiantCollision {

    private GiantCollision() {}

    /** How far a body gets that wants to move, by the rules of the game for blocks. */
    static Vec3 collide(Entity body, Vec3 wanted) {
        AABB box = body.getBoundingBox();
        List<VoxelShape> obstacles = obstacles(body, box.expandTowards(wanted));
        if (obstacles.isEmpty()) return wanted;
        double y = Shapes.collide(Axis.Y, box, obstacles, wanted.y);
        box = box.move(0.0D, y, 0.0D);
        boolean zFirst = Math.abs(wanted.x) < Math.abs(wanted.z);
        double z = zFirst ? Shapes.collide(Axis.Z, box, obstacles, wanted.z) : 0.0D;
        box = box.move(0.0D, 0.0D, z);
        double x = Shapes.collide(Axis.X, box, obstacles, wanted.x);
        if (!zFirst) z = Shapes.collide(Axis.Z, box.move(x, 0.0D, 0.0D), obstacles, wanted.z);
        return new Vec3(x, y, z);
    }

    private static List<VoxelShape> obstacles(Entity body, AABB area) {
        Level level = body.level();
        CollisionContext context = CollisionContext.of(body);
        List<VoxelShape> obstacles = new ArrayList<>();
        int minX = Mth.floor(area.minX), maxX = Mth.floor(area.maxX);
        // Fences and walls reach into the block above them.
        int minY = Mth.floor(area.minY) - 1, maxY = Mth.floor(area.maxY);
        int minZ = Mth.floor(area.minZ), maxZ = Mth.floor(area.maxZ);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int chunkX = minX >> 4; chunkX <= maxX >> 4; chunkX++) for (int chunkZ = minZ >> 4; chunkZ <= maxZ >> 4; chunkZ++) {
            LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
            if (chunk == null) continue;
            LevelChunkSection[] sections = chunk.getSections();
            for (int sectionY = minY >> 4; sectionY <= maxY >> 4; sectionY++) {
                int index = chunk.getSectionIndexFromSectionY(sectionY);
                if (index < 0 || index >= sections.length || sections[index].hasOnlyAir()) continue;
                LevelChunkSection section = sections[index];
                int bottom = SectionPos.sectionToBlockCoord(sectionY);
                for (int y = Math.max(minY, bottom); y <= Math.min(maxY, bottom + 15); y++) {
                    for (int z = Math.max(minZ, chunkZ << 4); z <= Math.min(maxZ, (chunkZ << 4) + 15); z++) {
                        for (int x = Math.max(minX, chunkX << 4); x <= Math.min(maxX, (chunkX << 4) + 15); x++) {
                            BlockState state = section.getBlockState(x & 15, y & 15, z & 15);
                            if (state.isAir()) continue;
                            VoxelShape shape = state.getCollisionShape(level, pos.set(x, y, z), context);
                            if (shape.isEmpty()) continue;
                            VoxelShape placed = shape.move(x, y, z);
                            if (placed.bounds().intersects(area)) obstacles.add(placed);
                        }
                    }
                }
            }
        }
        return obstacles;
    }
}
