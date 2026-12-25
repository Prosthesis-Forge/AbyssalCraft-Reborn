package com.shinoow.abyssalcraft.platform.mixin.world;

import com.shinoow.abyssalcraft.content.world.structure.StructurePalette;
import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.world.level.levelgen.structure.structures.MineshaftPieces;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

//? if >=1.21 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
*///?} else {
import net.minecraft.resources.ResourceLocation;
//?}

/** Mineshafts put their chests into minecarts, past the method of the other pieces. */
@Mixin(MineshaftPieces.MineShaftCorridor.class)
public abstract class MineshaftCorridorMixin {

    //? if >=1.21 {
    /*@ModifyVariable(
        method = "createChest(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/world/level/levelgen/structure/BoundingBox;Lnet/minecraft/util/RandomSource;IIILnet/minecraft/resources/ResourceKey;)Z",
        at = @At("HEAD"), argsOnly = true
    )
    private ResourceKey<LootTable> abyssalcraft$replaceChest(ResourceKey<LootTable> chest) {
        return ResourceKey.create(Registries.LOOT_TABLE, StructurePalette.replaceChest(ACRef.of(chest)));
    }
    *///?} else {
    @ModifyVariable(
        method = "createChest(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/world/level/levelgen/structure/BoundingBox;Lnet/minecraft/util/RandomSource;IIILnet/minecraft/resources/ResourceLocation;)Z",
        at = @At("HEAD"), argsOnly = true
    )
    private ResourceLocation abyssalcraft$replaceChest(ResourceLocation chest) {
        return StructurePalette.replaceChest(chest);
    }
    //?}
}
