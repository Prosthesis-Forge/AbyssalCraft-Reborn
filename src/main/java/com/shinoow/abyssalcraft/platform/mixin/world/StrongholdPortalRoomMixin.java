package com.shinoow.abyssalcraft.platform.mixin.world;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.structures.StrongholdPieces;

import com.shinoow.abyssalcraft.content.world.structure.AbyssalStronghold;

/** Abyssal strongholds have an altar hall where the others have the end portal. */
@Mixin(StrongholdPieces.PortalRoom.class)
public abstract class StrongholdPortalRoomMixin {

    @Inject(method = "postProcess", at = @At("HEAD"), cancellable = true)
    private void abyssalcraft$altarHall(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random,
                                        BoundingBox box, ChunkPos chunk, BlockPos pivot, CallbackInfo callback) {
        if (AbyssalStronghold.replacePortalRoom((StructurePiece) (Object) this, level, structures, generator, random, box, chunk, pivot)) {
            callback.cancel();
        }
    }
}
