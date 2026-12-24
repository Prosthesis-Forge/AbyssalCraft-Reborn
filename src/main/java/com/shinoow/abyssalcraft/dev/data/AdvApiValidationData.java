package com.shinoow.abyssalcraft.dev.data;

import java.util.concurrent.CompletableFuture;

import com.shinoow.abyssalcraft.dev.validation.AdvApiSelfTest;

import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;

/** Datagen entry point for permanent RR-ADV-API invariants. */
public final class AdvApiValidationData implements DataProvider {

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        AdvApiSelfTest.run();
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public String getName() {
        return "AbyssalCraft RR-ADV-API Validation";
    }
}