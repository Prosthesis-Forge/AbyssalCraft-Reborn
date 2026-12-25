package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.entity.MerchantOfferCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

/** The saved form of the trades of a remnant, whose items are always plain. */
final class SavedOffers {

    private SavedOffers() {}

    static void write(DataWriter out, MerchantOffers offers) {
        DataWriter.ListWriter entries = out.list("Entries");
        for (MerchantOffer offer : offers) {
            DataWriter entry = entries.add();
            writeStack(entry, "First", offer.getBaseCostA());
            writeStack(entry, "Second", offer.getCostB());
            writeStack(entry, "Result", offer.getResult());
            entry.putInt("Uses", offer.getUses());
            entry.putInt("MaxUses", offer.getMaxUses());
            entry.putInt("Xp", offer.getXp());
            entry.putFloat("PriceMultiplier", offer.getPriceMultiplier());
        }
    }

    static MerchantOffers read(DataReader in) {
        MerchantOffers offers = new MerchantOffers();
        for (DataReader entry : in.list("Entries")) {
            ItemStack first = readStack(entry, "First");
            ItemStack result = readStack(entry, "Result");
            if (first.isEmpty() || result.isEmpty()) continue;
            int maxUses = Math.max(1, entry.getInt("MaxUses"));
            MerchantOffer offer = MerchantOfferCompat.offer(first, readStack(entry, "Second"), result, maxUses,
                Math.max(0, entry.getInt("Xp")), entry.getFloat("PriceMultiplier"));
            int uses = Math.min(maxUses, entry.getInt("Uses"));
            for (int use = 0; use < uses; use++) offer.increaseUses();
            offers.add(offer);
        }
        return offers;
    }

    private static void writeStack(DataWriter out, String key, ItemStack stack) {
        if (stack.isEmpty()) return;
        out.putString(key + "Id", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        out.putInt(key + "Count", stack.getCount());
    }

    private static ItemStack readStack(DataReader in, String key) {
        ResourceLocation id = in.has(key + "Id") ? ResourceLocation.tryParse(in.getString(key + "Id")) : null;
        if (id == null) return ItemStack.EMPTY;
        return BuiltInRegistries.ITEM.getOptional(id)
            .map(item -> new ItemStack(item, Math.max(1, in.getInt(key + "Count")))).orElse(ItemStack.EMPTY);
    }
}
