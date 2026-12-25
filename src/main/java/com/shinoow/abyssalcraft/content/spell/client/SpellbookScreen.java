package com.shinoow.abyssalcraft.content.spell.client;

import com.shinoow.abyssalcraft.content.spell.SpellbookMenu;
import com.shinoow.abyssalcraft.platform.client.MenuScreenCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** The page of the book on which spells are inscribed. */
public final class SpellbookScreen extends MenuScreenCompat<SpellbookMenu> {

    public SpellbookScreen(SpellbookMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, "container/spellbook", 238);
    }
}
