package com.shinoow.abyssalcraft.content.world.structure;

import java.util.Optional;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;

import com.shinoow.abyssalcraft.content.world.ModWorldgen;

/** Every structure of the mod that is made of templates; its {@link StructureKind} says which one. */
public final class ACStructure extends Structure {

    public static final MapCodec<ACStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        settingsCodec(instance),
        StructureKind.CODEC.fieldOf("kind").forGetter(structure -> structure.kind)
    ).apply(instance, ACStructure::new));

    private final StructureKind kind;

    public ACStructure(StructureSettings settings, StructureKind kind) {
        super(settings);
        this.kind = kind;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        return kind.finder().find(new StructureSite(context));
    }

    @Override
    public void afterPlace(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random,
                           BoundingBox box, ChunkPos chunk, PiecesContainer pieces) {
        if (kind == StructureKind.JZAHAR_TEMPLE) JzaharTemple.buildFoundation(level, box);
    }

    @Override
    public StructureType<?> type() {
        return ModWorldgen.TEMPLATE_STRUCTURE.get();
    }
}
