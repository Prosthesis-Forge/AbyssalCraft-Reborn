package com.shinoow.abyssalcraft.content.creature.boss;

import javax.annotation.Nullable;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.MerchantOfferCompat;
import com.shinoow.abyssalcraft.platform.item.RandomEnchantmentCompat;

/** What the remnants buy and sell for the tokens of J'zahar. */
public final class RemnantTrades {

    /** The trades of a remnant, which offers one of them at first and more with time. */
    public enum Profession {

        FARMER(
            buys(0.9F, "minecraft:wheat", 18, 21),
            buys(0.5F, "minecraft:white_wool", 14, 21),
            buys(0.5F, "minecraft:chicken", 14, 17),
            buys(0.4F, "minecraft:cooked_cod", 9, 12),
            hands(0.9F, "minecraft:bread", 3, 4),
            hands(0.3F, "minecraft:melon_slice", 5, 8),
            hands(0.3F, "minecraft:apple", 5, 8),
            hands(0.3F, "minecraft:cookie", 8, 10),
            sells(0.3F, "minecraft:shears", 3, 3),
            sells(0.3F, "minecraft:flint_and_steel", 3, 3),
            hands(0.5F, "minecraft:arrow", 9, 12),
            new Trade(0.5F, (level, random) -> offer(stack("minecraft:gravel", 10), tokens(1),
                stack("minecraft:flint", between(random, 4, 5))))),
        LIBRARIAN(
            buys(0.8F, "minecraft:paper", 24, 35),
            buys(0.8F, "minecraft:book", 11, 12),
            buys(0.3F, "minecraft:written_book", 1, 1),
            sells(0.8F, "minecraft:bookshelf", 3, 3),
            hands(0.2F, "minecraft:glass", 4, 5),
            sells(0.2F, "minecraft:compass", 10, 11),
            sells(0.2F, "minecraft:clock", 10, 11),
            sells(0.3F, "necronomicon", 10, 11),
            sells(0.2F, "abyssal_wasteland_necronomicon", 10, 11),
            sells(0.1F, "dreadlands_necronomicon", 10, 11),
            inscribes("minecraft:book", "basic_scroll"),
            inscribes("basic_scroll", "lesser_scroll"),
            inscribes("lesser_scroll", "moderate_scroll"),
            new Trade(0.07F, RemnantTrades::enchantedBook)),
        PRIEST(
            sells(0.3F, "minecraft:ender_eye", 7, 10),
            hands(0.2F, "minecraft:experience_bottle", 2, 4),
            hands(0.4F, "minecraft:redstone", 2, 4),
            hands(0.3F, "minecraft:glowstone", 2, 3),
            buys(0.7F, "minecraft:rotten_flesh", 16, 27),
            buys(0.7F, "coralium_plagued_flesh", 16, 27),
            buys(0.7F, "dread_fragment", 16, 27),
            buys(0.7F, "omothol_ghoul_flesh", 32, 59),
            buys(0.3F, "rotten_anti_flesh", 8, 13),
            sells(0.4F, "charm", 1, 1),
            sells(1.0F, "cthulhucharm", 8, 8),
            sells(1.0F, "hasturcharm", 8, 8),
            sells(1.0F, "jzaharcharm", 8, 8),
            sells(1.0F, "azathothcharm", 8, 8),
            sells(1.0F, "nyarlathotepcharm", 8, 8),
            sells(1.0F, "yogsothothcharm", 8, 8),
            sells(1.0F, "shubniggurathcharm", 8, 8),
            sells(0.1F, "staff_of_rending", 20, 24),
            swaps(0.1F, "greater_scroll", "liquid_antimatter_bucket", "antimatter_scroll"),
            swaps(0.1F, "greater_scroll", "oblivion_catalyst", "oblivion_scroll"),
            enchants("ethaxium_sword"),
            enchants("ethaxium_chestplate"),
            enchants("ethaxium_axe"),
            enchants("ethaxium_pickaxe"),
            enchants("ethaxium_shovel")),
        BLACKSMITH(smith()),
        BUTCHER(
            buys(0.7F, "minecraft:coal", 16, 23),
            buys(0.5F, "minecraft:porkchop", 14, 17),
            buys(0.5F, "minecraft:beef", 14, 17),
            buys(0.5F, "minecraft:chicken", 14, 17),
            sells(0.4F, "minecraft:cookie", 1, 1),
            sells(0.1F, "minecraft:golden_carrot", 1, 1),
            sells(0.3F, "minecraft:pumpkin_pie", 1, 1),
            sells(0.3F, "minecraft:rabbit_stew", 1, 1),
            sells(0.3F, "minecraft:cake", 1, 1)),
        BANKER(
            changes("minecraft:iron_ingot", 3, "coin", 6),
            changes("minecraft:gold_ingot", 3, "coin", 12),
            changes("minecraft:emerald", 1, "coin", 8),
            changes("minecraft:diamond", 1, "coin", 32),
            changes("coin", 32, TOKEN, 1)),
        MASTER_BLACKSMITH(Stream.of(smith(),
                armor("plated_coralium", 4, 5, 10, 13, 8, 9), armor("dreadium_samurai", 7, 7, 16, 18, 11, 13))
            .flatMap(Arrays::stream).toArray(Trade[]::new));

        private final List<Trade> trades;

        Profession(Trade... trades) {
            this.trades = List.of(trades);
        }
    }

    /** One thing that a profession may offer. The weight says how early it tends to come. */
    private record Trade(float weight, BiFunction<ServerLevel, RandomSource, MerchantOffer> offer) {}

    private static final String TOKEN = "token_of_jzahar";
    /** How often a remnant accepts an offer before it has to stock up. */
    private static final int USES = 7;
    private static final int SHARDS = 4;

