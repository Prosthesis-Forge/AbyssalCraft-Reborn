package com.shinoow.abyssalcraft.platform.world.content;

import com.mojang.serialization.MapCodec;
import com.shinoow.abyssalcraft.platform.data.DataCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

//? if >=1.21 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
*///?}

import java.util.function.BiConsumer;

/** What structures and their templates are asked, and the loot of generated containers. */
public final class StructureCompat {

    private StructureCompat() {}

    public static <S extends Structure> StructureType<S> structureType(MapCodec<S> codec) {
        //? if >=1.21 {
        /*return () -> codec;
        *///?} else {
        return () -> codec.codec();
        //?}
    }

    public static StructureTemplateManager templates(ServerLevel level) {
        return level./*? if >=26.4 {*//*getStructureTemplateManager*//*?} else {*/getStructureManager/*?}*/();
    }

    /** The template with this id, an empty one if there is none. */
    public static StructureTemplate template(StructureTemplateManager templates, ResourceLocation id) {
        return templates./*? if >=26.4 {*//*getOrEmpty*//*?} else {*/getOrCreate/*?}*/(id);
    }

    /** Whether a column of the terrain that is not generated yet has neither air nor liquid from here up to this height. */
    public static boolean isRock(Structure.GenerationContext context, BlockPos lowest, int highest) {
        var column = context.chunkGenerator().getBaseColumn(lowest.getX(), lowest.getZ(), context.heightAccessor(), context.randomState());
        for (int y = lowest.getY(); y <= highest; y++) {
            BlockState state = column.getBlock(y);
            // Since 26.4, null stands for the plain stone of the dimension.
            if (state != null && (state.isAir() || !state.getFluidState().isEmpty())) return false;
        }
        return true;
    }

    /** Visits the data markers of a template that is not turned; their places are seen from its lowest corner. */
    public static void markers(StructureTemplate template, BiConsumer<BlockPos, String> visitor) {
        template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.STRUCTURE_BLOCK).forEach(marker -> {
            if (marker.nbt() != null) visitor.accept(marker.pos(), DataCompat.read(marker.nbt(), null).getString("metadata"));
        });
    }

    /** The biome of a cell of 4 x 4 x 4 blocks in a level that is not generated there yet. */
    public static Holder<Biome> biome(Structure.GenerationContext context, int quartX, int quartY, int quartZ) {
        //? if >=26.4 {
        /*return context.noiseBiomeResolver().getNoiseBiome(quartX, quartY, quartZ);
        *///?} else {
        return context.chunkGenerator().getBiomeSource().getNoiseBiome(quartX, quartY, quartZ, context.randomState().sampler());
        //?}
    }

    /** Whether a structure was found and has parts. */
    public static boolean exists(StructureStart start) {
        return start != null/*? if <26.4 {*/ && start.isValid()/*?}*/;
    }

    /**
     * Gives a container its loot table. {@code level} must be the level the structure is being placed in: the server
     * level behind it finds no block entities from the world generation threads.
     */
    public static void setLoot(BlockGetter level, BlockPos pos, ResourceLocation lootId, long seed) {
        if (level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity chest) {
            //? if >=1.21 {
            /*chest.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, lootId), seed);
            *///?} else {
            chest.setLootTable(lootId, seed);
            //?}
        }
    }
}
