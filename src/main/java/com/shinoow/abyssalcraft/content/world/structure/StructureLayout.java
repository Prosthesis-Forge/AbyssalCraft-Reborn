package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import com.shinoow.abyssalcraft.platform.world.content.GroundedPiece.Bedding;
import com.shinoow.abyssalcraft.platform.world.content.StructureCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Collects the templates of one building. Offsets start at its fixed point and turn with it. */
public final class StructureLayout {

    private final StructureTemplateManager templates;
    private final Consumer<StructurePiece> output;
    private final BlockPos origin;
    private final Rotation rotation;

    StructureLayout(StructureTemplateManager templates, Consumer<StructurePiece> output, BlockPos origin, Rotation rotation) {
        this.templates = templates;
        this.output = output;
        this.origin = origin;
        this.rotation = rotation;
    }

    /** Builds everything at once, for rituals and altars. */
    public static void build(ServerLevel level, BlockPos origin, Consumer<StructureLayout> parts) {
        build(level, origin, Rotation.NONE, parts);
    }

    static void build(ServerLevel level, BlockPos origin, Rotation rotation, Consumer<StructureLayout> parts) {
        List<StructurePiece> pieces = new ArrayList<>();
        parts.accept(new StructureLayout(StructureCompat.templates(level), pieces::add, origin, rotation));
        for (StructurePiece piece : pieces) {
            piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), level.getRandom(),
                piece.getBoundingBox(), LevelCompat.chunkPos(origin), origin);
        }
    }

    /** Adds a template and leaves the terrain around it as it is. */
    StructureLayout add(String template, int x, int y, int z) {
        return add(template, x, y, z, Bedding.NONE, 0);
    }

    /** Adds a street; it does not turn with the building. */
    void add(Street street) {
        output.accept(new StreetPiece(street));
    }

    /** Adds a template at a place of the level; neither the corner nor the template turns with the building. */
    StructureLayout addAt(BlockPos corner, String template, Rotation own, Bedding bedding, int sunkenLayers) {
        output.accept(new TemplatePiece(templates, template, own, corner, bedding, sunkenLayers));
        return this;
    }

    /** Adds a template with its lowest corner at this offset. */
    StructureLayout add(String template, int x, int y, int z, Bedding bedding, int sunkenLayers) {
        return add(template, x, y, z, Rotation.NONE, bedding, sunkenLayers);
    }

    /** Adds a template that is turned within the building. The offset is that of the corner that it turns around. */
    StructureLayout add(String template, int x, int y, int z, Rotation own, Bedding bedding, int sunkenLayers) {
        return addAt(origin.offset(new BlockPos(x, y, z).rotate(rotation)), template, rotation.getRotated(own), bedding, sunkenLayers);
    }
}
