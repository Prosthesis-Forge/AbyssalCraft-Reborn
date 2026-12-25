package com.shinoow.abyssalcraft.platform.item;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Supplier;

//? if forge {
import net.minecraftforge.common.ForgeSpawnEggItem;
//?} else {
/*import net.minecraft.world.item.SpawnEggItem;
*///?}

//? if neoforge && <26.1 {
/*import net.neoforged.neoforge.common.DeferredSpawnEggItem;
*///?}

/** The spawn eggs of the mod: one shape in the two colours of the creature. */
public final class SpawnEggCompat {

    public record Colors(int background, int spots) {}

    private static final Map<Item, Colors> COLORS = new IdentityHashMap<>();

    private SpawnEggCompat() {}

    public static Item create(Supplier<? extends EntityType<? extends Mob>> type, int background, int spots) {
        //? if forge {
        Item egg = new ForgeSpawnEggItem(type, background, spots, ItemCompat.properties());
        //?} else if <26.1 {
        /*Item egg = new DeferredSpawnEggItem(type, background, spots, ItemCompat.properties());
        *///?} else {
        /*Item egg = new SpawnEggItem(ItemCompat.properties()./^? if >=26.4 {^/spawns/^?} else {^//^spawnEgg^//^?}^/(type.get()));
        *///?}
        COLORS.put(egg, new Colors(background, spots));
        return egg;
    }

    /** The colours of an egg of the mod, or null. */
    @Nullable
    public static Colors colors(Item egg) {
        return COLORS.get(egg);
    }

    /** The spawn egg of the creature, or an empty stack. */
    public static ItemStack of(EntityType<?> type) {
        //? if >=26.1 {
        /*return SpawnEggItem.byId(type).map(ItemStack::new).orElse(ItemStack.EMPTY);
        *///?} else {
        Item egg = /*? if forge {*/ForgeSpawnEggItem.fromEntityType/*?} else {*//*SpawnEggItem.byId*//*?}*/(type);
        return egg == null ? ItemStack.EMPTY : new ItemStack(egg);
        //?}
    }
}
