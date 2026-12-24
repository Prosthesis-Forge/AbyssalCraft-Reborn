package com.shinoow.abyssalcraft.dev.data;

import java.util.concurrent.CompletableFuture;

import com.shinoow.abyssalcraft.dev.validation.KnowledgeSystemSelfTest;

import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;

/** Datagen entry point for permanent RR-KNOWLEDGE invariants. */
public final class KnowledgeValidationData implements DataProvider {

    private final java.util.concurrent.CompletableFuture<net.minecraft.core.HolderLookup.Provider> lookup;

    public KnowledgeValidationData(com.shinoow.abyssalcraft.platform.datagen.DataGenCompat.Gen gen) {
        lookup = gen.lookup;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        return lookup.thenAccept(KnowledgeSystemSelfTest::run);
    }

    @Override
    public String getName() {
        return "AbyssalCraft RR-KNOWLEDGE Validation";
    }
}