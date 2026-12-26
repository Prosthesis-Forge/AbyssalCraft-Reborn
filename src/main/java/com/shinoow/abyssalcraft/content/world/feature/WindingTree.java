package com.shinoow.abyssalcraft.content.world.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.function.Supplier;

/**
 * A tree whose trunk leans one way and then another, whose boughs sink at their ends and carry flat cushions of leaves.
 * It is drawn first and placed afterwards, so that every leaf knows how far it is from the wood.
 */
public final class WindingTree {

    /** What a tree is made of, and the ground that it grows on. */
    public enum Species implements StringRepresentable {
        DARKLANDS_OAK(BaseBlocks.DARKLANDS_OAK_LOG, BaseBlocks.DARKLANDS_OAK_LEAVES,
            List.of(() -> Blocks.DIRT, DecoBlocks.DARKLANDS_GRASS, () -> Blocks.GRASS_BLOCK)),
        /** The dread plague bends these trees and lets their crowns hang to the ground. */
        DREADWOOD(BaseBlocks.DREADWOOD_LOG, BaseBlocks.DREADWOOD_LEAVES, List.of(DecoBlocks.DREADLANDS_GRASS, DecoBlocks.DREADLANDS_DIRT)),
        /** What is left of the trees that grew at the shores of the Abyssal Wasteland. */
        DEAD_TREE(BaseBlocks.DEAD_TREE_LOG, null, List.of(DecoBlocks.ABYSSAL_SAND, DecoBlocks.FUSED_ABYSSAL_SAND));

        static final Codec<Species> CODEC = StringRepresentable.fromEnum(Species::values);

        private final Supplier<? extends Block> log;
        /** {@code null} for a tree that has none in any form. */
        @Nullable
        private final Supplier<? extends Block> leaves;
        private final List<Supplier<? extends Block>> soils;

        Species(Supplier<? extends Block> log, @Nullable Supplier<? extends Block> leaves, List<Supplier<? extends Block>> soils) {
            this.log = log;
            this.leaves = leaves;
            this.soils = soils;
        }

        private boolean growsOn(BlockState ground) {
            return soils.stream().anyMatch(soil -> ground.is(soil.get()));
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** How a tree has grown, or what is left of it. */
    public enum Form implements StringRepresentable {
        /** A thick trunk with long boughs. */
        OLD,
        COMMON,
        /** A tall tree whose boughs climb, bend over and sink, with curtains of leaves. */
        WEEPING,
        /** A small tree whose trunk bends over to one side. */
        STOOPED,
        /** An old tree without leaves. */
        DEAD,
        /** A trunk that broke off, with a bough or two. */
        SNAG,
        /** A stump with its trunk beside it. */
        FALLEN,
        BUSH;

        static final Codec<Form> CODEC = StringRepresentable.fromEnum(Form::values);

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    /** The settings of the feature: a kind of tree, and how often it has each form. */
    public record Settings(Species species, Map<Form, Integer> forms) {
        public static final MapCodec<Settings> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Species.CODEC.fieldOf("species").forGetter(Settings::species),
            Codec.unboundedMap(Form.CODEC, ExtraCodecs.POSITIVE_INT).fieldOf("forms").forGetter(Settings::forms)
        ).apply(instance, Settings::new));

        Form pick(RandomSource random) {
            int left = random.nextInt(forms.values().stream().mapToInt(Integer::intValue).sum());
            for (Form form : Form.values()) {
                left -= forms.getOrDefault(form, 0);
                if (left < 0) return form;
            }
            throw new IllegalStateException("A tree without a form");
        }
    }

    private static final double FULL_TURN = 2.0D * Math.PI;
    /** Leaves that are further from the wood than this wither. */
    private static final int LEAF_REACH = LeavesBlock.DECAY_DISTANCE - 1;

    private final Species species;
    private final RandomSource random;
    private final Grain grain;
    /** The logs with their axis, and the places of leaves, seen from the first block above the ground. */
    private final Map<BlockPos, Direction.Axis> wood = new LinkedHashMap<>();
    private final Set<BlockPos> crown = new HashSet<>();

