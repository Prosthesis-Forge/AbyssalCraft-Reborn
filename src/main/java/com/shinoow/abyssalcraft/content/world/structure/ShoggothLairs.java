package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.List;
import java.util.Optional;

/** The caves of the shoggoths. A sinkhole leads down from the surface; everything else lies under solid ground. */
final class ShoggothLairs {

    /** How often a lair looks for a place in its chunk. */
    private static final int ATTEMPTS = 6;
    /** How far the entrance may be from the middle of the chunk: a lair of a river opens on its bank. */
    private static final int REACH = 24;
    private static final int VARIANTS = 2;
    /** The solid ground around the sinkhole, and how much it may rise or fall. */
    private static final int RIM = 6;
    private static final int TOLERANCE = 2;
    /** The rock that must be left between the deepest cave and the bottom of the level, and above the highest one. */
    private static final int BEDROCK = 5;
    private static final int ROOF = 4;

    /** The caves reach this far to both sides of the entrance, below it, and away from it. */
    private record Lair(String size, int halfWidth, int depth, int length) {}

    private static final List<Lair> LAIRS = List.of(new Lair("large", 22, 19, 51), new Lair("medium", 19, 16, 35),
        new Lair("small", 18, 14, 30));

    private ShoggothLairs() {}

    static Optional<Structure.GenerationStub> find(StructureSite site) {
        if (!ACConfig.generateShoggothLairs.get()) return Optional.empty();
        // Where a large lair finds no room, a smaller one may.
        for (Lair lair : LAIRS.subList(site.random().nextInt(LAIRS.size()), LAIRS.size())) {
            Optional<Structure.GenerationStub> found = find(site, lair);
            if (found.isPresent()) return found;
        }
        return Optional.empty();
    }

    private static Optional<Structure.GenerationStub> find(StructureSite site, Lair lair) {
        String template = "shoggoth_lair/" + lair.size + "_" + (1 + site.random().nextInt(VARIANTS));
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            BlockPos entrance = site.nearMiddle(REACH);
            if (entrance.getY() - lair.depth < site.bottom() + BEDROCK || !site.isLevel(entrance, RIM, TOLERANCE)) continue;
            for (Rotation rotation : Rotation.getShuffled(site.random())) {
                if (!isCovered(site, entrance, rotation, lair)) continue;
                return site.buildNearby(entrance, rotation, layout ->
                    layout.add(template, -lair.halfWidth, -lair.depth, -lair.length));
            }
        }
        return Optional.empty();
    }

    /** Whether the ground does not fall below the entrance above the caves, and rock surrounds the largest of them. */
    private static boolean isCovered(StructureSite site, BlockPos entrance, Rotation rotation, Lair lair) {
        int heart = lair.length * 2 / 3;
        List<BlockPos> columns = List.of(new BlockPos(0, 0, -lair.length / 3), new BlockPos(0, 0, -heart),
            new BlockPos(0, 0, -lair.length), new BlockPos(lair.halfWidth, 0, -heart), new BlockPos(-lair.halfWidth, 0, -heart));
        for (BlockPos offset : columns) {
            if (site.fallsAway(entrance, offset.rotate(rotation), 1)) return false;
        }
        for (BlockPos offset : columns) {
            BlockPos column = entrance.offset(offset.rotate(rotation));
            BlockPos ground = site.ground(column.getX(), column.getZ());
            if (ground.getY() < entrance.getY() - 1 || !site.isSolid(ground)) return false;
        }
        BlockPos middle = entrance.offset(new BlockPos(0, 0, -heart).rotate(rotation));
        return site.isRock(middle.below(lair.depth + 1), middle.below(ROOF));
    }
}
