package com.shinoow.abyssalcraft.content.transfer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;

/** A block entity that owns transfer routes. */
public final class ItemTransferHost {

    private final List<ItemTransferConfiguration> configurations = new ArrayList<>();
    private final Runnable dirty;
    private boolean running;

    public ItemTransferHost(Runnable dirty) {
        this.dirty = dirty == null ? () -> { } : dirty;
    }

    public List<ItemTransferConfiguration> getTransferConfigurations() {
        return Collections.unmodifiableList(configurations);
    }

    public void addTransferConfiguration(ItemTransferConfiguration configuration) {
        configurations.add(configuration.copy());
        dirty.run();
    }

    public void clearConfigurations() {
        if (!configurations.isEmpty()) {
            configurations.clear();
            dirty.run();
        }
    }

    public boolean isTransferRunning() {
        return running;
    }

    public void setTransferRunning(boolean running) {
        if (this.running != running) {
            this.running = running;
            dirty.run();
        }
    }

    /** Max items moved per configuration per run (per tick); hopper-like default. */
    public int transferRate() {
        return 1;
    }

    public boolean isEmpty() {
        return configurations.isEmpty() && !running;
    }

    public void save(DataWriter out) {
        DataWriter.ListWriter routes = out.list("Configurations");
        configurations.forEach(configuration -> configuration.save(routes.add()));
        out.putBoolean("Running", running);
    }

    public void load(DataReader in) {
        configurations.clear();
        for (DataReader entry : in.list("Configurations")) {
            ItemTransferConfiguration configuration = new ItemTransferConfiguration();
            configuration.load(entry);
            if (configuration.isValid()) {
                configurations.add(configuration);
            }
        }
        running = in.getBoolean("Running");
    }
}
