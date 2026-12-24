package com.shinoow.abyssalcraft.core.energy;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;

import java.util.LinkedHashSet;
import java.util.Set;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;

/** What a statue or a depositioner remembers: the charm that works on it, the collectors it feeds and its tolerance. */
public final class ManipulatorState {

    private final Runnable changed;
    private final Set<BlockPos> collectors = new LinkedHashSet<>();
    private int tolerance;
    @Nullable
    private AmplifierType amplifier;
    @Nullable
    private DeityType deity;

    /** @param changed is told that there is something to save */
    public ManipulatorState(Runnable changed) {
        this.changed = changed;
    }

    /** Where the collectors stand that it feeds. */
    public Set<BlockPos> collectors() {
        return collectors;
    }

    public int tolerance() {
        return tolerance;
    }

    /** What the charm at work improves, or null without one. */
    @Nullable
    public AmplifierType amplifier() {
        return amplifier;
    }

    /** The deity of the charm at work, or null. */
    @Nullable
    public DeityType deity() {
        return deity;
    }

    public boolean isActive() {
        return amplifier != null;
    }

    /** Puts a charm to work, unless there is one already. */
    public boolean activate(AmplifierType newAmplifier, @Nullable DeityType newDeity) {
        if (isActive()) return false;
        setCharm(newAmplifier, newDeity);
        return true;
    }

    /** Takes the charm away, if there is one. */
    public boolean deactivate() {
        if (!isActive()) return false;
        setCharm(null, null);
        return true;
    }

    private void setCharm(@Nullable AmplifierType newAmplifier, @Nullable DeityType newDeity) {
        amplifier = newAmplifier;
        deity = newDeity;
        changed.run();
    }

    /** A transfer wears on it, twice as much while a charm is at work. */
    public void addTolerance(int amount) {
        tolerance += isActive() ? amount * 2 : amount;
        changed.run();
    }

    /** Whether the tolerance has reached the limit. It then starts anew. */
    public boolean overflows(int limit) {
        if (tolerance < limit) return false;
        tolerance = 0;
        changed.run();
        return true;
    }

    public void save(DataWriter out) {
        out.putInt("Tolerance", tolerance);
        if (amplifier != null) out.putEnum("ActiveAmplifier", amplifier);
        if (deity != null) out.putEnum("ActiveDeity", deity);
        out.putLongs("EnergyCollectors", collectors.stream().mapToLong(BlockPos::asLong).toArray());
    }

    public void load(DataReader in) {
        tolerance = in.getInt("Tolerance");
        amplifier = in.getEnum("ActiveAmplifier", AmplifierType.class, null);
        deity = in.getEnum("ActiveDeity", DeityType.class, null);
        collectors.clear();
        for (long pos : in.getLongs("EnergyCollectors")) collectors.add(BlockPos.of(pos));
    }
}
