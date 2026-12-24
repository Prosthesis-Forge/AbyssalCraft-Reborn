package com.shinoow.abyssalcraft.content.world.structure;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.Structure;

import com.shinoow.abyssalcraft.core.config.ACConfig;

/** The half buried ruins of the Abyssal Wasteland. */
final class AbyssalRuins {

    private AbyssalRuins() {}

    static Optional<Structure.GenerationStub> find(StructureSite site) {
        if (!ACConfig.generateAbyssalWastelandRuins.get()) return Optional.empty();
        BlockPos ground = site.anywhere();
        if (!site.isLevel(ground, 4, 2)) return Optional.empty();
        return site.build(ground, Rotation.NONE, layout -> layout.add("abyssal_ruins", -4, -8, -4));
    }
}
