package com.shinoow.abyssalcraft.platform.mixin.world;

import com.shinoow.abyssalcraft.content.world.structure.StructurePalette;
import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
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

/** Builds the vanilla structures of the mod from its own blocks. */
@Mixin(StructurePiece.class)
public abstract class StructurePieceMixin {

    @ModifyVariable(method = "placeBlock", at = @At("HEAD"), argsOnly = true)
    private BlockState abyssalcraft$replaceBlock(BlockState state) {
        return StructurePalette.replace(state);
    }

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
