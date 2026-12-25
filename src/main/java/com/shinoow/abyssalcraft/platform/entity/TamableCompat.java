package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;

//? if >=26.1 {
/*import net.minecraft.world.entity.EntityReference;
*///?}

/** Compat: clear an animal's tamed state across the 1.20/1.21 signature change. */
public final class TamableCompat {

    private TamableCompat() {}

    public static boolean isOwner(Player player, OwnableEntity animal) {
        //? if >=26.1 {
        /*return animal.getOwnerReference() != null && animal.getOwnerReference().matches(player);
        *///?} else {
        return player.getUUID().equals(animal.getOwnerUUID());
        //?}
    }

    public static void untame(TamableAnimal animal) {
        //? if >=26.1 {
        /*animal.setOwner(null);
        *///?} else {
        animal.setOwnerUUID(null);
        //?}
        //? if >=1.21 {
        /*animal.setTame(false, true);
        *///?} else {
        animal.setTame(false);
        //?}
    }

    public static void tame(AbstractHorse horse, Player owner) {
        //? if >=26.1 {
        /*horse.setOwner(owner);
        *///?} else {
        horse.setOwnerUUID(owner.getUUID());
        //?}
        horse.setTamed(true);
    }

    /** Lets a wolf hunt a player for a while. */
    public static void enrage(Wolf wolf, Player player) {
        //? if >=26.1 {
        /*wolf.setPersistentAngerTarget(EntityReference.of(player));
        *///?} else {
        wolf.setPersistentAngerTarget(player.getUUID());
        //?}
        wolf.startPersistentAngerTimer();
        wolf.setTarget(player);
    }
}
