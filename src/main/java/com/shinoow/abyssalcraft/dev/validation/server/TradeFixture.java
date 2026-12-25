package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.boss.RemnantMob;
import com.shinoow.abyssalcraft.content.creature.boss.RemnantTrades;
import com.shinoow.abyssalcraft.content.creature.boss.RemnantTrades.Profession;
import com.shinoow.abyssalcraft.platform.entity.EntityDataCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.item.EnchantmentDataCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;

import java.util.ArrayList;
import java.util.List;

/** Lets a remnant of every profession offer everything it can, and trades with one until it stocks up. */
public final class TradeFixture {

    private TradeFixture() {}

    public static void run(ServerLevel level) {
        int offers = 0;
        for (Profession profession : Profession.values()) offers += assortment(level, profession);
        restocking(level);
        System.out.println("RR_TRADE_OK offers=" + offers);
    }

    private static int assortment(ServerLevel level, Profession profession) {
        List<MerchantOffer> known = new ArrayList<>();
        for (MerchantOffer offer; (offer = RemnantTrades.next(profession, known, level, level.getRandom())) != null; known.add(offer)) {
            require(!offer.getBaseCostA().isEmpty() && !offer.getResult().isEmpty()
                && offer.getBaseCostA().getCount() <= offer.getBaseCostA().getMaxStackSize(),
                profession + " offers " + offer.getResult() + " for " + offer.getBaseCostA());
            require(!offer.getResult().is(Items.ENCHANTED_BOOK) || !EnchantmentDataCompat.read(offer.getResult()).isEmpty(),
                "a librarian sells a book without an enchantment");
        }
        require(known.size() >= 5, profession + " offers only " + known.size() + " things");
        return known.size();
    }

    private static void restocking(ServerLevel level) {
        RemnantMob banker = (RemnantMob) MobSpawnCompat.create(BossEntities.REMNANT.get(), level);
        banker.setPos(360.5D, LevelCompat.top(level) - 8, 340.5D);
        banker.setNoGravity(true);
        banker.setProfession(Profession.BANKER);
        level.addFreshEntity(banker);
        try {
            require(banker.getOffers().size() == 1, "a new remnant has " + banker.getOffers().size() + " offers");
            MerchantOffer offer = banker.getOffers().get(0);
            while (!offer.isOutOfStock()) banker.notifyTrade(offer);
            for (int tick = 0; tick < 60; tick++) banker.aiStep();
            require(banker.getOffers().size() == 2 && !banker.getOffers().get(1).isOutOfStock(),
                "a remnant has " + banker.getOffers().size() + " offers after a trade");
            for (int tick = 0; tick < 60; tick++) banker.aiStep();
            require(banker.getOffers().size() == 2, "a remnant makes new offers without a trade");

            CompoundTag saved = EntityDataCompat.save(banker);
            RemnantMob loaded = (RemnantMob) MobSpawnCompat.create(BossEntities.REMNANT.get(), level);
            EntityDataCompat.load(loaded, saved);
            require(loaded.getProfession() == Profession.BANKER && loaded.getOffers().size() == 2,
                "a loaded remnant is a " + loaded.getProfession() + " with " + loaded.getOffers().size() + " offers");
        } finally {
            banker.discard();
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("RR_TRADE_FAIL " + message);
    }
}
