package com.shinoow.abyssalcraft.dev.data;

import java.util.concurrent.CompletableFuture;

import com.shinoow.abyssalcraft.dev.validation.RitualManifestSelfTest;
import com.shinoow.abyssalcraft.dev.validation.RitualAltarSyncSelfTest;
import com.shinoow.abyssalcraft.dev.validation.RitualPedestalSyncSelfTest;
import com.shinoow.abyssalcraft.dev.validation.SpellManifestSelfTest;

import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;

/** Datagen entry point for permanent RR-RITUAL-SPELL-PORTAL manifest invariants. */
public final class RitualSpellPortalValidationData implements DataProvider {

    @Override
    public CompletableFuture<?> run(CachedOutput output) {
        RitualAltarSyncSelfTest.run();
        RitualPedestalSyncSelfTest.run();
        RitualManifestSelfTest.run();
        SpellManifestSelfTest.run();
        RitualSpellResourceSelfTest.run();
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public String getName() {
        return "AbyssalCraft RR-RITUAL-SPELL-PORTAL Validation";
    }
}