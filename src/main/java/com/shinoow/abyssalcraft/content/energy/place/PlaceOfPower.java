package com.shinoow.abyssalcraft.content.energy.place;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.energy.DeityStatueBlock;
import com.shinoow.abyssalcraft.content.energy.EnergyBlocks;
import com.shinoow.abyssalcraft.core.energy.place.IStructureComponent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/** Statues and stones that form one structure. Its statues reach farther and cause no disruptions. */
public final class PlaceOfPower {

    /** The mark of the block that a Necronomicon is used on. */
    public static final char CORE = '*';

    /** Turned by half a circle, every place looks the same. */
    private static final Rotation[] ROTATIONS = {Rotation.NONE, Rotation.CLOCKWISE_90};

    /** What a sign in a drawing stands for: the blocks to show for it, and the ones that will do. */
    private record Part(List<? extends Supplier<? extends Block>> examples, Predicate<BlockState> fits) {}

    private final String id;
    private final int range;
    private final List<List<String>> layers;
    private final Map<BlockPos, Part> parts = new HashMap<>();

    /**
     * @param range  how much farther the statues reach
     * @param layers the drawing of each layer from below, with its rows from north to south
     */
    PlaceOfPower(String id, int range, List<List<String>> layers) {
        this.id = id;
        this.range = range;
        this.layers = layers;
        BlockPos core = core();
        for (int y = 0; y < layers.size(); y++) {
            for (int z = 0; z < layers.get(y).size(); z++) {
                String row = layers.get(y).get(z);
                for (int x = 0; x < row.length(); x++) {
                    if (row.charAt(x) != ' ' && row.charAt(x) != CORE) {
                        parts.put(new BlockPos(x, y, z).subtract(core), part(row.charAt(x)));
                    }
                }
            }
        }
    }

    public String id() {
        return id;
    }

    public int range() {
        return range;
    }

    public List<List<String>> layers() {
        return layers;
    }

    /** The blocks to show for a sign of the drawing. A space has none. */
    public static List<? extends Supplier<? extends Block>> examples(char sign) {
        return sign == ' ' ? List.of() : part(sign).examples();
    }

    /** Whether everything but the core stands around a place. */
    public boolean stands(Level level, BlockPos core) {
        for (Rotation rotation : ROTATIONS) {
            if (stands(level, core, rotation)) return true;
        }
        return false;
    }

    private boolean stands(Level level, BlockPos core, Rotation rotation) {
        Rotation back = rotation == Rotation.NONE ? Rotation.NONE : Rotation.COUNTERCLOCKWISE_90;
        return parts.entrySet().stream().allMatch(part -> part.getValue().fits()
            .test(level.getBlockState(core.offset(part.getKey().rotate(rotation))).rotate(back)));
    }

    /** Makes the statues belong to the core, or to none if {@code owner} is null. They stand the same in every rotation. */
    public void own(Level level, BlockPos core, BlockPos owner) {
        for (BlockPos offset : parts.keySet()) {
            if (level.getBlockEntity(core.offset(offset)) instanceof IStructureComponent statue) statue.setBasePosition(owner);
        }
    }

    private BlockPos core() {
        for (int y = 0; y < layers.size(); y++) {
            for (int z = 0; z < layers.get(y).size(); z++) {
                int x = layers.get(y).get(z).indexOf(CORE);
                if (x >= 0) return new BlockPos(x, y, z);
            }
        }
        throw new IllegalArgumentException(id + " has no core");
    }

    private static Part part(char sign) {
        return switch (sign) {
            case CORE, 'M' -> block(BaseBlocks.MONOLITH_STONE);
            case 'P' -> block(EnergyBlocks.MONOLITH_PILLAR);
            case 'S' -> new Part(EnergyBlocks.DEITY_STATUES, state -> state.getBlock() instanceof DeityStatueBlock);
            case 'W' -> new Part(List.of(BaseBlocks.DARKSTONE_COBBLESTONE_WALL), state -> state.getBlock() instanceof WallBlock);
            case '/' -> stairs(Direction.EAST, Half.BOTTOM);
            case '\\' -> stairs(Direction.WEST, Half.BOTTOM);
            case 'F' -> stairs(Direction.EAST, Half.TOP);
            case '7' -> stairs(Direction.WEST, Half.TOP);
            case '-' -> slab(SlabType.TOP);
            case '_' -> slab(SlabType.BOTTOM);
            default -> throw new IllegalArgumentException("No block is drawn as " + sign);
        };
    }

    private static Part block(Supplier<Block> block) {
        return new Part(List.of(block), state -> state.is(block.get()));
    }

    private static Part stairs(Direction facing, Half half) {
        return new Part(List.of(BaseBlocks.DARKSTONE_COBBLESTONE_STAIRS), state -> state.getBlock() instanceof StairBlock
            && state.getValue(StairBlock.FACING) == facing && state.getValue(StairBlock.HALF) == half);
    }

    private static Part slab(SlabType type) {
        return new Part(List.of(BaseBlocks.DARKSTONE_COBBLESTONE_SLAB), state -> state.getBlock() instanceof SlabBlock
            && state.getValue(SlabBlock.TYPE) == type);
    }
}
