package com.shinoow.abyssalcraft.content.world.structure;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.Structure;

import com.shinoow.abyssalcraft.platform.world.content.GroundedPiece.Bedding;

/** The lair of Cha'garoth. Only its entrance shows; the halls lie in the rock behind it. The lock is its fixed point. */
public final class ChagarothLair {

    /** The lock stands this far above the ground. */
    private static final int LOCK_HEIGHT = 2;
    /** The lowest part of the lair, seen from the lock. */
    private static final int DEPTH = 27;
    /** Where Cha'garoth waits, seen from the lock. */
    private static final BlockPos SPAWNER = new BlockPos(0, -25, -77);
    private static final int ATTEMPTS = 6;

    private ChagarothLair() {}

    static Optional<Structure.GenerationStub> find(StructureSite site) {
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            BlockPos ground = site.anywhere();
            if (fitsBelow(ground) && site.isLevel(ground, 7, 3)) {
                return site.build(ground.above(LOCK_HEIGHT), Rotation.NONE, layout -> {
                    halls(layout);
                    layout.add("chagaroth_lair/entrance", -6, -2, -11, Bedding.GROUND, 1);
                });
            }
        }
        return Optional.empty();
    }

    static boolean fitsBelow(BlockPos ground) {
        return ground.getY() > DEPTH;
    }

    private static void halls(StructureLayout layout) {
        layout.add("chagaroth_lair/front", -8, -11, -39);
        layout.add("chagaroth_lair/middle", -8, -26, -71, Bedding.COVERED, 0);
        layout.add("chagaroth_lair/middle_left", -24, -8, -58, Bedding.COVERED, 0);
        layout.add("chagaroth_lair/middle_right", 9, -8, -58, Bedding.COVERED, 0);
        layout.add("chagaroth_lair/back", -9, -27, -101, Bedding.COVERED, 0);
    }

    private static void openEntrance(StructureLayout layout) {
        layout.add("chagaroth_lair/top", -6, -5, -23);
    }

    /** Opens the way down behind a lock and lets Cha'garoth wake. Does nothing at a lock without a sealed lair. */
    static boolean open(ServerLevel level, BlockPos lock) {
        if (!(level.getBlockEntity(lock.offset(SPAWNER)) instanceof EncounterSpawnerBlockEntity spawner)
            || !spawner.isSealed()) return false;
        StructureLayout.build(level, lock, ChagarothLair::openEntrance);
        spawner.unseal();
        return true;
    }

    /** Builds a new lair that is open already, with its entrance above {@code ground}. */
    public static void build(ServerLevel level, BlockPos ground) {
        BlockPos lock = ground.above(LOCK_HEIGHT);
        StructureLayout.build(level, lock, layout -> {
            openEntrance(layout);
            halls(layout);
        });
        if (level.getBlockEntity(lock.offset(SPAWNER)) instanceof EncounterSpawnerBlockEntity spawner) spawner.unseal();
    }
}
