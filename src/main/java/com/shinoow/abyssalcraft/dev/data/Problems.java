package com.shinoow.abyssalcraft.dev.data;

import java.util.LinkedHashSet;
import java.util.Set;

/** Collects what a check finds, so that one run names everything that is wrong. */
final class Problems {

    private static final int SHOWN = 60;

    private final Set<String> found = new LinkedHashSet<>();

    void require(boolean condition, String problem) {
        if (!condition) found.add(problem);
    }

    /** Fails if there was a problem. */
    void finish(String check) {
        if (found.isEmpty()) return;
        throw new IllegalStateException(check + " found " + found.size() + " problems:\n  "
            + String.join("\n  ", found.stream().limit(SHOWN).toList()));
    }
}
