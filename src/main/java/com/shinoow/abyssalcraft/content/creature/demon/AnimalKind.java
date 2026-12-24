package com.shinoow.abyssalcraft.content.creature.demon;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/** Size, health and sounds of the animals that have an evil and a demon form. */
public enum AnimalKind {

    CHICKEN("chicken", SoundEvents.CHICKEN_AMBIENT, SoundEvents.CHICKEN_DEATH, SoundEvents.CHICKEN_STEP, 0.3F, 0.7F, 10.0D),
    COW("cow", SoundEvents.COW_AMBIENT, SoundEvents.COW_DEATH, SoundEvents.COW_STEP, 0.9F, 1.3F, 15.0D),
    PIG("pig", SoundEvents.PIG_AMBIENT, SoundEvents.PIG_DEATH, SoundEvents.PIG_STEP, 0.9F, 0.9F, 15.0D),
    SHEEP("sheep", SoundEvents.SHEEP_AMBIENT, SoundEvents.SHEEP_DEATH, SoundEvents.SHEEP_STEP, 0.9F, 1.3F, 12.0D);

    private final String id;
    private final SoundEvent ambient;
    private final SoundEvent death;
    private final SoundEvent step;
    private final float width;
    private final float height;
    private final double health;

    AnimalKind(String id, SoundEvent ambient, SoundEvent death, SoundEvent step, float width, float height, double health) {
        this.id = id;
        this.ambient = ambient;
        this.death = death;
        this.step = step;
        this.width = width;
        this.height = height;
        this.health = health;
    }

    public String id() { return id; }
    public SoundEvent ambient() { return ambient; }
    public SoundEvent death() { return death; }
    public SoundEvent step() { return step; }
    public float width() { return width; }
    public float height() { return height; }
    public double health() { return health; }
}
