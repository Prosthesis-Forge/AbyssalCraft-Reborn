package com.shinoow.abyssalcraft.core.knowledge;

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.player.ProgressTrigger;

import java.util.List;

/** What a player can achieve that vanilla has no advancement trigger for. */
public final class Milestones {

    /** A Necronomicon turned a formation of stones into a ritual altar. */
    public static final ProgressTrigger ALTAR_BUILT = trigger("altar_built");
    /** A ritual succeeded: {@code ritual} is its name and {@code kind} the kind of ritual. */
    public static final ProgressTrigger RITUAL_PERFORMED = trigger("ritual_performed");
    /** The way into the lair of Cha'garoth is open. */
    public static final ProgressTrigger LAIR_OPENED = trigger("lair_opened");
    /** The one who waited in a structure noticed the player: {@code boss} is the id of the creature. */
    public static final ProgressTrigger BOSS_AWAKENED = trigger("boss_awakened");

    public static final List<ProgressTrigger> ALL = List.of(ALTAR_BUILT, RITUAL_PERFORMED, LAIR_OPENED, BOSS_AWAKENED);

    private Milestones() {}

    private static ProgressTrigger trigger(String name) {
        return new ProgressTrigger(ACRef.id(name));
    }
}
