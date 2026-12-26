package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.world.ModWorldgen;
import com.shinoow.abyssalcraft.platform.data.DataCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/** Paves a {@link Street}. Every street of Omothol has its own hills and gaps, so there are no templates for it. */
public final class StreetPiece extends StructurePiece {

    /** The free height above a street. */
    private static final int CLEARANCE = 5;

    private final Street street;

    StreetPiece(Street street) {
        super(ModWorldgen.STREET_PIECE.get(), 0, space(street));
        this.street = street;
    }

    public StreetPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(ModWorldgen.STREET_PIECE.get(), tag);
        street = DataCompat.read(tag, null).get("Street", Street.CODEC).orElseThrow();
    }

    private static BoundingBox space(Street street) {
        int lowest = street.rows().stream().mapToInt(Street.Row::height).min().orElseThrow() - Street.FOUNDATION - 1;
        int highest = street.rows().stream().mapToInt(Street.Row::height).max().orElseThrow() + CLEARANCE;
        Direction across = street.direction().getClockWise();
        BlockPos one = street.at(0).relative(across, Street.HALF_WIDTH + 1).atY(lowest);
        BlockPos other = street.at(street.length() - 1).relative(across, -Street.HALF_WIDTH - 1).atY(highest);
        return BoundingBox.fromCorners(one, other);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        DataCompat.add(tag, null, out -> out.put("Street", Street.CODEC, street));
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunk, BlockPos pivot) {
        for (int row = 0; row < street.length(); row++) {
            int deck = street.rows().get(row).deck();
            int half = Street.HALF_WIDTH + (deck == 0 ? 0 : 1);
            for (int side = -half; side <= half; side++) {
                BlockPos pos = street.at(row).relative(street.direction().getClockWise(), side);
                if (!box.isInside(pos)) continue;
                if (deck == 0) pave(level, random, pos, row, side);
                else bridge(level, random, pos, row, side);
            }
        }
    }

    private void pave(WorldGenLevel level, RandomSource random, BlockPos pos, int row, int side) {
        clear(level, pos);
        Direction uphill = uphill(row);
        boolean overgrown = uphill == null && Math.abs(side) == Street.HALF_WIDTH && random.nextInt(5) == 0;
        if (overgrown && !isOpen(level, pos)) return;
        for (int depth = 1; depth <= Street.FOUNDATION && isOpen(level, pos.below(depth)); depth++) set(level, pos.below(depth), brick(random));
        set(level, pos, uphill == null ? paving(random)
            : BaseBlocks.ETHAXIUM_BRICK_STAIRS.get().defaultBlockState().setValue(StairBlock.FACING, uphill));
    }

    private void bridge(WorldGenLevel level, RandomSource random, BlockPos pos, int row, int side) {
        int deck = street.rows().get(row).deck();
        if (deck < 0 && random.nextInt(6) < -deck) return;
        boolean edge = Math.abs(side) > Street.HALF_WIDTH;
        set(level, pos, edge ? BaseBlocks.DARK_ETHAXIUM_BRICK.get().defaultBlockState() : paving(random));
        if (edge) {
            rail(level, pos.above(), row, deck < 0);
            return;
        }
        clear(level, pos);
        for (int depth = 1; depth < deck; depth++) {
            if (isOpen(level, pos.below(depth))) set(level, pos.below(depth), brick(random));
        }
    }

    private void rail(WorldGenLevel level, BlockPos pos, int row, boolean broken) {
        if (broken) return;
        boolean end = street.rows().get(row - 1).deck() == 0 || street.rows().get(row + 1).deck() == 0;
        if (end) {
            set(level, pos, BaseBlocks.CHISELED_DARK_ETHAXIUM_BRICK.get().defaultBlockState());
            set(level, pos.above(), Blocks.SOUL_LANTERN.defaultBlockState());
            return;
        }
        Direction direction = street.direction();
        set(level, pos, BaseBlocks.DARK_ETHAXIUM_BRICK_FENCE.get().defaultBlockState()
            .setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction), true)
            .setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction.getOpposite()), true));
    }

    /** Where the steps in this row lead up to, or {@code null} if it is level. */
    private Direction uphill(int row) {
        int height = street.rows().get(row).height();
        if (row > 0 && street.rows().get(row - 1).height() < height) return street.direction();
        if (row < street.length() - 1 && street.rows().get(row + 1).height() < height) return street.direction().getOpposite();
        return null;
    }

    private static void clear(WorldGenLevel level, BlockPos pos) {
        for (int height = 1; height <= CLEARANCE || !level.isEmptyBlock(pos.above(height)); height++) {
            if (!level.isEmptyBlock(pos.above(height))) set(level, pos.above(height), Blocks.AIR.defaultBlockState());
        }
    }

    private static boolean isOpen(WorldGenLevel level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    private static BlockState paving(RandomSource random) {
        int number = random.nextInt(20);
        return (number < 10 ? BaseBlocks.ETHAXIUM : number < 16 ? BaseBlocks.ETHAXIUM_BRICKS
            : number < 18 ? BaseBlocks.DARK_ETHAXIUM_BRICK : BaseBlocks.CRACKED_ETHAXIUM_BRICK).get().defaultBlockState();
    }

    private static BlockState brick(RandomSource random) {
        return (random.nextInt(6) == 0 ? BaseBlocks.CRACKED_ETHAXIUM_BRICK : BaseBlocks.ETHAXIUM_BRICKS).get().defaultBlockState();
    }

    private static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
    }
}