    private RemnantTrades() {}

    /** Something new for the offers of a remnant, or null when it offers everything already. */
    @Nullable
    public static MerchantOffer next(Profession profession, List<MerchantOffer> known, ServerLevel level, RandomSource random) {
        List<Trade> left = new ArrayList<>(profession.trades);
        while (!left.isEmpty()) {
            MerchantOffer offer = draw(left, random).offer().apply(level, random);
            if (known.stream().noneMatch(old -> isSameTrade(old, offer))) return offer;
        }
        return null;
    }

    private static Trade draw(List<Trade> trades, RandomSource random) {
        double spot = random.nextDouble() * trades.stream().mapToDouble(Trade::weight).sum();
        int index = 0;
        while (index < trades.size() - 1 && (spot -= trades.get(index).weight()) >= 0.0D) index++;
        return trades.remove(index);
    }

    /** Whether both trade the same items, whatever their number. */
    static boolean isSameTrade(MerchantOffer first, MerchantOffer second) {
        return first.getBaseCostA().is(second.getBaseCostA().getItem())
            && first.getCostB().is(second.getCostB().getItem()) && first.getResult().is(second.getResult().getItem());
    }

    /** Several items for one token. */
    private static Trade buys(float weight, String item, int min, int max) {
        return new Trade(weight, (level, random) -> offer(stack(item, between(random, min, max)), ItemStack.EMPTY, tokens(1)));
    }

    /** One item for several tokens. */
    private static Trade sells(float weight, String item, int min, int max) {
        return new Trade(weight, (level, random) -> offer(tokens(between(random, min, max)), ItemStack.EMPTY, stack(item, 1)));
    }

    /** One token for several items. */
    private static Trade hands(float weight, String item, int min, int max) {
        return new Trade(weight, (level, random) -> offer(tokens(1), ItemStack.EMPTY, stack(item, between(random, min, max))));
    }

    private static Trade changes(String item, int count, String result, int results) {
        return new Trade(1.0F, (level, random) -> offer(stack(item, count), ItemStack.EMPTY, stack(result, results)));
    }

    private static Trade swaps(float weight, String first, String second, String result) {
        return new Trade(weight, (level, random) -> offer(stack(first, 1), stack(second, 1), stack(result, 1)));
    }

    /** Turns one scroll into the next better one. */
    private static Trade inscribes(String from, String to) {
        return new Trade(0.1F, (level, random) ->
            offer(stack(from, 1), tokens(3 * between(random, 1, 10) + 1), stack(to, 1)));
    }

    private static Trade enchants(String item) {
        return new Trade(0.05F, (level, random) -> offer(stack(item, 1), tokens(between(random, 2, 4)),
            RandomEnchantmentCompat.enchant(level, random, stack(item, 1), between(random, 5, 19))));
    }

    /** The better the enchantment, the higher its price. */
    private static MerchantOffer enchantedBook(ServerLevel level, RandomSource random) {
        RandomEnchantmentCompat.Book book = RandomEnchantmentCompat.book(level, random);
        int price = 2 + random.nextInt(5 + book.level() * 10) + 3 * book.level();
        return offer(stack("minecraft:book", 1), tokens(Math.min(price, 64)), book.stack());
    }

    private static Trade[] smith() {
        Trade[] metals = {
            buys(0.7F, "minecraft:coal", 16, 23),
            buys(0.5F, "abyssalnite_ingot", 8, 9),
            buys(0.5F, "refined_coralium_ingot", 8, 9),
            buys(0.5F, "dreadium_ingot", 8, 9),
            buys(0.3F, "ethaxium_ingot", 4, 5),
            sells(0.5F, "ethaxium_sword", 12, 13),
            sells(0.3F, "ethaxium_axe", 9, 11),
            sells(0.5F, "ethaxium_pickaxe", 10, 11),
            sells(0.2F, "ethaxium_shovel", 7, 7),
            sells(0.2F, "ethaxium_hoe", 7, 7),
            sells(0.1F, "ethaxium_boots", 5, 6),
            sells(0.1F, "ethaxium_helmet", 5, 6),
            sells(0.1F, "ethaxium_chestplate", 11, 14),
            sells(0.1F, "ethaxium_leggings", 9, 10),
            new Trade(0.2F, (level, random) -> MerchantOfferCompat.offer(tokens(64), ItemStack.EMPTY,
                stack("spirit_tablet_shard_" + random.nextInt(SHARDS), 1), 1, 1, 0.05F))};
        return metals;
    }

    /** The prices of the boots and the helmet, of the chestplate and of the leggings. */
    private static Trade[] armor(String set, int minSmall, int maxSmall, int minChest, int maxChest, int minLegs, int maxLegs) {
        return new Trade[] {
            sells(0.2F, set + "_boots", minSmall, maxSmall),
            sells(0.2F, set + "_helmet", minSmall, maxSmall),
            sells(0.2F, set + "_chestplate", minChest, maxChest),
            sells(0.2F, set + "_leggings", minLegs, maxLegs)};
    }

    private static MerchantOffer offer(ItemStack first, ItemStack second, ItemStack result) {
        return MerchantOfferCompat.offer(first, second, result, USES, 1, 0.05F);
    }

    private static ItemStack tokens(int count) {
        return stack(TOKEN, count);
    }

    private static ItemStack stack(String item, int count) {
        ResourceLocation id = item.indexOf(':') < 0 ? ACRef.id(item) : ACRef.parse(item);
        return new ItemStack(BuiltInRegistries.ITEM.getOptional(id)
            .orElseThrow(() -> new IllegalStateException("A remnant trades " + id + ", which does not exist")), count);
    }

    private static int between(RandomSource random, int min, int max) {
        return min + random.nextInt(max - min + 1);
    }
}
