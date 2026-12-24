package com.shinoow.abyssalcraft.core.energy;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;

import java.util.LinkedHashSet;
import java.util.Set;

import net.minecraft.core.BlockPos;

/** Persistent state shared by statue and depositioner PE manipulators. */
public final class ManipulatorState {

    private static final int MAX_COLLECTORS = 20;

    private final Set<BlockPos> collectors = new LinkedHashSet<>();
    private int tolerance;
    private DeityType activeDeity;
    private AmplifierType activeAmplifier;

    public Set<BlockPos> collectors() {
        return collectors;
    }

    public int tolerance() {
        return tolerance;
    }

    public void setTolerance(int tolerance) {
        this.tolerance = Math.max(0, tolerance);
    }

    public DeityType activeDeity() {
        return activeDeity;
    }

    public void setActiveDeity(DeityType activeDeity) {
        this.activeDeity = activeDeity;
    }

    public AmplifierType activeAmplifier() {
        return activeAmplifier;
    }

    public void setActiveAmplifier(AmplifierType activeAmplifier) {
        this.activeAmplifier = activeAmplifier;
    }

    public void save(DataWriter out) {
        out.putInt("Tolerance", tolerance);
        out.putString("ActiveDeity", activeDeity == null ? "" : activeDeity.name());
        out.putString("ActiveAmplifier", activeAmplifier == null ? "" : activeAmplifier.name());
        out.putLongs("EnergyCollectors", collectors.stream().mapToLong(BlockPos::asLong).toArray());
    }

    public void load(DataReader in) {
        setTolerance(in.getInt("Tolerance"));
        activeDeity = parseEnum(DeityType.class, in.getString("ActiveDeity"));
        activeAmplifier = parseEnum(AmplifierType.class, in.getString("ActiveAmplifier"));
        collectors.clear();
        long[] positions = in.getLongs("EnergyCollectors");
        for (int index = 0; index < Math.min(positions.length, MAX_COLLECTORS); index++) {
            collectors.add(BlockPos.of(positions[index]));
        }
    }

    private static <T extends Enum<T>> T parseEnum(Class<T> type, String name) {
        if (name.isEmpty()) {
            return null;
        }
        try {
            return Enum.valueOf(type, name);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}