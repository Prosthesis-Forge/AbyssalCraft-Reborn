package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

//? if <1.21 {
import java.nio.charset.StandardCharsets;
import java.util.UUID;
//?}

/** Attribute modifiers under a readable id. */
public final class AttributeCompat {

    private AttributeCompat() {}

    /**
     * Raises the base value by the fraction {@code amount} for good.
     *
     * @return whether the attribute exists and had no bonus with this id yet
     */
    public static boolean addLastingBonus(AttributeInstance attribute, ResourceLocation id, double amount) {
        if (attribute == null) return false;
        //? if >=1.21 {
        /*if (attribute.hasModifier(id)) return false;
        attribute.addPermanentModifier(
            new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        *///?} else {
        UUID uuid = uuid(id);
        if (attribute.getModifier(uuid) != null) return false;
        attribute.addPermanentModifier(
            new AttributeModifier(uuid, id.toString(), amount, AttributeModifier.Operation.MULTIPLY_BASE));
        //?}
        return true;
    }

    /** Raises the base value by the fraction {@code amount} until the creature is unloaded, or ends that. */
    public static void setBonus(AttributeInstance attribute, ResourceLocation id, double amount, boolean active) {
        if (attribute == null) return;
        //? if >=1.21 {
        /*attribute.removeModifier(id);
        if (active) {
            attribute.addTransientModifier(
                new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
        *///?} else {
        UUID uuid = uuid(id);
        attribute.removeModifier(uuid);
        if (active) {
            attribute.addTransientModifier(
                new AttributeModifier(uuid, id.toString(), amount, AttributeModifier.Operation.MULTIPLY_BASE));
        }
        //?}
    }

    /** Adds a number to the value until the creature is unloaded. With 0 it ends that. */
    public static void setExtra(AttributeInstance attribute, ResourceLocation id, double amount) {
        if (attribute == null) return;
        //? if >=1.21 {
        /*attribute.removeModifier(id);
        if (amount != 0.0D) attribute.addTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
        *///?} else {
        UUID uuid = uuid(id);
        attribute.removeModifier(uuid);
        if (amount != 0.0D) {
            attribute.addTransientModifier(new AttributeModifier(uuid, id.toString(), amount, AttributeModifier.Operation.ADDITION));
        }
        //?}
    }

    //? if <1.21 {
    private static UUID uuid(ResourceLocation id) {
        return UUID.nameUUIDFromBytes(id.toString().getBytes(StandardCharsets.UTF_8));
    }
    //?}
}