    private WindingTree(Species species, RandomSource random) {
        this.species = species;
        this.random = random;
        this.grain = new Grain(random);
    }

    public static boolean place(WorldGenLevel level, RandomSource random, BlockPos origin, Settings settings) {
        if (!settings.species().growsOn(level.getBlockState(origin.below()))) return false;
        WindingTree tree = new WindingTree(settings.species(), random);
        Form form = settings.pick(random);
        switch (form) {
            case OLD -> tree.old(true);
            case COMMON -> tree.common();
            case WEEPING -> tree.weeping();
            case STOOPED -> tree.stooped();
            case DEAD -> tree.old(false);
            case SNAG -> tree.snag();
            case FALLEN -> tree.fallen();
            case BUSH -> tree.bush();
        }
        if (form == Form.FALLEN && !tree.liesFlat(level, origin) || !tree.place(level, origin)) return false;
        if (form == Form.FALLEN && settings.species().leaves != null) tree.growMushrooms(level, origin);
        return true;
    }

    private void old(boolean alive) {
        int height = 6 + random.nextInt(3);
        double x = 0.0D;
        double z = 0.0D;
        double lean = between(0.0D, FULL_TURN);
        for (int y = -1; y <= height; y++) {
            if (y > 0) {
                x += Math.cos(lean) * 0.32D;
                z += Math.sin(lean) * 0.32D;
            }
            lean += between(-0.9D, 0.9D);
            BlockPos pos = at(x, y, z);
            log(pos, Direction.Axis.Y);
            if (y > height / 2) continue;
            log(pos.east(), Direction.Axis.Y);
            if (y == height / 2) continue;
            log(pos.south(), Direction.Axis.Y);
            log(pos.east().south(), Direction.Axis.Y);
        }
        roots(5, 2.4D);
        int boughs = 5 + random.nextInt(2);
        double angle = between(0.0D, FULL_TURN);
        for (int index = 0; index < boughs; index++) {
            angle += FULL_TURN / boughs + between(-0.3D, 0.3D);
            boolean last = index == boughs - 1;
            double part = 0.55D + 0.45D * index / (boughs - 1);
            Tip tip = bough(new Tip(x * part, height * part, z * part, angle), between(0.35D, 0.65D), 0.12D, 4 + random.nextInt(3) - (last ? 2 : 0));
            if (alive) cushion(tip, between(2.2D, 3.0D), 1.5D, 0.2F);
            else if (random.nextFloat() < 0.6F) bough(new Tip(tip.x, tip.y, tip.z, tip.angle + 0.9D), 0.6D, 0.0D, 2);
        }
        if (alive) cushion(new Tip(x, height + 0.6D, z, 0.0D), 2.8D, 1.7D, 0.1F);
    }

    private void common() {
        int height = 4 + random.nextInt(3);
        double lean = between(0.0D, FULL_TURN);
        double x = 0.0D;
        double z = 0.0D;
        for (int y = -1; y <= height; y++) {
            if (y > 0) {
                x += Math.cos(lean) * 0.22D;
                z += Math.sin(lean) * 0.22D;
            }
            log(at(x, y, z), Direction.Axis.Y);
        }
        roots(3, 1.2D);
        int boughs = 2 + random.nextInt(2);
        double angle = lean + 2.2D;
        for (int index = 0; index < boughs; index++) {
            angle += FULL_TURN / boughs;
            double y = height * 0.6D + index * 0.8D;
            double part = Math.min(1.0D, y / height);
            cushion(bough(new Tip(x * part, y, z * part, angle), 0.5D, 0.1D, 2 + random.nextInt(2)), between(1.7D, 2.3D), 1.3D, 0.15F);
        }
        cushion(new Tip(x, height + 0.2D, z, 0.0D), between(2.0D, 2.6D), 1.6D, 0.1F);
    }

