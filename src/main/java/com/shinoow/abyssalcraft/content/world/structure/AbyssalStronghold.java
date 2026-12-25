package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.content.world.structure.RoomPlan.Room;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.List;
import java.util.Optional;

/**
 * The strongholds of the Abyssal Wasteland. A ruin on the ground covers a shaft, and the stairs in it lead down to halls
 * that are different everywhere; the altar hall lies far from the shaft.
 */
final class AbyssalStronghold {

    private static final String FOLDER = "abyssal_stronghold/";
    private static final Shaft SHAFT = new Shaft(FOLDER, 9, 7, 4);
    /** The rooms are at most this far from the shaft, so that no part is out of reach of its chunk. */
    private static final int REACH = 84;
    private static final int LOWEST = -56;
    private static final int HIGHEST = 26;
    /** The floor at the foot of the shaft is never above this. */
    private static final int FOOT = 6;

    private static final int ATTEMPTS = 16;
    private static final int WANDER = 24;
    private static final int PLANS = 8;
    private static final int FIRST_ROOMS = 14;
    private static final int ROOMS = 42;

    private static final List<Room> PASSAGES = List.of(
        room("corridor_1", 6, 14), room("corridor_2", 2, 4), room("corridor_3", 2, 4), room("corridor_4", 2, 4),
        room("corner", 4, 8), room("junction", 5, 8), room("stairs", 3, 5), room("fountain", 2, 2));
    private static final List<Room> ALL = List.of(
        room("corridor_1", 5, 14), room("corridor_2", 2, 4), room("corridor_3", 2, 4), room("corridor_4", 2, 4),
        room("corner", 3, 8), room("junction", 3, 8), room("stairs", 2, 5), room("fountain", 1, 2), room("cells", 2, 2),
        room("guards", 2, 3), room("cistern", 2, 1), room("collapse", 2, 3), room("chapel", 1, 1), room("library", 1, 2));
    private static final List<String> PLUGS = List.of(FOLDER + "blocked_1", FOLDER + "blocked_2");

    private AbyssalStronghold() {}

    private static Room room(String name, int share, int most) {
        return new Room(FOLDER + name, share, most);
    }

    static Optional<Structure.GenerationStub> find(StructureSite site) {
        BlockPos ground = entrance(site);
        int flights = SHAFT.flights(ground, FOOT) + site.random().nextInt(3);
        RoomPlan plan = plan(site, ground, flights);
        return site.build(ground, Rotation.NONE, layout -> {
            plan.build(layout);
            SHAFT.build(layout, site, flights);
        });
    }

    /** Level ground near the middle of the chunk, or any ground if there is none. */
    private static BlockPos entrance(StructureSite site) {
        BlockPos ground = site.middle();
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            if (site.isLevel(ground, 9, 4)) return ground;
            ground = site.nearMiddle(WANDER);
        }
        return ground;
    }

    private static RoomPlan plan(StructureSite site, BlockPos ground, int flights) {
        BoundingBox bounds = new BoundingBox(ground.getX() - REACH, LOWEST, ground.getZ() - REACH,
            ground.getX() + REACH, HIGHEST, ground.getZ() + REACH);
        for (int attempt = 1; ; attempt++) {
            RoomPlan plan = new RoomPlan(site, bounds);
            SHAFT.start(plan, ground, flights);
            plan.grow(PASSAGES, FIRST_ROOMS);
            boolean complete = plan.addFarAway(FOLDER + "altar_hall") && plan.addFarAway(FOLDER + "library");
            if (!complete && attempt < PLANS) continue;
            plan.grow(ALL, ROOMS);
            plan.close(PLUGS);
            return plan;
        }
    }
}
