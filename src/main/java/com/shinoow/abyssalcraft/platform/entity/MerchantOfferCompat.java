package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;

//? if >=1.21 {
/*import java.util.Optional;
import net.minecraft.world.item.trading.ItemCost;
*///?}

/** Builds trades; from 1.21 on their price is no longer a plain item stack. */
public final class MerchantOfferCompat {

    private MerchantOfferCompat() {}

    public static MerchantOffer offer(ItemStack firstCost, ItemStack secondCost, ItemStack result,
                                      int maxUses, int xp, float priceMultiplier) {
        //? if >=1.21 {
        /*ItemCost first = new ItemCost(firstCost.getItem(), firstCost.getCount());
        Optional<ItemCost> second = secondCost.isEmpty()
            ? Optional.empty()
            : Optional.of(new ItemCost(secondCost.getItem(), secondCost.getCount()));
        return new MerchantOffer(first, second, result.copy(), 0, maxUses, xp, priceMultiplier);
        *///?} else {
        return new MerchantOffer(firstCost.copy(), secondCost.copy(), result.copy(), 0, maxUses, xp,
            priceMultiplier);
        //?}
    }

    public static MerchantOffer increaseMaxUses(MerchantOffer source, int additionalUses) {
        int maxUses = source.getMaxUses() + Math.max(0, additionalUses);
        MerchantOffer replacement = offer(source.getBaseCostA(), source.getCostB(), source.getResult(),
            maxUses, source.getXp(), source.getPriceMultiplier());
        for (int use = 0; use < source.getUses(); use++) replacement.increaseUses();
        return replacement;
    }
}