    private void weeping() {
        int height = 7 + random.nextInt(4);
        double x = 0.0D;
        double z = 0.0D;
        double lean = between(0.0D, FULL_TURN);
        for (int y = -1; y <= height; y++) {
            log(at(x, y, z), Direction.Axis.Y);
            if (y > 0) {
                double aside = Math.sin(y * 1.1D) * 0.55D;
                x += Math.cos(lean) * aside;
                z += Math.sin(lean) * aside;
                lean += between(-0.35D, 0.35D);
            }
            BlockPos pos = at(x, y, z);
            log(pos, Direction.Axis.Y);
            if (y > height / 3) continue;
            log(pos.east(), Direction.Axis.Y);
            if (y == height / 3) continue;
            log(pos.south(), Direction.Axis.Y);
            log(pos.east().south(), Direction.Axis.Y);
        }
        roots(5, 2.6D);
        int boughs = 5 + random.nextInt(3);
        double angle = between(0.0D, FULL_TURN);
        for (int index = 0; index < boughs; index++) {
            angle += FULL_TURN / boughs + between(-0.3D, 0.3D);
            double part = 0.6D + 0.4D * index / (boughs - 1);
            drooping(new Tip(x * part, height * part, z * part, angle), between(0.6D, 0.9D), 0.3D, 6 + random.nextInt(2), 4.5D);
        }
        cushion(new Tip(x, height + 0.4D, z, 0.0D), 2.3D, 1.3D, 0.3F);
    }

    private void stooped() {
        for (int y = -1; y <= 0; y++) log(new BlockPos(0, y, 0), Direction.Axis.Y);
        Tip top = bough(new Tip(0.0D, 0.0D, 0.0D, between(0.0D, FULL_TURN)), 0.93D, 0.0D, 3 + random.nextInt(2));
        drooping(top, 0.8D, 0.32D, 5 + random.nextInt(2), 3.2D);
        if (random.nextBoolean()) drooping(new Tip(top.x, top.y, top.z, top.angle + 2.6D), 0.5D, 0.4D, 3, 2.6D);
        cushion(new Tip(top.x, top.y + 1.0D, top.z, 0.0D), 1.8D, 1.1D, 0.3F);
        roots(3, 1.3D);
    }

