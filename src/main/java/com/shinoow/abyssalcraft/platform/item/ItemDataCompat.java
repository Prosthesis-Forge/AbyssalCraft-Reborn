package com.shinoow.abyssalcraft.platform.item;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.data.DataCompat;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

//? if >=1.21 {
/*import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
*///?}

//? if >=26.1 {
/*import com.google.common.collect.MapMaker;

import java.util.Map;
*///?}

/** The data of the mod on an item stack. {@code registries} is only needed for data that holds item stacks. */
public final class ItemDataCompat {

    private static final CompoundTag NONE = new CompoundTag();

    //? if >=26.1 {
    /*/^* The game only gives away copies of the data, which is slow for a full stone tablet. The data itself never changes. ^/
    private static final Map<CustomData, CompoundTag> VIEWS = new MapMaker().weakKeys().makeMap();
    *///?}

    private ItemDataCompat() {}

    public static DataReader read(ItemStack stack) {
        return read(stack, null);
    }

    public static DataReader read(ItemStack stack, HolderLookup.Provider registries) {
        return DataCompat.read(view(stack), registries);
    }

    public static void update(ItemStack stack, Consumer<DataWriter> change) {
        update(stack, null, change);
    }

    /** Adds what {@code change} writes to the data of the stack. */
    public static void update(ItemStack stack, HolderLookup.Provider registries, Consumer<DataWriter> change) {
        edit(stack, tag -> DataCompat.add(tag, registries, change));
    }

    public static void remove(ItemStack stack, String... keys) {
        edit(stack, tag -> {
            for (String key : keys) tag.remove(key);
        });
    }

    /** Gives {@code to} everything that sets {@code from} apart from a new item, except wear: data, name, enchantments. */
    public static void upgrade(ItemStack from, ItemStack to) {
        //? if >=1.21 {
        /*to.applyComponents(from.getComponentsPatch());
        *///?} else {
        if (from.hasTag()) to.setTag(from.getTag().copy());
        //?}
        if (to.isDamaged()) to.setDamageValue(0);
    }

    /** A number that changes when the data of the stack does. */
    public static int hash(ItemStack stack) {
        return view(stack).hashCode();
    }

    public static float getFloat(ItemStack stack, String key) {
        return read(stack).getFloat(key);
    }

    public static void putFloat(ItemStack stack, String key, float value) {
        update(stack, data -> data.putFloat(key, value));
    }

    public static int getInt(ItemStack stack, String key, int fallback) {
        return read(stack).getInt(key, fallback);
    }

    public static void putInt(ItemStack stack, String key, int value) {
        update(stack, data -> data.putInt(key, value));
    }

    public static String getString(ItemStack stack, String key) {
        return read(stack).getString(key);
    }

    public static void putString(ItemStack stack, String key, String value) {
        update(stack, data -> data.putString(key, value));
    }

    /** Whether two stacks are the same item with the same data, whatever their counts. */
    public static boolean isSame(ItemStack first, ItemStack second) {
        //? if >=1.21 {
        /*return ItemStack.isSameItemSameComponents(first, second);
        *///?} else {
        return ItemStack.isSameItemSameTags(first, second);
        //?}
    }

    /** Like {@link #isSame}, but worn items count as new ones. */
    public static boolean isSameIgnoringDamage(ItemStack first, ItemStack second) {
        if (!ItemStack.isSameItem(first, second)) return false;
        ItemStack firstRepaired = first.copy();
        ItemStack secondRepaired = second.copy();
        firstRepaired.setDamageValue(0);
        secondRepaired.setDamageValue(0);
        return isSame(firstRepaired, secondRepaired);
    }

    /** Only for reading, because it can be the data itself. */
    private static CompoundTag view(ItemStack stack) {
        //? if >=1.21 {
        /*CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? NONE : /^? if >=26.1 {^//^VIEWS.computeIfAbsent(data, CustomData::copyTag)^//^?} else {^/data.getUnsafe()/^?}^/;
        *///?} else {
        CompoundTag tag = stack.getTag();
        return tag == null ? NONE : tag;
        //?}
    }

    private static void edit(ItemStack stack, Consumer<CompoundTag> change) {
        //? if >=1.21 {
        /*CustomData.update(DataComponents.CUSTOM_DATA, stack, change);
        *///?} else {
        change.accept(stack.getOrCreateTag());
        if (stack.getTag().isEmpty()) stack.setTag(null);
        //?}
    }
}
