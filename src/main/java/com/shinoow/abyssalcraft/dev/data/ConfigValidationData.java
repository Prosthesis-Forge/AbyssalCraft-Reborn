package com.shinoow.abyssalcraft.dev.data;

import java.util.concurrent.CompletableFuture;

import com.shinoow.abyssalcraft.core.config.ConfigContractSelfTest;
import com.shinoow.abyssalcraft.core.config.ContentConfigMatrixSelfTest;
import com.shinoow.abyssalcraft.core.config.WorldConfigConsumerAudit;

import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;

/** Datagen entry point for permanent T8.2c config contracts. */
public final class ConfigValidationData implements DataProvider {

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        ConfigContractSelfTest.run();
        ContentConfigMatrixSelfTest.run();
        WorldConfigConsumerAudit.run();
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public String getName() {
        return "AbyssalCraft Config Contract Validation";
    }
}