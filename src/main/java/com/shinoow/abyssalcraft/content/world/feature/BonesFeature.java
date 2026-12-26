package com.shinoow.abyssalcraft.content.world.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Bones that are far too large: horns that break through the rock and bend over, ribs in pairs, and heaps of remains. */
public final class BonesFeature {

    public enum Form implements StringRepresentable {
        /** A horn with smaller ones beside it. They are rock at their feet and bone at their ends. */
        HORNS,
        /** The chest of something that lies in the ground. */
        RIBS,
        HEAP;

        static final Codec<Form> CODEC = StringRepresentable.fromEnum(Form::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /**
     * @param rock  the foot of a horn
     * @param vein  runs through the rock in bands
     * @param decay lies on the ground between ribs and below a heap
     */
    public record Settings(Form form, BlockState rock, BlockState vein, BlockState decay) {
        public static final MapCodec<Settings> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Form.CODEC.fieldOf("form").forGetter(Settings::form),
            BlockState.CODEC.fieldOf("rock").forGetter(Settings::rock),
            BlockState.CODEC.fieldOf("vein").forGetter(Settings::vein),
            BlockState.CODEC.fieldOf("decay").forGetter(Settings::decay)
        ).apply(instance, Settings::new));
    }

    private static final double FULL_TURN = 2.0D * Math.PI;
    private static final double STEP = 0.35D;
    /** How deep the foot of a horn goes, so that it does not end in the air on a slope. */
    private static final int DEPTH = 3;
    /** How far the ground may rise or fall below one group. */
    private static final int TOLERANCE = 4;
    /** Between two pairs of ribs. */
    private static final double GAP = 3.0D;

    private final WorldGenLevel level;
    private final RandomSource random;
    private final Settings settings;
    private final Grain grain;

