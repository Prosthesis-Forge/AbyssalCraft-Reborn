package com.shinoow.abyssalcraft.platform.item;

import java.util.function.Supplier;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Both loaders ship a supplier-based variant with the same constructor shape but a different class. */
public final class SpawnEggCompat {

    private SpawnEggCompat() {}

    /** Build a spawn egg for {@code type} with the given background / highlight tint colours. */
    public static Item create(Supplier<? extends EntityType<? extends Mob>> type, int background, int highlight) {
        //? if forge {
        return new net.minecraftforge.common.ForgeSpawnEggItem(type, background, highlight, new Item.Properties());
        //?} else {
        /*return new net.neoforged.neoforge.common.DeferredSpawnEggItem(type, background, highlight, new Item.Properties());
        *///?}
    }

    /** The spawn egg of the creature, or an empty stack. */
    public static ItemStack of(EntityType<?> type) {
        //? if forge {
        Item egg = net.minecraftforge.common.ForgeSpawnEggItem.fromEntityType(type);
        //?} else {
        /*Item egg = net.minecraft.world.item.SpawnEggItem.byId(type);
        *///?}
        return egg == null ? ItemStack.EMPTY : new ItemStack(egg);
    }
}
