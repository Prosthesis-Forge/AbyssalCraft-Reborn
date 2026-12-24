package com.shinoow.abyssalcraft.core.energy;

import java.util.Set;

import net.minecraft.core.BlockPos;

/**
 * Something that feeds energy to the collectors around it. Charms make it reach further, work longer or give more.
 */
public interface IEnergyManipulator {

    /** The quanta of Potential Energy this manipulator can move per transfer. */
    float getEnergyQuanta();

    /** Whether the manipulator currently has energy to transfer. */
    boolean canTransferPE();

    /** Positions of the collectors this manipulator feeds. */
    Set<BlockPos> getEnergyCollectors();

    /** Whether the amplifier boost is currently active. */
    boolean isActive();

    /** Accumulate transfer tolerance (wear) after a successful transfer. */
    void addTolerance(int amount);

    /** Current transfer tolerance; statues disrupt at 100 and depositioners at 200. */
    int getTolerance();

    /** Reset tolerance after a disruption or an administrative recovery. */
    default void resetTolerance() {
        setTolerance(0);
    }

    /** Restore tolerance from persistent data. */
    void setTolerance(int tolerance);

    /** The deity this manipulator is bound to, or {@code null}. */
    default DeityType getDeity() {
        return null;
    }

    /** Deity selected by the active charm, or {@code null}. */
    default DeityType getActiveDeity() {
        return null;
    }

    /** Amplifier selected by the active charm, or {@code null}. */
    default AmplifierType getActiveAmplifier() {
        return null;
    }

    /** Set or clear the charm deity. */
    default void setActiveDeity(DeityType deity) {}

    /** Set or clear the charm amplifier. */
    default void setActiveAmplifier(AmplifierType amplifier) {}

    /** Activate a charm once; an already-active manipulator ignores a second amplifier. */
    default boolean setActive(AmplifierType amplifier, DeityType deity) {
        if (isActive() || amplifier == null) {
            return false;
        }
        setActiveDeity(deity);
        setActiveAmplifier(amplifier);
        return true;
    }

    /** Clear the active charm state. */
    default boolean clearActive() {
        if (!isActive()) {
            return false;
        }
        setActiveDeity(null);
        setActiveAmplifier(null);
        return true;
    }

    /** Charm amplifier factor for {@code type} (0 = none). */
    default float getAmplifier(AmplifierType type) {
        return 0.0F;
    }
}
