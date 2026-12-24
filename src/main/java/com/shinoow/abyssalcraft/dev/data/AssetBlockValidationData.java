package com.shinoow.abyssalcraft.dev.data;

import java.util.concurrent.CompletableFuture;

import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;

public final class AssetBlockValidationData implements DataProvider {

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        AssetBlockSelfTest.run();
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public String getName() {
        return "AbyssalCraft RR-ASSET-BLOCK Validation";
    }
}