package com.shinoow.abyssalcraft.platform.world.content;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

//? if >=1.21 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
*///?}

/** The types of structures and placements, and the loot of generated containers. */
public final class StructureCompat {

    private StructureCompat() {}

    public static <S extends Structure> StructureType<S> structureType(MapCodec<S> codec) {
        //? if >=1.21 {
        /*return () -> codec;
        *///?} else {
        return () -> codec.codec();
        //?}
    }

    public static <P extends StructurePlacement> StructurePlacementType<P> placementType(MapCodec<P> codec) {
        //? if >=1.21 {
        /*return () -> codec;
        *///?} else {
        return () -> codec.codec();
        //?}
    }

    public static <M extends PlacementModifier> PlacementModifierType<M> modifierType(MapCodec<M> codec) {
        //? if >=1.21 {
        /*return () -> codec;
        *///?} else {
        return () -> codec.codec();
        //?}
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
