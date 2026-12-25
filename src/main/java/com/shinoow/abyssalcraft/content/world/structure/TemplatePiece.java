package com.shinoow.abyssalcraft.content.world.structure;

import com.shinoow.abyssalcraft.content.world.ModWorldgen;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.data.DataCompat;
import com.shinoow.abyssalcraft.platform.world.content.GroundedPiece;
import com.shinoow.abyssalcraft.platform.world.content.GroundedPiece.Bedding;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/** One template of a structure. {@link StructureMarkers} fills in what differs from one building to the next. */
public final class TemplatePiece extends TemplateStructurePiece implements GroundedPiece {

    private final Bedding bedding;
    private final int sunkenLayers;
    private boolean treasurePlaced;

    TemplatePiece(StructureTemplateManager templates, String template, Rotation rotation, BlockPos corner,
                  Bedding bedding, int sunkenLayers) {
        super(ModWorldgen.TEMPLATE_PIECE.get(), 0, templates, ACRef.id(template), ACRef.id(template).toString(),
            settings(rotation), corner);
        this.bedding = bedding;
        this.sunkenLayers = sunkenLayers;
    }

    public TemplatePiece(StructurePieceSerializationContext context, CompoundTag tag) {
        this(context, tag, DataCompat.read(tag, null));
    }

    private TemplatePiece(StructurePieceSerializationContext context, CompoundTag tag, DataReader in) {
        super(ModWorldgen.TEMPLATE_PIECE.get(), tag, context.structureTemplateManager(),
            template -> settings(in.getEnum("Rotation", Rotation.class, Rotation.NONE)));
        bedding = in.getEnum("Bedding", Bedding.class, Bedding.NONE);
        sunkenLayers = in.getInt("SunkenLayers");
        treasurePlaced = in.getBoolean("TreasurePlaced");
    }

    private static StructurePlaceSettings settings(Rotation rotation) {
        return new StructurePlaceSettings().setRotation(rotation).setIgnoreEntities(true);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        super.addAdditionalSaveData(context, tag);
        DataCompat.add(tag, null, out -> {
            out.putEnum("Rotation", placeSettings.getRotation());
            out.putEnum("Bedding", bedding);
            out.putInt("SunkenLayers", sunkenLayers);
            out.putBoolean("TreasurePlaced", treasurePlaced);
        });
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunk, BlockPos pivot) {
        placeSettings.clearProcessors();
        StructureStyles.of(path(), level, site(box)).forEach(placeSettings::addProcessor);
        super.postProcess(level, structures, generator, random, box, chunk, pivot);
    }

    /** The column of this piece that is nearest to the middle of the part that is placed now. */
    private BlockPos site(BoundingBox part) {
        BlockPos middle = part.getCenter();
        return new BlockPos(Mth.clamp(middle.getX(), boundingBox.minX(), boundingBox.maxX()), boundingBox.maxY(),
            Mth.clamp(middle.getZ(), boundingBox.minZ(), boundingBox.maxZ()));
    }

    @Override
    protected void handleDataMarker(String marker, BlockPos pos, ServerLevelAccessor level, RandomSource random,
                                    BoundingBox box) {
        StructureMarkers.place(marker, new StructureMarkers.Spot(this, level, pos, random));
    }

    /** The path of the template, such as {@code omothol/bar}. */
    String path() {
        return ACRef.parse(templateName).getPath();
    }

    Rotation rotation() {
        return placeSettings.getRotation();
    }

    /** Whether the next crate is the one that holds the treasure. A piece has one at most. */
    boolean claimTreasure(RandomSource random) {
        if (treasurePlaced || random.nextInt(5) != 0) return false;
        treasurePlaced = true;
        return true;
    }

    @Override
    public Bedding bedding() {
        return bedding;
    }

    @Override
    public int sunkenLayers() {
        return sunkenLayers;
    }

    @Override
    public BoundingBox space() {
        return getBoundingBox();
    }
}
