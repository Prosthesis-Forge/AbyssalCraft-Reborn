package com.shinoow.abyssalcraft.dev.validation;

import com.shinoow.abyssalcraft.api.ACPluginRegistry;

/** Permanent isolated lifecycle invariants for the public plugin API. */
public final class ACPluginSelfTest {

    private ACPluginSelfTest() {}

    public static void run() {
        ACPluginRegistry.selfTest();
    }
}