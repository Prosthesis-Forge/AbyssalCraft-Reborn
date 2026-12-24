package com.shinoow.abyssalcraft.core.energy;

/** What a charm improves about a statue: how far it reaches, how often it gives, or how much. */
public enum AmplifierType {
    RANGE(4.0F, 6.0F),
    DURATION(2.0F, 4.0F),
    POWER(1.5F, 2.5F);

    private final float bonus;
    private final float matchingBonus;

    AmplifierType(float bonus, float matchingBonus) {
        this.bonus = bonus;
        this.matchingBonus = matchingBonus;
    }

    /** What a charm adds, more so on the statue of its own deity. */
    public float bonus(boolean matchingDeity) {
        return matchingDeity ? matchingBonus : bonus;
    }
}
