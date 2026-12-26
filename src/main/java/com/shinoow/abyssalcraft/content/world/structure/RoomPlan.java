package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.platform.world.content.GroundedPiece.Bedding;
import com.shinoow.abyssalcraft.platform.world.content.StructureCompat;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Grows a building without a fixed shape: every new room joins an open door of the rooms before it. In a template the
 * marker {@code door:side} stands in the lowest middle block of each door, in the outermost layer of the wall.
 */
final class RoomPlan {

    /**
     * A kind of room.
     *
     * @param share how often it is taken, compared with the other kinds
     * @param most  how many of them there may be
     */
    record Room(String template, int share, int most) {}

    private record Door(BlockPos pos, Direction side) {
        /** Where the door of the next room is. */
        BlockPos beyond() {
            return pos.relative(side);
        }
    }

    private record Placed(String template, BlockPos corner, Rotation rotation, BoundingBox space) {}

    private static final String DOOR = "door:";
    /** The middle of the lowest layer of a plug, which looks south. */
    private static final BlockPos PLUG = new BlockPos(1, 0, 1);

    private final StructureSite site;
    private final RandomSource random;
    /** The space that the building may fill. */
    private final BoundingBox bounds;
    private final Map<String, List<Door>> doors = new HashMap<>();
    private final List<BoundingBox> taken = new ArrayList<>();
    private final List<Placed> rooms = new ArrayList<>();
    private final List<Door> open = new ArrayList<>();
    private final List<Placed> plugs = new ArrayList<>();

    RoomPlan(StructureSite site, BoundingBox bounds) {
        this.site = site;
        this.random = site.random();
        this.bounds = bounds;
    }

    /** Places the first room with its lowest corner here. */
    void start(String template, BlockPos corner, Rotation rotation) {
        add(new Placed(template, corner, rotation, space(template, corner, rotation)), null);
    }

    /** Keeps the rooms out of a space. */
    void reserve(BoundingBox space) {
        taken.add(space);
    }

    /** Adds rooms until there are {@code count}, or until no door has room for another one. */
    void grow(List<Room> kinds, int count) {
        List<Door> tried = new ArrayList<>();
        while (rooms.size() < count && !open.isEmpty()) {
            Door door = open.remove(random.nextInt(open.size()));
            if (!extend(door, kinds)) tried.add(door);
        }
        open.addAll(tried);
    }

    /** Adds one room at the door that is furthest from the first room and has space for it. */
    boolean addFarAway(String template) {
        BlockPos middle = rooms.get(0).space().getCenter();
        List<Door> nearestLast = new ArrayList<>(open);
        nearestLast.sort(Comparator.comparingDouble((Door door) -> door.pos().distSqr(middle)).reversed());
        for (Door door : nearestLast) {
            Placed room = fit(template, door);
            if (room == null) continue;
            open.remove(door);
            add(room, door);
            return true;
        }
        return false;
    }

    /** Walls up every door that leads nowhere. Two doors that happen to meet stay open. */
    void close(List<String> templates) {
        for (Door door : open) {
            if (open.contains(new Door(door.beyond(), door.side().getOpposite()))) continue;
            Rotation rotation = turn(Direction.SOUTH, door.side().getOpposite());
            String template = templates.get(random.nextInt(templates.size()));
            BlockPos corner = door.beyond().subtract(PLUG.rotate(rotation));
            plugs.add(new Placed(template, corner, rotation, space(template, corner, rotation)));
        }
        open.clear();
    }

    void build(StructureLayout layout) {
        for (Placed room : rooms) layout.addAt(room.corner(), room.template(), room.rotation(), Bedding.COVERED, 0);
        for (Placed plug : plugs) layout.addAt(plug.corner(), plug.template(), plug.rotation(), Bedding.NONE, 0);
    }

    private boolean extend(Door door, List<Room> kinds) {
        List<Room> left = new ArrayList<>(kinds);
        left.removeIf(kind -> rooms.stream().filter(room -> room.template().equals(kind.template())).count() >= kind.most());
        while (!left.isEmpty()) {
            Room kind = left.remove(pick(left));
            Placed room = fit(kind.template(), door);
            if (room == null) continue;
            add(room, door);
            return true;
        }
        return false;
    }

    private int pick(List<Room> kinds) {
        int number = random.nextInt(kinds.stream().mapToInt(Room::share).sum());
        int index = 0;
        while ((number -= kinds.get(index).share()) >= 0) index++;
        return index;
    }

    /** The room behind a door, turned so that one of its own doors meets it, or {@code null} if it does not fit. */
    private Placed fit(String template, Door door) {
        for (Door own : Util.toShuffledList(doors(template).stream(), random)) {
            Rotation rotation = turn(own.side(), door.side().getOpposite());
            BlockPos corner = door.beyond().subtract(own.pos().rotate(rotation));
            BoundingBox space = space(template, corner, rotation);
            if (isInside(space) && taken.stream().noneMatch(space::intersects)) return new Placed(template, corner, rotation, space);
        }
        return null;
    }

    private void add(Placed room, Door entrance) {
        rooms.add(room);
        taken.add(room.space());
        for (Door own : doors(room.template())) {
            Door door = new Door(room.corner().offset(own.pos().rotate(room.rotation())), room.rotation().rotate(own.side()));
            if (entrance == null || !door.pos().equals(entrance.beyond())) open.add(door);
        }
    }

    private boolean isInside(BoundingBox space) {
        return space.minX() >= bounds.minX() && space.maxX() <= bounds.maxX() && space.minY() >= bounds.minY()
            && space.maxY() <= bounds.maxY() && space.minZ() >= bounds.minZ() && space.maxZ() <= bounds.maxZ();
    }

    /** The doors of a template that is not turned, seen from its lowest corner. */
    private List<Door> doors(String template) {
        return doors.computeIfAbsent(template, name -> {
            List<Door> found = new ArrayList<>();
            StructureCompat.markers(site.template(name), (pos, marker) -> {
                if (marker.startsWith(DOOR)) found.add(new Door(pos, Direction.byName(marker.substring(DOOR.length()))));
            });
            return found;
        });
    }

    private BoundingBox space(String template, BlockPos corner, Rotation rotation) {
        Vec3i size = site.sizeOf(template);
        return BoundingBox.fromCorners(corner, corner.offset(new BlockPos(size.getX() - 1, size.getY() - 1, size.getZ() - 1).rotate(rotation)));
    }

    /** The rotation that makes something look to another side. */
    static Rotation turn(Direction from, Direction to) {
        for (Rotation rotation : Rotation.values()) {
            if (rotation.rotate(from) == to) return rotation;
        }
        throw new IllegalArgumentException("A door must look to a side: " + from + ", " + to);
    }
}
