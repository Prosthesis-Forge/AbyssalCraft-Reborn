package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.world.content.GroundedPiece.Bedding;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A quarter of the city of Omothol: a square, streets that lead away from it, and buildings on both sides that look at
 * the street. In every template the front is the last layer to the south, and nothing reaches beyond it.
 */
final class OmotholCity {

    /** How many layers of every template lie in the ground. */
    static final int SUNKEN = 3;
    /** How much the ground may rise or fall below a building; the terrain closes the rest. */
    private static final int TOLERANCE = 5;
    /** How often the square looks for a place, and how far from the middle of the chunk. */
    private static final int ATTEMPTS = 6;
    private static final int REACH = 8;
    private static final int PLAZAS = 3;
    /** The square reaches this far to every side. */
    private static final int PLAZA = 9;
    /** The longest street. Everything stays within the 128 blocks that a structure may fill. */
    private static final int LENGTH = 46;
    /** How far the quarter reaches from its square, with the buildings at the ends of the streets. */
    private static final int EXTENT = 75;
    private static final int FEWEST_STREETS = 2;
    /** From the middle of a street to the front of a building. */
    private static final int FRONT = Street.HALF_WIDTH + 1;
    /** How many kinds of buildings are tried before a place stays free. */
    private static final int CHOICES = 6;

    private static final List<List<String>> SINGLE = List.of(List.of("church_1", "church_2"), List.of("library_1", "library_2"),
        List.of("blacksmith_1", "blacksmith_2"), List.of("bar_1", "bar_2"));
    private static final List<String> COMMON = List.of("house_1", "house_2", "house_3", "house_4", "farmhouse_1", "farmhouse_2",
        "farm_1", "farm_2", "bar_1", "bar_2", "ruin_1", "ruin_2");
    private static final List<String> SMALL = List.of("lamp_1", "lamp_2", "lamp_3", "lamp_4", "stall_1", "stall_2");

    /** One side of a street. It fills up from the square outwards. */
    private static final class Frontage {
        private final Street street;
        private final Direction side;
        private int next = 1;

        private Frontage(Street street, Direction side) {
            this.street = street;
            this.side = side;
        }

        private boolean isFull() {
            return next >= street.length();
        }
    }

    private final StructureSite site;
    private final RandomSource random;
    private final StructureLayout layout;
    private final List<BoundingBox> taken = new ArrayList<>();
    /** What the quarter needs once, and then what it has more of. */
    private final List<String> wanted = new ArrayList<>();

    private OmotholCity(StructureSite site, StructureLayout layout) {
        this.site = site;
        this.random = site.random();
        this.layout = layout;
    }

    static Optional<Structure.GenerationStub> find(StructureSite site) {
        if (!ACConfig.generateOmotholStructures.get() || JzaharTemple.isNear(site.chunk(), EXTENT)) return Optional.empty();
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            BlockPos middle = site.nearMiddle(REACH);
            if (!site.isLevel(middle, PLAZA, TOLERANCE)) continue;
            List<Street> streets = new ArrayList<>();
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                Street street = Street.plan(site, middle.relative(direction, PLAZA + 1), direction, LENGTH);
                if (street != null) streets.add(street);
            }
            if (streets.size() < FEWEST_STREETS) continue;
            return site.build(middle, Rotation.NONE, layout -> new OmotholCity(site, layout).build(middle, streets));
        }
        return Optional.empty();
    }

    private void build(BlockPos middle, List<Street> streets) {
        layout.add("omothol/plaza_" + (1 + random.nextInt(PLAZAS)), -PLAZA, 1 - SUNKEN, -PLAZA, Bedding.GROUND, SUNKEN);
        taken.add(new BoundingBox(middle).inflatedBy(PLAZA));
        List<Frontage> frontages = new ArrayList<>();
        for (Street street : streets) {
            layout.add(street);
            Direction right = street.direction().getClockWise();
            taken.add(BoundingBox.fromCorners(street.at(0).relative(right, Street.HALF_WIDTH), street.at(street.length() - 1).relative(right, -Street.HALF_WIDTH)));
            frontages.add(new Frontage(street, right));
            frontages.add(new Frontage(street, right.getOpposite()));
        }
        for (List<String> variants : SINGLE) wanted.add(variants.get(random.nextInt(variants.size())));
        while (!frontages.isEmpty()) {
            for (Frontage frontage : Util.toShuffledList(frontages.stream(), random)) extend(frontage);
            frontages.removeIf(Frontage::isFull);
        }
    }

    /** Adds the next building on one side of a street, or leaves a gap where none fits. */
    private void extend(Frontage frontage) {
        List<String> choices = new ArrayList<>(Util.toShuffledList(wanted.stream(), random));
        while (choices.size() < CHOICES) choices.add(COMMON.get(random.nextInt(COMMON.size())));
        for (String building : choices) {
            if (!place(frontage, building)) continue;
            wanted.remove(building);
            if (random.nextInt(3) == 0 || !place(frontage, SMALL.get(random.nextInt(SMALL.size())))) frontage.next++;
            return;
        }
        if (!place(frontage, SMALL.get(random.nextInt(SMALL.size())))) frontage.next += 2;
    }

    private boolean place(Frontage frontage, String name) {
        String template = "omothol/" + name;
        Vec3i size = site.sizeOf(template);
        Street street = frontage.street;
        int door = frontage.next + size.getX() / 2;
        int last = frontage.next + size.getX() - 1;
        if (last >= street.length()) return false;
        int height = street.rows().get(door).height();
        for (int row = frontage.next; row <= last; row++) {
            Street.Row here = street.rows().get(row);
            if (here.deck() != 0 || Math.abs(here.height() - height) > 2) return false;
        }

        Rotation rotation = RoomPlan.turn(Direction.SOUTH, frontage.side.getOpposite());
        BlockPos front = street.at(door).relative(frontage.side, FRONT);
        BlockPos corner = front.subtract(new BlockPos(size.getX() / 2, 0, size.getZ() - 1).rotate(rotation));
        BlockPos opposite = corner.offset(new BlockPos(size.getX() - 1, 0, size.getZ() - 1).rotate(rotation));
        BoundingBox lot = BoundingBox.fromCorners(corner, opposite);
        for (BoundingBox other : taken) {
            if (other.intersects(lot.minX(), lot.minZ(), lot.maxX(), lot.maxZ())) return false;
        }
        if (!isLevel(lot, height)) return false;

        layout.addAt(corner.above(1 - SUNKEN), template, rotation, Bedding.GROUND, SUNKEN);
        taken.add(lot);
        frontage.next = last + 1;
        return true;
    }

    private boolean isLevel(BoundingBox lot, int height) {
        BlockPos centre = lot.getCenter();
        int[][] columns = {{centre.getX(), centre.getZ()}, {lot.minX(), lot.minZ()}, {lot.maxX(), lot.maxZ()}, {lot.minX(), lot.maxZ()}, {lot.maxX(), lot.minZ()}};
        for (int[] column : columns) {
            if (Math.abs(site.ground(column[0], column[1]).getY() - height) > TOLERANCE) return false;
        }
        return true;
    }
}
