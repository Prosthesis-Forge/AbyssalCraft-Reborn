package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.platform.ConfigCompat;

/** Changes an option for a check and puts the old value back afterwards. */
final class ConfigSwitch implements AutoCloseable {

    private final ConfigCompat.Entry<?> option;
    private final Object before;

    ConfigSwitch(String path, Object value) {
        option = ConfigCompat.entries().stream().filter(entry -> entry.path().equals(path)).findFirst().orElseThrow();
        before = option.get();
        set(value);
    }

    void set(Object value) {
        option.setParsed(value);
    }

    @Override
    public void close() {
        option.setParsed(before);
    }
}
