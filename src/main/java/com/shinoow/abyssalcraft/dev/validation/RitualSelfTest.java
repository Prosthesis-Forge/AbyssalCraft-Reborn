package com.shinoow.abyssalcraft.dev.validation;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import com.shinoow.abyssalcraft.content.ritual.Ritual;
import com.shinoow.abyssalcraft.content.ritual.Ritual.Kind;
import com.shinoow.abyssalcraft.content.ritual.RitualAltarBlockEntity;
import com.shinoow.abyssalcraft.content.ritual.Rituals;

import net.minecraft.core.registries.BuiltInRegistries;

/** Checks the table of the rituals. */
public final class RitualSelfTest {

    private RitualSelfTest() {}

    public static void run() {
        Set<String> ids = new HashSet<>();
        Set<String> unknown = new TreeSet<>();
        Map<Kind, Integer> kinds = new EnumMap<>(Kind.class);
        for (Ritual ritual : Rituals.ALL) {
            require(ids.add(ritual.id()), "two rituals are called " + ritual.id());
            kinds.merge(ritual.kind(), 1, Integer::sum);
            Stream.concat(Stream.of(ritual.middle()), ritual.layout().stream()).flatMap(wanted -> wanted.items().stream())
                .filter(item -> !BuiltInRegistries.ITEM.containsKey(item)).forEach(item -> unknown.add(ritual.id() + " needs " + item));
            boolean makesItem = ritual.kind() == Kind.INFUSION || ritual.kind() == Kind.CREATION || ritual.kind() == Kind.TRANSFORMATION;
            if (makesItem ? !BuiltInRegistries.ITEM.containsKey(ritual.result()) : ritual.result() != null) unknown.add(ritual.id() + " makes " + ritual.result());
            var targets = ritual.kind() == Kind.POTION_AOE ? BuiltInRegistries.MOB_EFFECT : BuiltInRegistries.ENTITY_TYPE;
            ritual.targets().stream().filter(target -> !targets.containsKey(target)).forEach(target -> unknown.add(ritual.id() + " is about " + target));
        }
        require(unknown.isEmpty(), String.join(", ", unknown));
        for (Kind kind : Kind.values()) require(kinds.containsKey(kind) && Rituals.hasAction(kind), "no ritual or no action for " + kind);
        require(kinds.get(Kind.INFUSION) == 44 && kinds.get(Kind.CREATION) == 3 && Rituals.ALL.size() == 66, "the number of rituals changed: " + kinds);
        require(RitualAltarBlockEntity.duration(5000, 100) == 20 && RitualAltarBlockEntity.duration(5000, 5000) == 200
            && RitualAltarBlockEntity.duration(20000, 5000) == 60 && RitualAltarBlockEntity.duration(5000, 0) == 20,
            "a ritual does not take a second for each tenth of the book");
        System.out.println("RR_RITUAL_SELF_TEST_OK rituals=" + Rituals.ALL.size() + " kinds=" + kinds.size());
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