    private BonesFeature(WorldGenLevel level, RandomSource random, Settings settings) {
        this.level = level;
        this.random = random;
        this.settings = settings;
        this.grain = new Grain(random);
    }

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos origin, Settings settings) {
        BlockPos middle = Ground.settle(level, origin, Direction.DOWN, 1);
        if (middle == null) return false;
        BonesFeature bones = new BonesFeature(level, random, settings);
        return switch (settings.form()) {
            case HORNS -> bones.horns(middle);
            case RIBS -> bones.ribs(middle);
            case HEAP -> bones.heap(middle);
        };
    }

    /**
     * How a horn grows.
     *
     * @param angle  the side to which it bends
     * @param tilt   how far it leans at its foot; 0 is upright
     * @param bend   how much further it leans at its end
     * @param bare   the part of its length that is rock
     */
    private record Shape(double angle, double tilt, double bend, double length, double thickness, double bare) {}

    private boolean horns(BlockPos middle) {
        double length = between(8.0D, 16.0D);
        double angle = between(0.0D, FULL_TURN);
        horn(middle, new Shape(angle, between(0.05D, 0.3D), between(1.0D, 1.7D), length, 1.1D + length * 0.09D, 0.38D));
        int others = 1 + random.nextInt(4);
        for (int other = 0; other < others; other++) {
            double side = angle + (other % 2 == 0 ? 0.25D : 0.75D) * FULL_TURN;
            double small = length * between(0.3D, 0.6D);
            BlockPos foot = beside(middle, side, between(3.0D, 5.5D));
            if (foot != null) {
                horn(foot, new Shape(angle + between(-0.7D, 0.7D), 0.15D, between(0.9D, 1.6D), small, 0.8D + small * 0.08D, 0.38D));
            }
        }
        return true;
    }

    private boolean ribs(BlockPos middle) {
        double angle = between(0.0D, FULL_TURN);
        double size = between(5.0D, 7.5D);
        int pairs = 4 + random.nextInt(2);
        List<BlockPos> feet = new ArrayList<>();
        List<Shape> shapes = new ArrayList<>();
        for (int pair = 0; pair < pairs; pair++) {
            double part = 1.0D - 0.9D * Math.pow(Math.abs(pair - (pairs - 1) * 0.4D) / pairs, 1.5D);
            BlockPos spine = middle.offset(at(angle, (pair - (pairs - 1) / 2.0D) * GAP));
            for (int side = -1; side <= 1; side += 2) {
                double outwards = angle + side * FULL_TURN / 4.0D;
                BlockPos foot = beside(spine, outwards, size * part * 0.72D);
                if (foot == null) return false;
                if (random.nextInt(8) == 0) continue;
                // Some of them broke off.
                double length = size * part * (random.nextInt(4) == 0 ? 0.9D : 1.75D);
                feet.add(foot);
                shapes.add(new Shape(outwards + FULL_TURN / 2.0D, -0.35D, 1.9D, length, 0.95D, 0.0D));
            }
        }
        for (int index = 0; index < feet.size(); index++) horn(feet.get(index), shapes.get(index));

        double half = pairs * GAP / 2.0D;
        for (double along = -half - 1.0D; along <= half + 2.0D; along += 0.5D) {
            BlockPos spine = beside(middle, angle, along);
            if (spine != null && random.nextInt(5) != 0) Ground.set(level, spine.below(), bone(axis(angle)));
        }
        for (int spot = 0; spot < 26; spot++) {
            BlockPos ground = beside(middle.offset(at(angle, between(-half, half))), angle + FULL_TURN / 4.0D, between(-0.6D, 0.6D) * size);
            if (ground != null && !level.getBlockState(ground.below()).is(Blocks.BONE_BLOCK)) Ground.set(level, ground.below(), settings.decay());
        }
        return true;
    }

    private boolean heap(BlockPos middle) {
        double radius = between(2.2D, 3.6D);
        double height = between(1.3D, 2.4D);
        int reach = (int) Math.ceil(radius) + 1;
        for (int x = -reach; x <= reach; x++) {
            for (int z = -reach; z <= reach; z++) {
                double inside = 1.0D - Math.hypot(x, z) / radius + grain.at(x * 0.7D, z * 0.7D) * 0.35D;
                BlockPos bottom = Ground.settle(level, middle.offset(x, 0, z), Direction.DOWN, TOLERANCE);
                if (inside < 0.0D || bottom == null) continue;
                Ground.set(level, bottom.below(), settings.decay());
                int top = (int) Math.round(inside * height);
                for (int y = 0; y < top; y++) {
                    boolean soft = y < top - 1 && random.nextBoolean();
                    Ground.fill(level, bottom.above(y), soft ? settings.decay() : bone(Direction.Axis.getRandom(random)));
                }
                if (random.nextInt(8) == 0) {
                    Ground.fill(level, bottom.above(top), Blocks.SKELETON_SKULL.defaultBlockState().setValue(SkullBlock.ROTATION, random.nextInt(16)));
                }
            }
        }
        horn(middle, new Shape(between(0.0D, FULL_TURN), 0.4D, 1.0D, between(3.5D, 6.0D), 0.8D, 0.0D));
        return true;
    }

    /** Draws a horn that is thick at its foot and thin at its end. */
    private void horn(BlockPos foot, Shape shape) {
        double x = foot.getX();
        double y = foot.getY();
        double z = foot.getZ();
        Direction.Axis lying = axis(shape.angle());
        for (double way = -DEPTH; way < shape.length(); way += STEP) {
            double part = Math.max(0.0D, way) / shape.length();
            double lean = shape.tilt() + shape.bend() * part;
            if (way > 0.0D) {
                x += Math.cos(shape.angle()) * Math.sin(lean) * STEP;
                y += Math.cos(lean) * STEP;
                z += Math.sin(shape.angle()) * Math.sin(lean) * STEP;
            }
            BlockState bone = bone(Math.abs(Math.cos(lean)) > 0.72D ? Direction.Axis.Y : lying);
            ball(x, way < 0.0D ? foot.getY() + way : y, z, shape.thickness() * Math.pow(1.0D - part, 0.7D), part, shape.bare(), bone);
        }
    }

    private void ball(double x, double y, double z, double radius, double part, double bare, BlockState bone) {
        int reach = (int) Math.ceil(radius);
        BlockPos middle = new BlockPos((int) Math.round(x), (int) Math.round(y), (int) Math.round(z));
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-reach, -reach, -reach), middle.offset(reach, reach, reach))) {
            double dx = pos.getX() - x;
            double dy = pos.getY() - y;
            double dz = pos.getZ() - z;
            if (!pos.equals(middle) && dx * dx + dy * dy + dz * dz >= radius * radius) continue;
            boolean rocky = part < bare + grain.at(pos.getX() * 0.7D + pos.getY(), pos.getZ() * 0.7D) * 0.14D && bare > 0.0D;
            Ground.fill(level, pos, rocky ? rock(pos) : bone);
        }
    }

    private BlockState rock(BlockPos pos) {
        return grain.at(pos.getY() * 0.5D, 50.0D) > 0.5D ? settings.vein() : settings.rock();
    }

    /** The place above the ground at a distance, or {@code null} if the ground is not about as high there. */
    private BlockPos beside(BlockPos middle, double angle, double distance) {
        return Ground.settle(level, middle.offset(at(angle, distance)), Direction.DOWN, TOLERANCE);
    }

    private static BlockPos at(double angle, double distance) {
        return new BlockPos((int) Math.round(Math.cos(angle) * distance), 0, (int) Math.round(Math.sin(angle) * distance));
    }

    private static Direction.Axis axis(double angle) {
        return Math.abs(Math.cos(angle)) > 0.7D ? Direction.Axis.X : Direction.Axis.Z;
    }

    private static BlockState bone(Direction.Axis axis) {
        return Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    private double between(double least, double most) {
        return least + random.nextDouble() * (most - least);
    }
}
