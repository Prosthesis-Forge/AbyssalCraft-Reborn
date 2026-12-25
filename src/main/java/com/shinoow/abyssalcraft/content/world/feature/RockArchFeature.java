package com.shinoow.abyssalcraft.content.world.feature;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** An arch of rock: a bridge between the walls of a trench, or a gate that stands on level ground. */
public final class RockArchFeature {

    /** @param vein runs through the rock in bands */
    public record Settings(BlockState rock, BlockState vein) {
        public static final MapCodec<Settings> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BlockState.CODEC.fieldOf("rock").forGetter(Settings::rock),
            BlockState.CODEC.fieldOf("vein").forGetter(Settings::vein)
        ).apply(instance, Settings::new));
    }

    /** The feet are this far from the middle; further out the level is not ready yet. */
    private static final int SHORTEST = 8;
    private static final int LONGEST = 12;
    /** A trench is deeper than this. */
    private static final int TRENCH = 11;
    /** How much the feet may differ in height. */
    private static final int TOLERANCE = 7;
    private static final int[][] LINES = {{1, 0}, {0, 1}, {1, 1}, {1, -1}};

    private final WorldGenLevel level;
    private final Settings settings;
    private final Grain grain;

    private RockArchFeature(WorldGenLevel level, RandomSource random, Settings settings) {
        this.level = level;
        this.settings = settings;
        this.grain = new Grain(random);
    }

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos origin, Settings settings) {
        int turn = random.nextInt(LINES.length);
        for (int index = 0; index < LINES.length; index++) {
            int[] line = LINES[(turn + index) % LINES.length];
            double diagonal = line[0] != 0 && line[1] != 0 ? Math.sqrt(0.5D) : 1.0D;
            for (int distance = SHORTEST; distance <= LONGEST; distance++) {
                int x = (int) Math.round(line[0] * distance * diagonal);
                int z = (int) Math.round(line[1] * distance * diagonal);
                BlockPos one = ground(level, origin.offset(x, 0, z));
                BlockPos two = ground(level, origin.offset(-x, 0, -z));
                if (Math.abs(one.getY() - two.getY()) > TOLERANCE) continue;
                int drop = Math.min(one.getY(), two.getY()) - ground(level, origin).getY();
                boolean bridge = drop >= TRENCH;
                if (!bridge && (distance < SHORTEST + 2 || Math.abs(drop) > 2 || random.nextInt(4) != 0)) continue;
                if (!Ground.carries(level, one) || !Ground.carries(level, two)) continue;
                double rise = bridge ? 1.5D + random.nextInt(3) : distance * (0.7D + 0.4D * random.nextDouble());
                new RockArchFeature(level, random, settings).span(one, two, rise, bridge);
                return true;
            }
        }
        return false;
    }

    private static BlockPos ground(WorldGenLevel level, BlockPos column) {
        return level.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR_WG, column).below();
    }

    private void span(BlockPos from, BlockPos to, double rise, boolean bridge) {
        double length = Math.sqrt(from.distSqr(to));
        int steps = (int) (length + rise) * 2;
        double bend = length * 0.12D * grain.at(3.5D, 8.5D);
        double acrossX = (to.getZ() - from.getZ()) / length;
        double acrossZ = (from.getX() - to.getX()) / length;
        for (int step = 0; step <= steps; step++) {
            double along = (double) step / steps;
            double arc = Math.sin(along * Math.PI);
            // A gate climbs steeply from its feet; a bridge is nearly flat.
            double height = rise * (bridge ? arc : Math.pow(arc, 0.65D));
            double foot = Math.abs(2.0D * along - 1.0D);
            double radius = (bridge ? 1.9D : 1.3D) + (bridge ? 1.6D : 1.4D) * foot * foot * foot;
            lump(from.getX() + (to.getX() - from.getX()) * along + acrossX * bend * arc,
                from.getY() + (to.getY() - from.getY()) * along + height,
                from.getZ() + (to.getZ() - from.getZ()) * along + acrossZ * bend * arc, radius);
        }
    }

    private void lump(double x, double y, double z, double radius) {
        int reach = (int) Math.ceil(radius) + 1;
        BlockPos middle = BlockPos.containing(x, y, z);
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-reach, -reach, -reach), middle.offset(reach, reach, reach))) {
            double dx = pos.getX() - x;
            double dy = pos.getY() - y;
            double dz = pos.getZ() - z;
            double edge = grain.at(pos.getX() * 0.55D + pos.getY() * 0.4D, pos.getZ() * 0.55D - pos.getY() * 0.3D) * 0.7D;
            if (Math.sqrt(dx * dx + dy * dy + dz * dz) + edge <= radius) Ground.fill(level, pos, rock(pos));
        }
    }

    private BlockState rock(BlockPos pos) {
        return grain.at(pos.getY() * 0.5D, (pos.getX() + pos.getZ()) * 0.05D + 50.0D) > 0.45D ? settings.vein() : settings.rock();
    }
}
