package com.shinoow.abyssalcraft.core.registry;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/** The sounds of the mod. */
public final class ModSounds {

    private ModSounds() {}

    /** {@code minecraft:sound_event} registrar in the AbyssalCraft namespace. */
    public static final ModRegistrar<SoundEvent> SOUNDS = ModRegistrar.of(Registries.SOUND_EVENT, ModInfo.MOD_ID);

    /** Sound-event ids (match {@code sounds.json} keys). */
    private static final String[] IDS = {
        "dreadguard.death", "dreadguard.idle", "dreadguard.hit", "dreadguard.barf",
        "ghoul.normal.idle", "ghoul.hit", "ghoul.death",
        "ghoul.pete.idle", "ghoul.wilson.idle", "ghoul.orange.idle",
        "sacthoth.death", "shadow.death", "shadow.hit",
        "remnant.scream", "remnant.yes", "remnant.no", "remnant.priest.chant",
        "shoggoth.idle", "shoggoth.hit", "shoggoth.death", "shoggoth.step",
        "shoggoth.shoot", "shoggoth.consume", "shoggoth.birth",
        "jzahar.idle", "jzahar.hit", "jzahar.death", "jzahar.charge", "jzahar.blast", "jzahar.shout",
        "jzahar.earthquake", "jzahar.implosion", "jzahar.black_hole",
        "chant.cthulhu", "chant.yog_sothoth_1", "chant.yog_sothoth_2",
        "chant.hastur_1", "chant.hastur_2", "chant.sleeping", "chant.cthugha",
        "dreadspawn.idle", "dreadspawn.hit", "dreadspawn.death",
        "abyssalzombie.idle", "abyssalzombie.hit", "abyssalzombie.death",
        "antiplayer.hurt", "misc.compass"
    };

    /** Every registered sound event, keyed by its id (for downstream wiring). */
    public static final Map<String, Supplier<SoundEvent>> EVENTS = new LinkedHashMap<>();

    static {
        for (String id : IDS) {
            EVENTS.put(id, SOUNDS.register(id, () -> SoundEvent.createVariableRangeEvent(ACRef.id(id))));
        }
    }

    /** A sound of the game itself, by its id such as {@code entity.item.break}. */
    public static SoundEvent vanilla(String id) {
        return BuiltInRegistries.SOUND_EVENT.get(ACRef.vanilla(id));
    }

    /** Resolve a registered {@link SoundEvent} by its id. Id must be in {@link #IDS}. */
    public static SoundEvent event(String id) {
        return EVENTS.get(id).get();
    }
}
