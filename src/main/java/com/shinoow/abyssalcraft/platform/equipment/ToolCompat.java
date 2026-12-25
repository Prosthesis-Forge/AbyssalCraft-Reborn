package com.shinoow.abyssalcraft.platform.equipment;

import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

//? if forge {
import net.minecraft.world.item.Tiers;
import net.minecraftforge.common.TierSortingRegistry;
import java.util.List;
//?} else {
/*import net.minecraft.tags.BlockTags;
*///?}

//? if >=26.1 {
/*import net.minecraft.world.item.ToolMaterial;
*///?} else {
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
//?}

//? if <26.4 {
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.ShovelItem;
//?}

/** Tools and what they are made of. */
public final class ToolCompat {

    private ToolCompat() {}

    /** What a set of tools or a weapon is made of. The items in the tag {@code repairs/<name>} mend it. */
    public static final class Material {

        final /*? if >=26.1 {*//*ToolMaterial*//*?} else {*/Tier/*?}*/ kind;
        final boolean enchantable;

        private Material(/*? if >=26.1 {*//*ToolMaterial*//*?} else {*/Tier/*?}*/ kind, boolean enchantable) {
            this.kind = kind;
            this.enchantable = enchantable;
        }
    }

    /**
     * A material that mines what the material {@code below} it mines, and what asks for a tool of its own. Forge keeps the
     * materials in an order, newer versions name in the tag {@code incorrect_for_<name>_tool} what one cannot mine.
     */
    public static Material tools(String name, ResourceLocation below, int level, int uses, float speed, float attackBonus, int enchantValue) {
        //? if forge {
        Tier tier = tier(name, level, level < 5 ? null : block("requires_" + name + "_tool"), uses, speed, attackBonus, enchantValue);
        List<Object> above = level == 1 ? List.of(Tiers.IRON) : List.of();
        return new Material(TierSortingRegistry.registerTier(tier, ACRef.id(name), List.of(below), above), true);
        //?} else {
        /*return new Material(tier(name, block("incorrect_for_" + name + "_tool"), uses, speed, attackBonus, enchantValue), true);
        *///?}
    }

    /** A material that is only good for fighting. With an enchantment value of 0 it cannot be enchanted. */
    public static Material weapon(String name, int uses, float attackBonus, int enchantValue) {
        //? if forge {
        return new Material(tier(name, 0, null, uses, 1.0F, attackBonus, enchantValue), enchantValue > 0);
        //?} else {
        /*return new Material(tier(name, BlockTags.INCORRECT_FOR_WOODEN_TOOL, uses, 1.0F, attackBonus, enchantValue), enchantValue > 0);
        *///?}
    }

    //? if >=26.1 {
    /*private static ToolMaterial tier(String name, TagKey<Block> tooHard, int uses, float speed, float attackBonus, int enchantValue) {
        return new ToolMaterial(tooHard, uses, speed, attackBonus, Math.max(1, enchantValue), repairs(name));
    }
    *///?} else {
    private static Tier tier(String name, /*? if forge {*/int level, /*?}*/TagKey<Block> blocks, int uses, float speed, float attackBonus,
                             int enchantValue) {
        return new Tier() {
            @Override public int getUses() { return uses; }
            @Override public float getSpeed() { return speed; }
            @Override public float getAttackDamageBonus() { return attackBonus; }
            @Override public int getEnchantmentValue() { return enchantValue; }
            @Override public Ingredient getRepairIngredient() { return Ingredient.of(repairs(name)); }
            //? if forge {
            @Override public int getLevel() { return level; }
            @Override public TagKey<Block> getTag() { return blocks; }
            //?} else {
            /*@Override public TagKey<Block> getIncorrectBlocksForDrops() { return blocks; }
            *///?}
        };
    }
    //?}

    /** The items that mend tools, weapons and armor of the material. */
    static TagKey<Item> repairs(String material) {
        return TagKey.create(Registries.ITEM, ACRef.id("repairs/" + material));
    }

    private static TagKey<Block> block(String tag) {
        return TagKey.create(Registries.BLOCK, ACRef.id(tag));
    }

    public static Item sword(Material material, int damage, float speed, Item.Properties properties) {
        return new SwordCompat(material, damage, speed, properties);
    }

    public static Item pickaxe(Material material, int damage, float speed, Item.Properties properties) {
        //? if >=26.1 {
        /*return new Item(properties.pickaxe(material.kind, damage, speed));
        *///?} else if >=1.21 {
        /*return new PickaxeItem(material.kind, properties.attributes(PickaxeItem.createAttributes(material.kind, damage, speed)));
        *///?} else {
        return new PickaxeItem(material.kind, damage, speed, properties);
        //?}
    }

    public static Item axe(Material material, float damage, float speed, Item.Properties properties) {
        //? if >=26.4 {
        /*return new Item(properties.axe(material.kind, damage, speed));
        *///?} else if >=1.21 && <26.1 {
        /*return new AxeItem(material.kind, properties.attributes(AxeItem.createAttributes(material.kind, damage, speed)));
        *///?} else {
        return new AxeItem(material.kind, damage, speed, properties);
        //?}
    }

    public static Item shovel(Material material, float damage, float speed, Item.Properties properties) {
        //? if >=26.4 {
        /*return new Item(properties.shovel(material.kind, damage, speed));
        *///?} else if >=1.21 && <26.1 {
        /*return new ShovelItem(material.kind, properties.attributes(ShovelItem.createAttributes(material.kind, damage, speed)));
        *///?} else {
        return new ShovelItem(material.kind, damage, speed, properties);
        //?}
    }

    public static Item hoe(Material material, int damage, float speed, Item.Properties properties) {
        //? if >=26.4 {
        /*return new Item(properties.hoe(material.kind, damage, speed));
        *///?} else if >=1.21 && <26.1 {
        /*return new HoeItem(material.kind, properties.attributes(HoeItem.createAttributes(material.kind, damage, speed)));
        *///?} else {
        return new HoeItem(material.kind, damage, speed, properties);
        //?}
    }
}
