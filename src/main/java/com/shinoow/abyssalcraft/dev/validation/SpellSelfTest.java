package com.shinoow.abyssalcraft.dev.validation;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.shinoow.abyssalcraft.content.spell.Spell;
import com.shinoow.abyssalcraft.content.spell.Spells;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/** Checks the table of spells: the ids, the reagents, and that no two spells are written the same way. */
public final class SpellSelfTest {

    private static final int SPELLS = 14;

    private SpellSelfTest() {}

    public static void run() {
        require(Spells.ALL.size() == SPELLS, "there are " + Spells.ALL.size() + " spells");
        Set<List<List<ResourceLocation>>> written = new HashSet<>();
        for (Spell spell : Spells.ALL) {
            require(Spells.get(spell.id()) == spell, "two spells are called " + spell.id());
            require(!spell.reagents().isEmpty() && spell.reagents().size() <= Spell.REAGENTS, spell.id() + " has no place for its reagents");
            for (var reagent : spell.reagents()) for (ResourceLocation item : reagent.items()) {
                require(BuiltInRegistries.ITEM.containsKey(item), spell.id() + " asks for " + item);
            }
            require(written.add(spell.reagents().stream().map(reagent -> reagent.items()).toList()),
                spell.id() + " is written like another spell");
        }
        System.out.println("RR_SPELL_SELF_TEST_OK spells=" + SPELLS);
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
