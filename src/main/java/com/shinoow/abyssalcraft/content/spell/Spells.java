package com.shinoow.abyssalcraft.content.spell;

import static com.shinoow.abyssalcraft.content.spell.Spell.Target.BLOCK;
import static com.shinoow.abyssalcraft.content.spell.Spell.Target.ENTITY;
import static com.shinoow.abyssalcraft.content.spell.Spell.Target.ENTITY_OR_SELF;
import static com.shinoow.abyssalcraft.content.spell.Spell.Target.SELF;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.recipe.Requirement;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.menu.MenuCompat;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;

/** The spells, and the spellbook they are written in. */
public final class Spells {

    private Spells() {}

    public static final ModRegistrar<MenuType<?>> MENUS = ModRegistrar.of(Registries.MENU, ModInfo.MOD_ID);
    public static final Supplier<MenuType<SpellbookMenu>> SPELLBOOK_MENU =
        MENUS.register("spellbook", () -> MenuCompat.create(SpellbookMenu::new));

    public static final List<Spell> ALL = List.of(
        instant("entropy", 0, 0, ScrollType.GREATER, BLOCK, () -> ACConfig.entropy_spell.get(), SpellEffects::entropy,
            "coal", "abyssalcraft:darkstone_cobblestone"),
        charged("lifedrain", 100, ScrollType.BASIC, ENTITY, () -> ACConfig.life_drain_spell.get(), SpellEffects::lifeDrain,
            "apple"),
        charged("mining", 500, ScrollType.BASIC, BLOCK, () -> ACConfig.mining_spell.get(), SpellEffects::mine,
            "wooden_pickaxe", "stone_pickaxe", "iron_pickaxe", "golden_pickaxe", "diamond_pickaxe"),
        instant("graspofcthulhu", 0, 20, ScrollType.LESSER, ENTITY, () -> ACConfig.grasp_of_cthulhu_spell.get(), SpellEffects::grasp,
            "cod"),
        charged("invisibility", 500, ScrollType.BASIC, ENTITY_OR_SELF, () -> ACConfig.invisibility_spell.get(), SpellEffects::hide,
            "glass_bottle"),
        charged("detachment", 100, ScrollType.MODERATE, ENTITY, () -> ACConfig.detachment_spell.get(), SpellEffects::detach,
            "iron_ingot"),
        charged("stealvigor", 500, ScrollType.BASIC, ENTITY, () -> ACConfig.steal_vigor_spell.get(), SpellEffects::stealVigor,
            "beef"),
        charged("sirenssong", 1000, ScrollType.LESSER, ENTITY, () -> ACConfig.sirens_song_spell.get(), SpellEffects::tame,
            "wheat"),
        charged("undeathtodust", 1000, ScrollType.MODERATE, ENTITY, () -> ACConfig.undeath_to_dust_spell.get(), SpellEffects::turnToDust,
            "bone"),
        charged("oozeremoval", 100, ScrollType.BASIC, SELF, () -> ACConfig.ooze_removal_spell.get(), SpellEffects::removeOoze,
            "sponge"),
        charged("teleporthostiles", 10000, ScrollType.GREATER, ENTITY, () -> ACConfig.teleport_hostile_spell.get(), SpellEffects::banish,
            "sugar"),
        instant("floating", 3, 15, ScrollType.BASIC, SELF, () -> ACConfig.floating_spell.get(), SpellEffects::lift,
            "feather", "feather"),
        charged("teleportHome", 1000, ScrollType.MODERATE, SELF, () -> ACConfig.teleport_home_spell.get(), SpellEffects::goHome,
            "#beds"),
        charged("compass", 1000, ScrollType.BASIC, SELF, () -> ACConfig.compass_spell.get(), SpellEffects::pointTheWay,
            "compass"));

    private static final Map<String, Spell> BY_ID = ALL.stream().collect(Collectors.toMap(Spell::id, Function.identity()));

    /** The spell with the id, or null. */
    public static Spell get(String id) {
        return BY_ID.get(id);
    }

    private static Spell instant(String id, int book, int energy, ScrollType scroll, Spell.Target target, Supplier<Boolean> option,
                                 Spell.Effect effect, String... reagents) {
        return new Spell(id, book, energy, scroll, target, false, reagents(reagents), option, effect);
    }

    private static Spell charged(String id, int energy, ScrollType scroll, Spell.Target target, Supplier<Boolean> option,
                                 Spell.Effect effect, String... reagents) {
        return new Spell(id, 0, energy, scroll, target, true, reagents(reagents), option, effect);
    }

    private static List<Requirement> reagents(String... ids) {
        return Stream.of(ids).map(id -> id.startsWith("#") ? Requirement.tag(id.substring(1)) : Requirement.item(id)).toList();
    }
}
