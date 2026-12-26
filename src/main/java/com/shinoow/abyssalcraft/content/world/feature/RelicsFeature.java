package com.shinoow.abyssalcraft.content.world.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.Locale;

/** What stands and lies about on the islands of Omothol: rings of leaning monoliths, and colonnades that led somewhere. */
public final class RelicsFeature {

    public enum Form implements StringRepresentable {
        MONOLITHS,
        COLUMNS;

        static final Codec<Form> CODEC = StringRepresentable.fromEnum(Form::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /**
     * @param ground the rock on which they stand; what somebody built stays free
     * @param stone  a slab, or the shaft of a column
     * @param mark   the signs in a slab, or the foot and the head of a column
     * @param litter what lies around them
     */
    public record Settings(Form form, BlockState ground, BlockState stone, BlockState mark, BlockState litter) {
        public static final MapCodec<Settings> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Form.CODEC.fieldOf("form").forGetter(Settings::form),
            BlockState.CODEC.fieldOf("ground").forGetter(Settings::ground),
            BlockState.CODEC.fieldOf("stone").forGetter(Settings::stone),
            BlockState.CODEC.fieldOf("mark").forGetter(Settings::mark),
            BlockState.CODEC.fieldOf("litter").forGetter(Settings::litter)
        ).apply(instance, Settings::new));
    }

    private static final double FULL_TURN = 2.0D * Math.PI;
    /** How deep a slab goes, so that it does not end in the air on a slope. */
    private static final int DEPTH = 3;
    /** How far the ground may rise or fall below one group. */
    private static final int TOLERANCE = 4;
    /** Between two columns. */
    private static final int GAP = 4;

    private final WorldGenLevel level;
    private final RandomSource random;
    private final Settings settings;
    private final Grain grain;

