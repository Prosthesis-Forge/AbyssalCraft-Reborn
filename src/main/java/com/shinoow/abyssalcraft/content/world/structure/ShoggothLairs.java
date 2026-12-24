package com.shinoow.abyssalcraft.content.world.structure;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.Structure;

import com.shinoow.abyssalcraft.core.config.ACConfig;

/** The caves of the shoggoths. A stair leads down from the surface; everything else lies under solid ground. */
final class ShoggothLairs {

    /** The distances from the entrance at which the ground must not fall below it. */
    private static final int[] ROOF = {13, 20, 27};

    private ShoggothLairs() {}

    static Optional<Structure.GenerationStub> find(StructureSite site) {
        if (!ACConfig.generateShoggothLairs.get()) return Optional.empty();
        BlockPos entrance = site.anywhere();
        if (entrance.getY() < 12) return Optional.empty();
        for (Rotation rotation : Rotation.getShuffled(site.random())) {
            if (hasRoof(site, entrance, rotation)) {
                int variant = site.random().nextInt(3);
                int length = new int[] {27, 21, 19}[variant];
                return site.build(entrance, rotation, layout ->
                    layout.add("shoggoth_lair/" + (variant + 1), -6, -9, -length));
            }
        }
        return Optional.empty();
    }

    private static boolean hasRoof(StructureSite site, BlockPos entrance, Rotation rotation) {
        for (int distance : ROOF) {
            BlockPos offset = new BlockPos(0, 0, -distance).rotate(rotation);
            BlockPos ground = site.ground(entrance.getX() + offset.getX(), entrance.getZ() + offset.getZ());
            if (ground.getY() < entrance.getY() || !site.isSolid(ground)) return false;
        }
        return true;
    }
}
