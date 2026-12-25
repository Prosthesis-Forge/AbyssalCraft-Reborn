package com.shinoow.abyssalcraft.client;

import com.shinoow.abyssalcraft.content.equipment.SoulReaperItem;
import com.shinoow.abyssalcraft.content.equipment.SoulReaperItems;
import com.shinoow.abyssalcraft.content.equipment.ToolItems;
import com.shinoow.abyssalcraft.content.food.AntidoteItem;
import com.shinoow.abyssalcraft.content.food.FoodItems;
import com.shinoow.abyssalcraft.content.ritual.item.InterdimensionalCageItem;
import com.shinoow.abyssalcraft.content.ritual.item.RitualItems;
import com.shinoow.abyssalcraft.content.spell.ScrollItem;
import com.shinoow.abyssalcraft.content.spell.ScrollItems;
import com.shinoow.abyssalcraft.content.tablet.StoneTabletStorage;
import com.shinoow.abyssalcraft.content.tablet.TabletItems;
import com.shinoow.abyssalcraft.content.transfer.SpiritTabletStorage;
import com.shinoow.abyssalcraft.content.transfer.TransferContent;
import com.shinoow.abyssalcraft.platform.client.ItemPropertyCompat;

import java.util.function.Supplier;

/** The properties that item models choose between. */
final class ClientItemProperties {

    private ClientItemProperties() {}

    @SuppressWarnings("unchecked")
    static void queue() {
        ItemPropertyCompat.queue("inscribed", stack -> ScrollItem.spell(stack) == null ? 0.0F : 1.0F,
            ScrollItems.ALL.toArray(Supplier[]::new));
        ItemPropertyCompat.queue("cursed", stack -> StoneTabletStorage.isCursed(stack) ? 1.0F : 0.0F, TabletItems.STONE_TABLET);
        ItemPropertyCompat.queue("content", AntidoteItem::visualContent, FoodItems.CORALIUM_ANTIDOTE, FoodItems.DREAD_ANTIDOTE);
        ItemPropertyCompat.queue("captured", stack -> InterdimensionalCageItem.hasCreature(stack) ? 1.0F : 0.0F,
            RitualItems.INTERDIMENSIONAL_CAGE);
        ItemPropertyCompat.queue("level", stack -> soulReaperLevel(SoulReaperItem.souls(stack)), SoulReaperItems.SOUL_REAPER_BLADE);
        ItemPropertyCompat.queue("mode", stack -> SpiritTabletStorage.mode(stack).ordinal() / 2.0F, TransferContent.SPIRIT_TABLET);
        ItemPropertyCompat.queueBow(ToolItems.CORALIUM_LONGBOW);
    }

    private static float soulReaperLevel(int souls) {
        if (souls >= 1000) return 1.0F;
        if (souls >= 500) return 0.8F;
        if (souls >= 250) return 0.6F;
        if (souls >= 125) return 0.4F;
        return souls >= 60 ? 0.2F : 0.0F;
    }
}
