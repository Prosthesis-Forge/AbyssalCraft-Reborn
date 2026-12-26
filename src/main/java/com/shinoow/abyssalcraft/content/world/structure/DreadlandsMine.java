package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.content.world.structure.RoomPlan.Room;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.List;
import java.util.Optional;

/**
 * The mines of the Dreadlands. A headframe stands over the shaft, and galleries that are different everywhere lead from
 * its foot to the place where the miners broke into something that was alive.
 */
final class DreadlandsMine {

    private static final String FOLDER = "dreadlands_mine/";
    private static final Shaft SHAFT = new Shaft(FOLDER, 8, 6, 3);
    /** The rooms are at most this far from the shaft, so that no part is out of reach of its chunk. */
    private static final int REACH = 80;
    private static final int LOWEST = -54;
    private static final int HIGHEST = 34;
    /** The floor at the foot of the shaft is never above this. */
    private static final int FOOT = 20;
    /** Nobody digs from the top of a mountain. */
    private static final int HIGHEST_GROUND = 92;

    private static final int ATTEMPTS = 16;
    private static final int WANDER = 24;
    private static final int PLANS = 8;
    private static final int FIRST_ROOMS = 12;
    private static final int ROOMS = 36;

    private static final List<Room> PASSAGES = List.of(
        room("passage_1", 6, 12), room("passage_2", 2, 3), room("passage_3", 2, 4), room("corner", 4, 7),
        room("junction", 4, 6), room("crossing", 3, 4), room("slope", 3, 5), room("chasm", 1, 1));
    private static final List<Room> ALL = List.of(
        room("passage_1", 5, 12), room("passage_2", 2, 3), room("passage_3", 2, 4), room("passage_4", 3, 5),
        room("corner", 3, 7), room("junction", 3, 6), room("crossing", 2, 4), room("slope", 2, 5), room("chasm", 1, 1),
        room("stope", 2, 2), room("nest", 2, 2), room("collapse", 3, 4), room("camp", 1, 2));
    private static final List<String> PLUGS = List.of(FOLDER + "blocked_1", FOLDER + "blocked_2");

    private DreadlandsMine() {}

    private static Room room(String name, int share, int most) {
        return new Room(FOLDER + name, share, most);
    }

    static Optional<Structure.GenerationStub> find(StructureSite site) {
        BlockPos ground = site.middle();
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            if (ground.getY() <= HIGHEST_GROUND && site.isLevel(ground, 12, 6, 4)) return dig(site, ground);
            ground = site.nearMiddle(WANDER);
        }
        return Optional.empty();
    }

    private static Optional<Structure.GenerationStub> dig(StructureSite site, BlockPos ground) {
        int flights = SHAFT.flights(ground, FOOT) + site.random().nextInt(3);
        RoomPlan plan = plan(site, ground, flights);
        return site.build(ground, Rotation.NONE, layout -> {
            plan.build(layout);
            SHAFT.build(layout, site, flights);
        });
    }

    private static RoomPlan plan(StructureSite site, BlockPos ground, int flights) {
        BoundingBox bounds = new BoundingBox(ground.getX() - REACH, LOWEST, ground.getZ() - REACH,
            ground.getX() + REACH, HIGHEST, ground.getZ() + REACH);
        for (int attempt = 1; ; attempt++) {
            RoomPlan plan = new RoomPlan(site, bounds);
            SHAFT.start(plan, ground, flights);
            plan.grow(PASSAGES, FIRST_ROOMS);
            boolean complete = plan.addFarAway(FOLDER + "wound") && plan.addFarAway(FOLDER + "camp");
            if (!complete && attempt < PLANS) continue;
            plan.grow(ALL, ROOMS);
            plan.close(PLUGS);
            return plan;
        }
    }
}
