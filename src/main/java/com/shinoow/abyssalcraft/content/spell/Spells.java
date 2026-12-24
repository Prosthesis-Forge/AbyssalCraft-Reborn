package com.shinoow.abyssalcraft.content.spell;

import java.util.function.Supplier;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.spell.ManifestSpell;
import com.shinoow.abyssalcraft.core.spell.SpellManifest;
import com.shinoow.abyssalcraft.core.spell.SpellRegistry;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.menu.MenuCompat;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;

/** Registers the spells, what they do, and the spellbook they are written in. */
public final class Spells {

    private Spells() {}

    public static final ModRegistrar<MenuType<?>> MENUS = ModRegistrar.of(Registries.MENU, ModInfo.MOD_ID);
    public static final Supplier<MenuType<SpellbookMenu>> SPELLBOOK_MENU =
        MENUS.register("spellbook", () -> MenuCompat.create(SpellbookMenu::new));

    public static void bootstrap() {
        SpellBehaviors.bootstrap();
        SpellRegistry registry = SpellRegistry.instance();
        for (SpellManifest manifest : SpellManifestCatalog.entries()) {
            registry.registerSpell(new ManifestSpell(manifest));
        }
        for (SpellManifest manifest : SpellManifestCatalog.entries()) {
            for (String alias : manifest.aliases()) registry.registerAlias(alias, manifest.id());
        }
    }
}