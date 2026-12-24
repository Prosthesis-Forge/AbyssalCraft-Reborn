package com.shinoow.abyssalcraft.dev.data.client;

import com.shinoow.abyssalcraft.compat.jei.JEIAutomationCatalog;

/** Checks the plan of what JEI shows, without JEI itself. */
public final class JEIHeadlessAudit {

    private static final int PLAYER_SLOTS = 36;

    private JEIHeadlessAudit() {}

    public static void run() {
        require(JEIAutomationCatalog.transfers().keySet().equals(JEIAutomationCatalog.CATEGORIES),
            "A category does not say whether its recipes can be filled in");
        JEIAutomationCatalog.transfers().forEach((category, decision) -> {
            if (decision.status() == JEIAutomationCatalog.Status.SUPPORTED) {
                require(decision.recipeSlotStart() >= 0 && decision.recipeSlotCount() > 0, "Wrong input slots for " + category);
                require(decision.playerSlotStart() >= 0 && decision.playerSlotCount() == PLAYER_SLOTS,
                    "Wrong player slots for " + category);
            } else {
                require(decision.reason() != null && !decision.reason().isBlank(), "No reason why " + category + " cannot be filled in");
            }
        });
    }

    private static void require(boolean condition, String problem) {
        if (!condition) throw new IllegalStateException(problem);
    }
}
