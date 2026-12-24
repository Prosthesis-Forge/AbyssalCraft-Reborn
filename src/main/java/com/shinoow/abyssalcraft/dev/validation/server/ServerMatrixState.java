package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.platform.data.SavedDataCompat;

import net.minecraft.server.level.ServerLevel;

/** Persistent phase marker for the restart half of RR-SERVER/T11.2. */
public final class ServerMatrixState extends SavedDataCompat {

    private static final String DATA_NAME = "abyssalcraft_rr_server_matrix";

    private int phase;

    public static ServerMatrixState get(ServerLevel level) {
        return SavedDataCompat.getOrCreate(level, DATA_NAME, ServerMatrixState::new);
    }

    public int phase() {
        return phase;
    }

    public void setPhase(int phase) {
        this.phase = phase;
        setDirty();
    }

    @Override
    public void saveData(DataWriter out) {
        out.putInt("Phase", phase);
    }

    @Override
    public void loadData(DataReader in) {
        phase = in.getInt("Phase");
    }
}
