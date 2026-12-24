package com.shinoow.abyssalcraft.platform.equipment;

//? if forge {
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.enchantment.DamageEnchantment;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;

import com.shinoow.abyssalcraft.content.equipment.StaffOfRendingItem;
import com.shinoow.abyssalcraft.content.equipment.enchant.ACEnchantments;
import com.shinoow.abyssalcraft.core.ModInfo;
//?} else {
/*import net.neoforged.bus.api.IEventBus;
*///?}

/** Registers the enchantments on 1.20.1, where they are code. Newer versions read them from the generated data. */
public final class EnchantmentCompat {

    private EnchantmentCompat() {}

    public static void attach(IEventBus modBus) {
        //? if forge {
        DeferredRegister<Enchantment> enchantments = DeferredRegister.create(Registries.ENCHANTMENT, ModInfo.MOD_ID);
        for (ACEnchantments.Definition enchantment : ACEnchantments.ALL) {
            enchantments.register(enchantment.id(), () -> new DefinedEnchantment(enchantment));
        }
        enchantments.register(modBus);
        //?}
    }

    //? if forge {
    private static final class DefinedEnchantment extends Enchantment {

        private static final EnchantmentCategory SHIELD =
            EnchantmentCategory.create("abyssalcraft_shield", ShieldItem.class::isInstance);
        private static final EnchantmentCategory STAFF_OF_RENDING =
            EnchantmentCategory.create("abyssalcraft_staff_of_rending", StaffOfRendingItem.class::isInstance);

        private final ACEnchantments.Definition definition;

        DefinedEnchantment(ACEnchantments.Definition definition) {
            super(Rarity.valueOf(definition.rarity().name()), category(definition.target()),
                new EquipmentSlot[] {slot(definition.target())});
            this.definition = definition;
        }

        private static EnchantmentCategory category(ACEnchantments.Target target) {
            return switch (target) {
                case SHIELD -> SHIELD;
                case CHEST_ARMOR -> EnchantmentCategory.ARMOR_CHEST;
                case WEAPON -> EnchantmentCategory.WEAPON;
                case STAFF_OF_RENDING -> STAFF_OF_RENDING;
            };
        }

        private static EquipmentSlot slot(ACEnchantments.Target target) {
            return switch (target) {
                case SHIELD -> EquipmentSlot.OFFHAND;
                case CHEST_ARMOR -> EquipmentSlot.CHEST;
                case WEAPON, STAFF_OF_RENDING -> EquipmentSlot.MAINHAND;
            };
        }

        @Override
        public int getMinCost(int level) {
            return definition.cost() + (level - 1) * definition.costPerLevel();
        }

        @Override
        public int getMaxCost(int level) {
            return getMinCost(level) + definition.costRange();
        }

        @Override
        public int getMaxLevel() {
            return definition.levels();
        }

        @Override
        protected boolean checkCompatibility(Enchantment other) {
            return super.checkCompatibility(other) && switch (definition.group()) {
                case NONE -> true;
                case DAMAGE -> !(other instanceof DamageEnchantment);
                case INFUSION -> !(other instanceof DefinedEnchantment defined
                    && defined.definition.group() == ACEnchantments.Group.INFUSION);
            };
        }
    }
    //?}
}
