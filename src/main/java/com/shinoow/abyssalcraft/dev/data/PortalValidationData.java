package com.shinoow.abyssalcraft.dev.data;

import java.util.concurrent.CompletableFuture;

import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;

import com.shinoow.abyssalcraft.dev.validation.PortalSelfTest;

/** Datagen entry point for permanent RR-PORTAL invariants. */
public final class PortalValidationData implements DataProvider {

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        PortalSelfTest.run();
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public String getName() {
        return "AbyssalCraft RR-PORTAL Validation";
    }
}