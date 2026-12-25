package com.shinoow.abyssalcraft.content.world.feature;

import com.shinoow.abyssalcraft.content.fluid.ModFluids;
import com.shinoow.abyssalcraft.content.material.Crystals;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;

/**
 * A burnt pit with liquid antimatter at its bottom, a broken rim, and scorched lines that run away from it. In shallow
 * water the rim keeps the pit dry.
 */
public final class AntimatterCraterFeature {

    /** Where the rim ends, in radii of the pit. */
    private static final double RIM = 1.5D;
    /** How much the ground around a crater may rise or fall. */
    private static final int TOLERANCE = 3;
    private static final int WATER_DEPTH = 5;
    private static final int DEPTH = 4;
    private static final List<Block> BURNT = List.of(Blocks.BLACKSTONE, Blocks.BLACKSTONE, Blocks.SMOOTH_BASALT,
        Blocks.SMOOTH_BASALT, Blocks.COBBLED_DEEPSLATE, Blocks.TUFF);

    private final WorldGenLevel level;
    private final RandomSource random;
    private final BlockPos middle;
    private final double radius;
    private final Grain grain;
    /** The height of the liquid, two blocks below the lowest ground or water around the pit. */
    private final int surface;

    private AntimatterCraterFeature(WorldGenLevel level, RandomSource random, BlockPos middle, double radius, int ground) {
        this.level = level;
        this.random = random;
        this.middle = middle;
        this.radius = radius;
        this.grain = new Grain(random);
        this.surface = ground - 3;
    }

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos origin) {
        double radius = 3.5D + random.nextDouble() * 2.5D;
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        for (int side = 0; side < 8; side++) {
            double angle = side * Math.PI / 4.0D;
            BlockPos column = origin.offset(Mth.floor(Math.cos(angle) * radius * RIM), 0, Mth.floor(Math.sin(angle) * radius * RIM));
            int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, column.getX(), column.getZ());
            if (top - level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, column.getX(), column.getZ()) > WATER_DEPTH) return false;
            lowest = Math.min(lowest, top);
            highest = Math.max(highest, top);
        }
        if (highest - lowest > TOLERANCE) return false;
        AntimatterCraterFeature crater = new AntimatterCraterFeature(level, random, origin, radius, lowest);
        crater.digPit();
        crater.scorchLines();
        crater.growCrystals();
        return true;
    }

    private void digPit() {
        int reach = Mth.ceil(radius * RIM) + 1;
        for (int x = -reach; x <= reach; x++) {
            for (int z = -reach; z <= reach; z++) {
                double distance = Math.sqrt(x * x + z * z) / radius + grain.at(x * 0.5D, z * 0.5D) * 0.18D;
                if (distance < 1.0D) digColumn(x, z, distance);
                else if (distance < RIM) raiseRim(x, z, distance);
            }
        }
    }

    private void digColumn(int x, int z, double distance) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int bed = surface - Mth.floor((1.0D - distance * distance) * DEPTH);
        for (int y = top(x, z); y > surface; y--) level.setBlock(at(pos, x, y, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        for (int y = surface; y > bed; y--) level.setBlock(at(pos, x, y, z), ModFluids.ANTIMATTER.block().defaultBlockState(), Block.UPDATE_CLIENTS);
        for (int y = bed; y > bed - 2; y--) burn(at(pos, x, y, z));
    }

    /** The rim holds the liquid; parts of it stand above the ground. */
    private void raiseRim(int x, int z, double distance) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int top = top(x, z);
        double height = (RIM - distance) * 3.0D + grain.at(x * 0.9D + 40.0D, z * 0.9D) * 1.6D;
        for (int y = Math.max(top, surface); y >= surface - DEPTH - 1; y--) {
            at(pos, x, y, z);
            if (y >= top - 1 || !level.getBlockState(pos).isFaceSturdy(level, pos, Direction.UP)) burn(pos);
        }
        for (int y = top + 1; y <= top + height; y++) burn(at(pos, x, y, z));
    }

    /** The ground burnt where antimatter was thrown out of the pit. */
    private void scorchLines() {
        int lines = 5 + random.nextInt(3);
        double angle = random.nextDouble() * Math.PI;
        for (int line = 0; line < lines; line++) {
            angle += (2.0D * Math.PI + random.nextDouble() - 0.5D) / lines;
            double end = radius * (1.8D + random.nextDouble() * 0.7D);
            for (double distance = radius * 1.2D; distance < end; distance += 0.7D) {
                if (random.nextInt(5) == 0) continue;
                int x = Mth.floor(Math.cos(angle) * distance);
                int z = Mth.floor(Math.sin(angle) * distance);
                burnGround(x, z);
                if (random.nextBoolean()) burnGround(x + random.nextInt(3) - 1, z + random.nextInt(3) - 1);
            }
        }
    }

    private void burnGround(int x, int z) {
        BlockPos pos = new BlockPos(middle.getX() + x, ground(x, z), middle.getZ() + z);
        BlockState ground = level.getBlockState(pos);
        if (ground.getFluidState().isEmpty() && ground.isFaceSturdy(level, pos, Direction.UP)) {
            level.setBlock(pos, random.nextInt(3) == 0 ? Blocks.COARSE_DIRT.defaultBlockState() : burnt(), Block.UPDATE_CLIENTS);
        }
    }

    private void growCrystals() {
        BlockState crystal = Crystals.element("coralium").cluster().get().defaultBlockState();
        for (int left = 1 + random.nextInt(3); left > 0; left--) {
            double angle = random.nextDouble() * 2.0D * Math.PI;
            int x = Mth.floor(Math.cos(angle) * radius * 1.25D);
            int z = Mth.floor(Math.sin(angle) * radius * 1.25D);
            BlockPos pos = level.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, middle.offset(x, 0, z));
            if (level.isEmptyBlock(pos)) level.setBlock(pos, crystal, Block.UPDATE_CLIENTS);
        }
    }

    private void burn(BlockPos pos) {
        level.setBlock(pos, burnt(), Block.UPDATE_CLIENTS);
    }

    private BlockState burnt() {
        return BURNT.get(random.nextInt(BURNT.size())).defaultBlockState();
    }

    /** The highest solid block of a column before the crater was made. */
    private int ground(int x, int z) {
        return level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, middle.getX() + x, middle.getZ() + z) - 1;
    }

    /** The highest block of a column before the crater was made, be it ground or water. */
    private int top(int x, int z) {
        return level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, middle.getX() + x, middle.getZ() + z) - 1;
    }

    private BlockPos at(BlockPos.MutableBlockPos pos, int x, int y, int z) {
        return pos.set(middle.getX() + x, y, middle.getZ() + z);
    }
}
