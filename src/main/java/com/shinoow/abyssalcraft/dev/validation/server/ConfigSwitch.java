package com.shinoow.abyssalcraft.dev.validation.server;

import java.util.function.Consumer;
import java.util.function.Supplier;

/** Gives an option another value for a check, without touching the config file, and the old value back afterwards. */
final class ConfigSwitch implements AutoCloseable {

    private final Supplier<Boolean> before;
    private final Consumer<Supplier<Boolean>> option;

    ConfigSwitch(Supplier<Boolean> before, Consumer<Supplier<Boolean>> option) {
        this.before = before;
        this.option = option;
    }

    void set(boolean value) {
        option.accept(() -> value);
    }

    @Override
    public void close() {
        option.accept(before);
    }
}
