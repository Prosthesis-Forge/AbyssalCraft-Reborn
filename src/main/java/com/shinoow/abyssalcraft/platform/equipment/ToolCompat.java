package com.shinoow.abyssalcraft.platform.equipment;

import java.util.List;
import java.util.function.Supplier;

import com.shinoow.abyssalcraft.platform.ACRef;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

/** Tool materials and tools. */
public final class ToolCompat {

    private ToolCompat() {}

    /**
     * A tier of tools that mines what the tier {@code below} it mines, and what asks for a tool of its own. Forge keeps the
     * tiers in an order, newer versions name in the tag {@code incorrect_for_<name>_tool} what a tier cannot mine.
     */
    public static Tier tier(String name, ResourceLocation below, int level, int uses, float speed, float attackBonus, int enchantValue,
                            Supplier<Ingredient> repair) {
        Tier tier = new Tier() {
            @Override public int getUses() { return uses; }
            @Override public float getSpeed() { return speed; }
            @Override public float getAttackDamageBonus() { return attackBonus; }
            @Override public int getEnchantmentValue() { return enchantValue; }
            @Override public Ingredient getRepairIngredient() { return repair.get(); }
            //? if >=1.21 {
            /*@Override public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
                return net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    ACRef.id("incorrect_for_" + name + "_tool"));
            }
            *///?} else {
            @Override public int getLevel() { return level; }
            @Override public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getTag() {
                if (level < 5) return null;
                return net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,
                    ACRef.id("requires_" + name + "_tool"));
            }
            //?}
        };
        //? if forge {
        List<Object> above = level == 1 ? List.of(net.minecraft.world.item.Tiers.IRON) : List.of();
        return net.minecraftforge.common.TierSortingRegistry.registerTier(tier, ACRef.id(name), List.of(below), above);
        //?} else {
        /*return tier;
        *///?}
    }

    /** Sword ({@code dmg} is an int, matching the vanilla sword constructor/createAttributes). */
    public static Item sword(Tier tier, int dmg, float speed, Item.Properties props) {
        //? if >=1.21 {
        /*return new SwordItem(tier, props.attributes(SwordItem.createAttributes(tier, dmg, speed)));
        *///?} else {
        return new SwordItem(tier, dmg, speed, props);
        //?}
    }

    public static Tier weaponTier(int uses, float attackBonus, int enchantValue, Supplier<Ingredient> repair) {
        return new Tier() {
            @Override public int getUses() { return uses; }
            @Override public float getSpeed() { return 1.0F; }
            @Override public float getAttackDamageBonus() { return attackBonus; }
            @Override public int getEnchantmentValue() { return enchantValue; }
            @Override public Ingredient getRepairIngredient() { return repair.get(); }
            //? if >=1.21 {
            /*@Override public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
                return net.minecraft.tags.BlockTags.INCORRECT_FOR_WOODEN_TOOL;
            }
            *///?} else {
            @Override public int getLevel() { return 0; }
            @Override public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getTag() { return null; }
            //?}
        };
    }

    /** The cudgel: 1500 durability, 19 attack damage and -2.4 speed; bones repair it, and it takes no enchantments. */
    public static Item cudgel(Item.Properties props) {
        Tier tier = weaponTier(1500, 0.0F, 0, () -> Ingredient.of(Items.BONE));
        //? if >=1.21 {
        /*return new SwordItem(tier, props.attributes(SwordItem.createAttributes(tier, 19, -2.4F))) {
            @Override public boolean isEnchantable(ItemStack stack) { return false; }
        };
        *///?} else {
        return new SwordItem(tier, 19, -2.4F, props) {
            @Override public boolean isEnchantable(ItemStack stack) { return false; }
        };
        //?}
    }

    /** Pickaxe ({@code dmg} is an int). */
    public static Item pickaxe(Tier tier, int dmg, float speed, Item.Properties props) {
        //? if >=1.21 {
        /*return new PickaxeItem(tier, props.attributes(PickaxeItem.createAttributes(tier, dmg, speed)));
        *///?} else {
        return new PickaxeItem(tier, dmg, speed, props);
        //?}
    }

    /** Axe ({@code dmg} is a float). */
    public static Item axe(Tier tier, float dmg, float speed, Item.Properties props) {
        //? if >=1.21 {
        /*return new AxeItem(tier, props.attributes(AxeItem.createAttributes(tier, dmg, speed)));
        *///?} else {
        return new AxeItem(tier, dmg, speed, props);
        //?}
    }

    /** Shovel ({@code dmg} is a float). */
    public static Item shovel(Tier tier, float dmg, float speed, Item.Properties props) {
        //? if >=1.21 {
        /*return new ShovelItem(tier, props.attributes(ShovelItem.createAttributes(tier, dmg, speed)));
        *///?} else {
        return new ShovelItem(tier, dmg, speed, props);
        //?}
    }

    /** Hoe ({@code dmg} is an int). */
    public static Item hoe(Tier tier, int dmg, float speed, Item.Properties props) {
        //? if >=1.21 {
        /*return new HoeItem(tier, props.attributes(HoeItem.createAttributes(tier, dmg, speed)));
        *///?} else {
        return new HoeItem(tier, dmg, speed, props);
        //?}
    }
}
