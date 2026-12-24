package com.shinoow.abyssalcraft.dev.data;

import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import com.shinoow.abyssalcraft.dev.validation.world.WorldgenFinalMatrix;
import com.shinoow.abyssalcraft.dev.validation.world.StructureContentSelfTest;
import com.shinoow.abyssalcraft.dev.validation.world.WorldgenInvariant;

import java.util.concurrent.CompletableFuture;

/** Runs the world generation checks during data generation. */
public final class WorldgenValidationData implements DataProvider {

    public WorldgenValidationData(PackOutput output) {
        // No file output - validation results go to logs
    }

    @Override
    public CompletableFuture<?> run(net.minecraft.data.CachedOutput cache) {
        return CompletableFuture.runAsync(() -> {
            WorldgenInvariant.validate();
            StructureContentSelfTest.run();

            String result = WorldgenFinalMatrix.executeMatrix();
            if (!result.startsWith("RR_WORLD_FINAL_MATRIX_PASS ")) {
                throw new IllegalStateException(result);
            }
        });
    }

    @Override
    public String getName() {
        return "Worldgen Validation (RR-WORLD-FIDELITY-AUTO)";
    }
}