package com.shinoow.abyssalcraft.core.energy;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** A statue or a depositioner: it draws energy and feeds what is around it. {@link Manipulation} does the work. */
public interface IEnergyManipulator {

    /** Its charm, its collectors and its tolerance. */
    ManipulatorState manipulator();

    /** What the next transfer can carry, or 0 if there is nothing to give. */
    float getEnergyQuanta();

    /** A transfer took this much. A statue draws its energy from elsewhere and loses nothing. */
    default void spend(float energy) {}

    /** The deity of a statue, or null. */
    @Nullable
    default DeityType getDeity() {
        return null;
    }

    /** What the charm at work adds. */
    default float getAmplifier(AmplifierType type) {
        return manipulator().amplifier() == type ? type.bonus(getDeity() != null && manipulator().deity() == getDeity()) : 0.0F;
    }

    /** What the place adds, such as the pillars below. */
    default float getSupport(Level level, BlockPos pos, AmplifierType type) {
        return Manipulation.pillars(level, pos, type);
    }

    /** A transfer wears on it. */
    default void addTolerance(int amount) {
        manipulator().addTolerance(amount);
    }
}