    private RelicsFeature(WorldGenLevel level, RandomSource random, Settings settings) {
        this.level = level;
        this.random = random;
        this.settings = settings;
        this.grain = new Grain(random);
    }

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos origin, Settings settings) {
        RelicsFeature relics = new RelicsFeature(level, random, settings);
        BlockPos middle = relics.settle(origin, 1);
        if (middle == null) return false;
        if (settings.form() == Form.MONOLITHS) relics.monoliths(middle);
        else relics.columns(middle);
        return true;
    }

    /**
     * A slab of stone.
     *
     * @param angle  the side to which its face looks and to which it leans
     * @param lean   0 is upright, a quarter of a turn lies on the ground
     * @param half   half of its width
     * @param broken whether it ends in a break and not in an edge
     */
    private record Slab(double angle, double lean, double length, double half, double thickness, boolean broken) {}

    private void monoliths(BlockPos middle) {
        int count = 3 + random.nextInt(4);
        double radius = between(3.5D, 6.5D);
        double angle = between(0.0D, FULL_TURN);
        boolean tall = random.nextBoolean();
        if (tall) slab(middle, new Slab(angle, between(0.0D, 0.12D), between(10.0D, 15.0D), 1.6D, 0.9D, false));
        for (int stone = 0; stone < count; stone++) {
            double side = angle + (stone + between(-0.2D, 0.2D)) * FULL_TURN / count;
            BlockPos foot = beside(middle, side, radius);
            if (foot == null) continue;
            double length = between(6.0D, tall ? 9.0D : 13.0D);
            double half = between(1.0D, 1.7D);
            if (random.nextInt(3) != 0) {
                slab(foot, new Slab(side, between(-0.12D, 0.38D), length, half, 0.7D, false));
                continue;
            }
            // This one broke; its upper part lies behind it.
            slab(foot, new Slab(side, between(0.0D, 0.2D), length * 0.4D, half, 0.7D, true));
            BlockPos fallen = beside(foot, side, 2.0D);
            if (fallen != null) slab(fallen, new Slab(side, FULL_TURN / 4.0D - 0.08D, length * 0.55D, half, 0.7D, true));
        }
        for (int spot = 0; spot < 30; spot++) litter(beside(middle, between(0.0D, FULL_TURN), between(0.0D, radius)));
    }

    private void slab(BlockPos foot, Slab slab) {
        double sin = Math.sin(slab.lean());
        double cos = Math.cos(slab.lean());
        double x = Math.cos(slab.angle());
        double z = Math.sin(slab.angle());
        int reach = (int) Math.ceil(Math.max(0.0D, sin) * slab.length() + slab.half()) + 2;
        int height = (int) Math.ceil(cos * slab.length()) + 1;
        for (BlockPos pos : BlockPos.betweenClosed(foot.offset(-reach, -DEPTH, -reach), foot.offset(reach, height, reach))) {
            double dx = pos.getX() - foot.getX();
            double dy = pos.getY() - foot.getY();
            double dz = pos.getZ() - foot.getZ();
            double outwards = dx * x + dz * z;
            double along = outwards * sin + dy * cos;
            double through = outwards * cos - dy * sin;
            double across = dz * x - dx * z;
            double end = slab.length() - (slab.broken() ? 1.5D + grain.at(across * 1.3D, 7.0D) * 2.5D : Math.abs(across) * 0.45D);
            if (along < -DEPTH || along > end || Math.abs(across) > slab.half() || Math.abs(through) > slab.thickness()) continue;
            boolean mark = Math.abs(across) < 0.6D && along > 2.0D && along < end - 1.0D && Math.floorMod((int) Math.round(along), 3) == 0;
            Ground.fill(level, pos, mark && random.nextInt(3) != 0 ? settings.mark() : settings.stone());
        }
    }

    private void columns(BlockPos middle) {
        Direction way = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int count = 3 + random.nextInt(3);
        int rows = 1 + random.nextInt(2);
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < count; column++) {
                BlockPos spot = middle.relative(way, column * GAP - (count - 1) * GAP / 2).relative(way.getClockWise(), row * (GAP + 1));
                BlockPos foot = settle(spot, TOLERANCE);
                if (foot != null && random.nextInt(6) != 0) column(foot);
            }
        }
        for (int spot = 0; spot < 12; spot++) litter(beside(middle, between(0.0D, FULL_TURN), between(1.0D, 8.0D)));
    }

    private void column(BlockPos foot) {
        Ground.set(level, foot.below(), settings.mark());
        Ground.fill(level, foot, settings.mark());
        boolean whole = random.nextInt(3) == 0;
        int height = whole ? 6 : 1 + random.nextInt(5);
        for (int y = 1; y <= height; y++) Ground.fill(level, foot.above(y), settings.stone());
        if (whole) Ground.fill(level, foot.above(height + 1), settings.mark());
        if (whole || random.nextBoolean()) return;
        Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        BlockState lying = settings.stone().hasProperty(RotatedPillarBlock.AXIS)
            ? settings.stone().setValue(RotatedPillarBlock.AXIS, side.getAxis()) : settings.stone();
        for (int part = 0; part < 6 - height; part++) {
            BlockPos pos = settle(foot.relative(side, 2 + part), 1);
            if (pos == null) return;
            Ground.fill(level, pos, lying);
        }
    }

    private void litter(BlockPos pos) {
        if (pos == null || !level.isEmptyBlock(pos)) return;
        BlockState state = settings.litter();
        Ground.set(level, pos, state.hasProperty(BlockStateProperties.LAYERS)
            ? state.setValue(BlockStateProperties.LAYERS, 1 + random.nextInt(3)) : state);
    }

    /** The place above the ground at a distance, or {@code null} if the ground is not about as high there. */
    private BlockPos beside(BlockPos middle, double angle, double distance) {
        return settle(middle.offset((int) Math.round(Math.cos(angle) * distance), 0, (int) Math.round(Math.sin(angle) * distance)), TOLERANCE);
    }

    /** The place above the rock in the same column, or {@code null} if there is none so close. */
    private BlockPos settle(BlockPos pos, int reach) {
        BlockPos above = Ground.settle(level, pos, Direction.DOWN, reach);
        return above != null && level.getBlockState(above.below()).is(settings.ground().getBlock()) ? above : null;
    }

    private double between(double least, double most) {
        return least + random.nextDouble() * (most - least);
    }
}
