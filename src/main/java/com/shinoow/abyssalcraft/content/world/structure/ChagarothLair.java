package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.platform.world.content.GroundedPiece.Bedding;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.Optional;

/**
 * The lair of Cha'garoth. Only its gate shows; the halls lead down through the rock behind it to the pit where he waits.
 * The lock at the gate is the fixed point of the lair, which looks to any side.
 */
public final class ChagarothLair {

    private static final String FOLDER = "chagaroth_lair/";
    /** The lock stands this far above the ground. */
    private static final int LOCK_HEIGHT = 2;
    /** How far the lair goes down from the ground. */
    private static final int DEPTH = 32;
    /** The lowest layers of the level belong to the bedrock. */
    private static final int BEDROCK = 5;
    /** Where Cha'garoth waits, seen from the lock. */
    private static final BlockPos SPAWNER = new BlockPos(0, -30, -94);
    /** The middle of the hall of the wardens, of the nave, and of the pit, seen from the lock. */
    private static final int[] HALLS = {-34, -62, -94};
    /** The roofs of the halls are as high as the ground at the gate; so much lower may the ground above them be. */
    private static final int TOLERANCE = 3;
    private static final int ATTEMPTS = 12;

    private ChagarothLair() {}

    static Optional<Structure.GenerationStub> find(StructureSite site) {
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            BlockPos ground = site.anywhere();
            if (!fitsBelow(ground, site.bottom()) || !site.isLevel(ground, 9, 4)) continue;
            for (Rotation rotation : Rotation.getShuffled(site.random())) {
                if (!isCovered(site, ground, rotation)) continue;
                boolean workshopLeft = site.random().nextBoolean();
                return site.build(ground.above(LOCK_HEIGHT), rotation, layout -> {
                    halls(layout, workshopLeft);
                    gate(layout);
                });
            }
        }
        return Optional.empty();
    }

    static boolean fitsBelow(BlockPos ground, int bottom) {
        return ground.getY() - DEPTH >= bottom + BEDROCK;
    }

    /** Whether the halls lie under the ground. */
    private static boolean isCovered(StructureSite site, BlockPos ground, Rotation rotation) {
        for (int distance : HALLS) {
            BlockPos hall = ground.offset(new BlockPos(0, 0, distance).rotate(rotation));
            if (site.ground(hall.getX(), hall.getZ()).getY() < ground.getY() - TOLERANCE) return false;
        }
        return true;
    }

    private static void gate(StructureLayout layout) {
        layout.add(FOLDER + "gate", -12, -3, -21, Bedding.GROUND, 2);
    }

    /** What changes at the gate when the lock is opened. */
    private static void openGate(StructureLayout layout) {
        layout.add(FOLDER + "gate_open", -8, -2, -4);
    }

    private static void halls(StructureLayout layout, boolean workshopLeft) {
        hall(layout, "stairs", -10, -15, -24);
        hall(layout, "wardens", -10, -18, -43);
        hall(layout, "nave_1", -10, -18, -61);
        hall(layout, "nave_2", -10, -23, -76);
        hall(layout, "treasury", -6, -34, -76);
        hall(layout, "pit_1", -18, -34, -94);
        hall(layout, "pit_2", 0, -34, -94);
        hall(layout, "pit_3", -18, -34, -112);
        hall(layout, "pit_4", 0, -34, -112);
        layout.add(FOLDER + (workshopLeft ? "larder" : "workshop"), 10, -18, -72, Rotation.NONE, Bedding.COVERED, 0);
        layout.add(FOLDER + (workshopLeft ? "workshop" : "larder"), -10, -18, -52, Rotation.CLOCKWISE_180, Bedding.COVERED, 0);
    }

    private static void hall(StructureLayout layout, String template, int x, int y, int z) {
        layout.add(FOLDER + template, x, y, z, Bedding.COVERED, 0);
    }

    /** Opens the way down behind a lock and lets Cha'garoth wake. Does nothing at a lock without a sealed lair. */
    static boolean open(ServerLevel level, BlockPos lock) {
        for (Rotation rotation : Rotation.values()) {
            if (level.getBlockEntity(lock.offset(SPAWNER.rotate(rotation))) instanceof EncounterSpawnerBlockEntity spawner && spawner.isSealed()) {
                StructureLayout.build(level, lock, rotation, ChagarothLair::openGate);
                spawner.unseal();
                return true;
            }
        }
        return false;
    }

    /** Builds a new lair that is open already, with its gate above {@code ground}. */
    public static void build(ServerLevel level, BlockPos ground) {
        BlockPos lock = ground.above(LOCK_HEIGHT);
        RandomSource random = level.getRandom();
        Rotation rotation = Rotation.getRandom(random);
        boolean workshopLeft = random.nextBoolean();
        StructureLayout.build(level, lock, rotation, layout -> {
            halls(layout, workshopLeft);
            gate(layout);
            openGate(layout);
        });
        if (level.getBlockEntity(lock.offset(SPAWNER.rotate(rotation))) instanceof EncounterSpawnerBlockEntity spawner) spawner.unseal();
    }
}
