package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import com.shinoow.abyssalcraft.platform.world.content.GroundedPiece.Bedding;
import com.shinoow.abyssalcraft.platform.world.content.StructureCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.Optional;
import java.util.function.Consumer;

/**
 * The chunk in which a structure may start. Nothing is generated yet: only the shape of the terrain is known, not its
 * grass or sand. Every height costs a column of terrain noise, so roll the dice before asking for one.
 */
record StructureSite(Structure.GenerationContext context) {

    /** So many blocks an estimated difference in height may be wrong. */
    private static final int ROUGH = 4;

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

    StructureTemplate template(String path) {
        return StructureCompat.template(context.structureTemplateManager(), ACRef.id(path));
    }

    Vec3i sizeOf(String template) {
        return template(template).getSize();
    }

    /**
     * Whether a part of the chunk has a biome of the structure. The game asks for the biome only once a place is found,
     * but a biome costs far less than a height.
     */
    boolean hasFittingBiome() {
        return home() != null;
    }

    /** A part of the chunk with a biome of the structure, or null. High in the air the biome is the one of the surface. */
    private BlockPos home() {
        int sky = QuartPos.fromBlock(LevelCompat.top(context.heightAccessor())) - 1;
        int west = QuartPos.fromBlock(chunk().getMinBlockX());
        int north = QuartPos.fromBlock(chunk().getMinBlockZ());
        for (int x = 0; x < 4; x++) {
            for (int z = 0; z < 4; z++) {
                if (context.validBiome().test(StructureCompat.biome(context, west + x, sky, north + z))) {
                    return new BlockPos(QuartPos.toBlock(west + x), QuartPos.toBlock(sky), QuartPos.toBlock(north + z));
                }
            }
        }
        return null;
    }

    /** The biome of the surface in the middle of the chunk. */
    Holder<Biome> biome() {
        return StructureCompat.biome(context, QuartPos.fromBlock(chunk().getMiddleBlockX()),
            QuartPos.fromBlock(LevelCompat.top(context.heightAccessor())) - 1, QuartPos.fromBlock(chunk().getMiddleBlockZ()));
    }

    /** The lowest block of the level. */
    int bottom() {
        return LevelCompat.bottom(context.heightAccessor());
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
        if (ground.getY() < bottom()) return false;
        return ground.getY() >= context.chunkGenerator().getSeaLevel()
            || height(ground.getX(), ground.getZ(), Heightmap.Types.OCEAN_FLOOR_WG) == ground.getY();
    }

    /** Whether a column of the terrain has neither air nor liquid between these two blocks. */
    boolean isRock(BlockPos lowest, BlockPos highest) {
        return StructureCompat.isRock(context, lowest, highest.getY());
    }

    /** Whether the ground is solid here and to all four sides, and differs in height by {@code tolerance} at most. */
    boolean isLevel(BlockPos ground, int radius, int tolerance) {
        return isLevel(ground, radius, radius, tolerance);
    }

    boolean isLevel(BlockPos ground, int halfWidth, int halfLength, int tolerance) {
        return !isSteep(ground, halfWidth, 0, tolerance) && !isSteep(ground, 0, halfLength, tolerance) && isSolid(ground)
            && matches(ground, halfWidth, 0, tolerance) && matches(ground, -halfWidth, 0, tolerance)
            && matches(ground, 0, halfLength, tolerance) && matches(ground, 0, -halfLength, tolerance);
    }

    /** Whether the ground to one of two sides certainly rises or falls more than this. */
    private boolean isSteep(BlockPos centre, int x, int z, int tolerance) {
        return Math.abs(rise(centre, x, z)) > tolerance + ROUGH || Math.abs(rise(centre, -x, -z)) > tolerance + ROUGH;
    }

    /** Whether the ground at this distance certainly lies more than {@code tolerance} blocks lower. */
    boolean fallsAway(BlockPos ground, BlockPos distance, int tolerance) {
        return rise(ground, distance.getX(), distance.getZ()) < -tolerance - ROUGH;
    }

    /** Estimates how much higher the ground is at this distance; 0 if nothing is known. */
    private double rise(BlockPos ground, int x, int z) {
        double rise = StructureCompat.roughHeight(context.randomState(), ground.getX() + x, ground.getZ() + z)
            - StructureCompat.roughHeight(context.randomState(), ground.getX(), ground.getZ());
        return Double.isNaN(rise) ? 0.0D : rise;
    }

    private boolean matches(BlockPos centre, int x, int z, int tolerance) {
        BlockPos ground = ground(centre.getX() + x, centre.getZ() + z);
        return Math.abs(ground.getY() - centre.getY()) <= tolerance && isSolid(ground);
    }

    private int height(int x, int z, Heightmap.Types type) {
        return StructureCompat.height(context.chunkGenerator(), context.randomState(), context.heightAccessor(), x, z, type);
    }

    /**
     * Looks for level ground in the chunk and places a template with its middle on it, turned at random.
     *
     * @param sunkenLayers how many layers of the template lie below the surface
     * @param tolerance    how much the ground may rise or fall below it; the terrain closes the rest
     */
    Optional<Structure.GenerationStub> settle(String template, int sunkenLayers, int attempts, int tolerance) {
        Vec3i size = sizeOf(template);
        int halfWidth = size.getX() / 2;
        int halfLength = size.getZ() / 2;
        Rotation rotation = Rotation.getRandom(random());
        boolean turned = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
        for (int attempt = 0; attempt < attempts; attempt++) {
            BlockPos ground = anywhere();
            if (!isLevel(ground, turned ? halfLength : halfWidth, turned ? halfWidth : halfLength, tolerance)) continue;
            return build(ground, rotation, layout ->
                layout.add(template, -halfWidth, 1 - sunkenLayers, -halfLength, Bedding.GROUND, sunkenLayers));
        }
        return Optional.empty();
    }

    Optional<Structure.GenerationStub> build(BlockPos origin, Rotation rotation, Consumer<StructureLayout> parts) {
        return build(origin, origin, rotation, parts);
    }

    /** Builds at a place that may have another biome than the structure asks for; the chunk still has one that fits. */
    Optional<Structure.GenerationStub> buildNearby(BlockPos origin, Rotation rotation, Consumer<StructureLayout> parts) {
        return build(home(), origin, rotation, parts);
    }

    private Optional<Structure.GenerationStub> build(BlockPos biome, BlockPos origin, Rotation rotation, Consumer<StructureLayout> parts) {
        return Optional.of(new Structure.GenerationStub(biome, builder -> parts.accept(
            new StructureLayout(context.structureTemplateManager(), builder::addPiece, origin, rotation))));
    }
}
