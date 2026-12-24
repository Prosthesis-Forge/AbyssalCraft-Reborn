package com.shinoow.abyssalcraft.dev.data;

import java.util.concurrent.CompletableFuture;

import com.shinoow.abyssalcraft.dev.validation.ContentSelfTest;
import com.shinoow.abyssalcraft.dev.validation.MachineSelfTest;
import com.shinoow.abyssalcraft.platform.datagen.DataGenCompat;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;

/** Checks the registered content and the machines before their data is written. */
public final class ContentValidationData implements DataProvider {

    private final CompletableFuture<HolderLookup.Provider> lookup;

    public ContentValidationData(DataGenCompat.Gen gen) {
        lookup = gen.lookup;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        return lookup.thenAccept(registries -> {
            ContentSelfTest.run();
            MachineSelfTest.run(registries);
        });
    }

    @Override
    public String getName() {
        return "AbyssalCraft Content Validation";
    }
}
