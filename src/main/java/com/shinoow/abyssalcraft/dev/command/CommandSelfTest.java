package com.shinoow.abyssalcraft.dev.command;

import com.shinoow.abyssalcraft.core.knowledge.NecroData;


/** Permanent pure-state invariant for {@code /acunlockallknowledge}. */
public final class CommandSelfTest {

    private CommandSelfTest() {}

    public static void run() {
        NecroData data = new NecroData();
        require(ACCommands.toggleAllKnowledge(data) && data.hasAllKnowledge(),
            "first command toggle did not unlock knowledge");
        require(!ACCommands.toggleAllKnowledge(data) && !data.hasAllKnowledge(),
            "second command toggle did not re-lock knowledge");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException("RR-ADV-API command self-test failed: " + message);
        }
    }
}