    /** A bough that climbs, bends over and sinks. Leaves hang from it like a curtain that is {@code longest} at most. */
    private void drooping(Tip from, double rise, double sink, int length, double longest) {
        Tip tip = from;
        for (int step = 0; step < length; step++) {
            tip = bough(tip, Math.max(-0.95D, rise - sink * step), 0.0D, 1);
            if (step == 0) continue;
            BlockPos top = at(tip.x, tip.y, tip.z);
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    boolean middle = x == 0 && z == 0;
                    if (!middle && random.nextInt(3) != 0) continue;
                    int hanging = middle ? 1 + (int) between(longest * 0.4D, longest) : (int) between(0.0D, longest * 0.8D);
                    for (int below = middle ? -1 : 0; below <= hanging; below++) crown.add(top.offset(x, -below, z));
                }
            }
        }
    }

    private void snag() {
        int height = 3 + random.nextInt(4);
        double lean = between(0.0D, FULL_TURN);
        double x = 0.0D;
        double z = 0.0D;
        for (int y = -1; y <= height; y++) {
            if (y > 0) {
                x += Math.cos(lean) * 0.3D;
                z += Math.sin(lean) * 0.3D;
            }
            BlockPos pos = at(x, y, z);
            log(pos, Direction.Axis.Y);
            if (y <= height / 3) log(pos.east(), Direction.Axis.Y);
        }
        roots(4, 1.8D);
        int boughs = 1 + random.nextInt(2);
        for (int index = 0; index < boughs; index++) {
            double part = between(0.5D, 0.9D);
            bough(new Tip(x * part, height * part, z * part, between(0.0D, FULL_TURN)), between(0.2D, 0.7D), 0.1D, 2 + random.nextInt(2));
        }
    }

    private void fallen() {
        Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        int stump = random.nextInt(2);
        for (int y = -1; y <= stump; y++) log(new BlockPos(0, y, 0), Direction.Axis.Y);
        roots(3, 1.0D);
        int end = 5 + random.nextInt(3);
        for (int distance = 2; distance <= end; distance++) log(BlockPos.ZERO.relative(side, distance), side.getAxis());
        bough(new Tip(side.getStepX() * end, 0.0D, side.getStepZ() * end, Math.atan2(side.getStepZ(), side.getStepX()) + 0.8D), 0.4D, 0.0D, 2);
    }

    private void bush() {
        log(BlockPos.ZERO, Direction.Axis.Y);
        cushion(new Tip(0.0D, 0.0D, 0.0D, 0.0D), between(1.4D, 2.3D), 1.3D, 0.0F);
        crown.removeIf(pos -> pos.getY() < 0);
    }

    /** The end of a bough and the direction in which it points. */
    private record Tip(double x, double y, double z, double angle) {}

    /** Draws a line of logs in which every log touches the next one. {@code sink} is what the bough rises less with every block. */
    private Tip bough(Tip from, double rise, double sink, int length) {
        double x = from.x;
        double y = from.y;
        double z = from.z;
        double angle = from.angle;
        BlockPos last = at(x, y, z);
        for (int step = 0; step < length; step++) {
            double flat = Math.sqrt(Math.max(0.05D, 1.0D - rise * rise));
            boolean eastWest = Math.abs(Math.cos(angle)) >= Math.abs(Math.sin(angle));
            x += Math.cos(angle) * flat;
            y += rise;
            z += Math.sin(angle) * flat;
            angle += between(-0.35D, 0.35D);
            rise -= sink;
            BlockPos next = at(x, y, z);
            while (!last.equals(next)) {
                int dx = Integer.signum(next.getX() - last.getX());
                int dy = Integer.signum(next.getY() - last.getY());
                int dz = Integer.signum(next.getZ() - last.getZ());
                Direction.Axis axis = dx != 0 && (dz == 0 || eastWest) ? Direction.Axis.X : dz != 0 ? Direction.Axis.Z : Direction.Axis.Y;
                last = last.offset(axis == Direction.Axis.X ? dx : 0, axis == Direction.Axis.Y ? dy : 0, axis == Direction.Axis.Z ? dz : 0);
                log(last, axis);
            }
        }
        return new Tip(x, y, z, angle);
    }

    private void roots(int count, double reach) {
        double angle = between(0.0D, FULL_TURN);
        for (int root = 0; root < count; root++) {
            angle += FULL_TURN / count + between(-0.4D, 0.4D);
            Direction.Axis axis = Math.abs(Math.cos(angle)) > 0.7D ? Direction.Axis.X : Direction.Axis.Z;
            int length = 1 + (int) between(0.5D, reach);
            for (int distance = 1; distance <= length; distance++) {
                BlockPos pos = at(Math.cos(angle) * distance, 0.0D, Math.sin(angle) * distance);
                boolean high = distance == 1 && random.nextBoolean();
                log(pos, high ? Direction.Axis.Y : axis);
                if (high) log(pos.above(), Direction.Axis.Y);
                log(pos.below(), Direction.Axis.Y);
            }
        }
    }

    /** Leaves around the end of a bough. {@code hanging} is the chance of a place at the edge to hang down. */
    private void cushion(Tip middle, double radius, double thickness, float hanging) {
        BlockPos centre = at(middle.x, middle.y + 0.4D, middle.z);
        int reach = (int) Math.ceil(radius) + 1;
        for (BlockPos offset : BlockPos.betweenClosed(-reach, -reach, -reach, reach, reach, reach)) {
            double flat = (offset.getX() * offset.getX() + offset.getZ() * offset.getZ()) / (radius * radius);
            double high = offset.getY() * offset.getY() / (thickness * thickness);
            BlockPos leaf = centre.offset(offset);
            if (flat + high + grain.at(leaf.getX() * 0.8D + offset.getY() * 3, leaf.getZ() * 0.8D) * 0.28D > 1.0D) continue;
            crown.add(leaf);
            if (offset.getY() > 0 || flat < 0.3D || random.nextFloat() >= hanging) continue;
            crown.add(leaf.below());
            if (random.nextBoolean()) crown.add(leaf.below(2));
        }
    }

    /** Whether the ground carries every log of a trunk that lies on it. */
    private boolean liesFlat(WorldGenLevel level, BlockPos origin) {
        return wood.keySet().stream().filter(pos -> pos.getY() == 0).map(origin::offset)
            .allMatch(pos -> gives(level.getBlockState(pos), false) && !gives(level.getBlockState(pos.below()), false));
    }

    private boolean place(WorldGenLevel level, BlockPos origin) {
        int top = wood.keySet().stream().mapToInt(BlockPos::getY).max().orElse(0) + 4;
        if (origin.getY() + top >= LevelCompat.top(level)) return false;
        for (BlockPos pos : wood.keySet()) {
            if (pos.getX() == 0 && pos.getZ() == 0 && pos.getY() >= 0 && !gives(level.getBlockState(origin.offset(pos)), false)) return false;
        }

        BlockState log = species.log.get().defaultBlockState();
        wood.forEach((pos, axis) -> set(level, origin.offset(pos), log.setValue(RotatedPillarBlock.AXIS, axis), pos.getY() <= 0));
        if (species.leaves == null) return true;
        BlockState leaves = species.leaves.get().defaultBlockState();
        distances().forEach((pos, distance) ->
            set(level, origin.offset(pos), leaves.setValue(LeavesBlock.DISTANCE, distance), false));
        return true;
    }

    /** Mushrooms live on a trunk that lies on the ground. */
    private void growMushrooms(WorldGenLevel level, BlockPos origin) {
        for (BlockPos log : wood.keySet()) {
            BlockPos pos = origin.offset(log.above());
            BlockState mushroom = (random.nextInt(3) == 0 ? Blocks.RED_MUSHROOM : Blocks.BROWN_MUSHROOM).defaultBlockState();
            if (log.getY() == 0 && random.nextInt(4) == 0 && level.isEmptyBlock(pos) && mushroom.canSurvive(level, pos)) {
                level.setBlock(pos, mushroom, Block.UPDATE_CLIENTS);
            }
        }
    }

    /** How far each leaf is from the wood. A leaf that is too far away is left out. */
    private Map<BlockPos, Integer> distances() {
        Map<BlockPos, Integer> distances = new LinkedHashMap<>();
        Queue<BlockPos> open = new ArrayDeque<>(wood.keySet());
        while (!open.isEmpty()) {
            BlockPos pos = open.remove();
            int distance = distances.getOrDefault(pos, 0) + 1;
            if (distance > LEAF_REACH) continue;
            for (Direction side : Direction.values()) {
                BlockPos leaf = pos.relative(side);
                if (crown.contains(leaf) && !wood.containsKey(leaf) && distances.putIfAbsent(leaf, distance) == null) open.add(leaf);
            }
        }
        return distances;
    }

    private void set(WorldGenLevel level, BlockPos pos, BlockState state, boolean inGround) {
        if (gives(level.getBlockState(pos), inGround)) level.setBlock(pos, state, Block.UPDATE_CLIENTS);
    }

    /** Whether a block makes room for a tree. */
    private boolean gives(BlockState state, boolean inGround) {
        return state.isAir() || state.is(BlockTags.REPLACEABLE_BY_TREES) || state.is(BlockTags.SAPLINGS)
            || inGround && (state.is(BlockTags.DIRT) || species.growsOn(state));
    }

    private void log(BlockPos pos, Direction.Axis axis) {
        wood.putIfAbsent(pos, axis);
    }

    private double between(double least, double most) {
        return least + random.nextDouble() * (most - least);
    }

    private static BlockPos at(double x, double y, double z) {
        return new BlockPos((int) Math.round(x), (int) Math.round(y), (int) Math.round(z));
    }
}
