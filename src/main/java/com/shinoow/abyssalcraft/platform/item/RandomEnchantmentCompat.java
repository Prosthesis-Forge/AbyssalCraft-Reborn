package com.shinoow.abyssalcraft.platform.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

//? if <26.1 {
import net.minecraft.world.item.EnchantedBookItem;
//?}

//? if >=1.21 {
/*import java.util.Optional;
import com.shinoow.abyssalcraft.platform.data.RegistryCompat;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EnchantmentTags;
*///?} else {
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
//?}

/** Enchants items at random; from 1.21 on the enchantments belong to a world. */
public final class RandomEnchantmentCompat {

    /** An enchanted book and the level of its enchantment. */
    public record Book(ItemStack stack, int level) {}

    private RandomEnchantmentCompat() {}

    /** Enchants an item with anything that fits it, treasures included. */
    public static ItemStack enchant(ServerLevel level, RandomSource random, ItemStack stack, int power) {
        //? if >=1.21 {
        /*return EnchantmentHelper.enchantItem(random, stack, power, level.registryAccess(), Optional.empty());
        *///?} else {
        return EnchantmentHelper.enchantItem(random, stack, power, true);
        //?}
    }

    /** A book with one of the enchantments that merchants may sell. */
    public static Book book(ServerLevel level, RandomSource random) {
        //? if >=1.21 {
        /*Holder<Enchantment> enchantment = RegistryCompat.registry(level, Registries.ENCHANTMENT)
            .getRandomElementOf(EnchantmentTags.TRADEABLE, random).orElseThrow();
        int power = Mth.nextInt(random, enchantment.value().getMinLevel(), enchantment.value().getMaxLevel());
        *///?} else {
        List<Enchantment> choices = BuiltInRegistries.ENCHANTMENT.stream().filter(Enchantment::isTradeable).toList();
        Enchantment enchantment = choices.get(random.nextInt(choices.size()));
        int power = Mth.nextInt(random, enchantment.getMinLevel(), enchantment.getMaxLevel());
        //?}
        return new Book(/*? if >=26.1 {*//*EnchantmentHelper.createBook*//*?} else {*/EnchantedBookItem.createForEnchantment/*?}*/(new EnchantmentInstance(enchantment, power)), power);
    }
}
