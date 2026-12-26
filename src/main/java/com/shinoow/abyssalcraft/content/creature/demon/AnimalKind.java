package com.shinoow.abyssalcraft.content.creature.demon;

import com.shinoow.abyssalcraft.core.registry.ModSounds;
import net.minecraft.sounds.SoundEvent;

import java.util.Locale;

/** Size, health and sounds of the animals that have an evil and a demon form. */
public enum AnimalKind {

    CHICKEN(0.3F, 0.7F, 10.0D, "white_wool"),
    COW(0.9F, 1.3F, 15.0D, "brown_wool"),
    PIG(0.9F, 0.9F, 15.0D, "pink_wool"),
    SHEEP(0.9F, 1.3F, 12.0D, "white_wool");

    private final float width;
    private final float height;
    private final double health;
    private final String hide;

    AnimalKind(float width, float height, double health, String hide) {
        this.width = width;
        this.height = height;
        this.health = health;
        this.hide = "minecraft:" + hide;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }
    public SoundEvent ambient() { return sound("ambient"); }
    public SoundEvent death() { return sound("death"); }
    public SoundEvent step() { return sound("step"); }
    public float width() { return width; }
    public float height() { return height; }
    public double health() { return health; }
    /** The id of a block with the colour of the ordinary animal. */
    public String hide() { return hide; }

    private SoundEvent sound(String kind) {
        return ModSounds.vanilla("entity." + id() + "." + kind);
    }
}
