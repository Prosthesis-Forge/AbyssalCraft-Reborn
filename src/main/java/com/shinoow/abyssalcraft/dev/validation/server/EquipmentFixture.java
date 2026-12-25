package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.content.equipment.ArmorEffects;
import com.shinoow.abyssalcraft.content.equipment.UpgradeKit;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.content.plague.ACEffects;
import com.shinoow.abyssalcraft.core.energy.IEnergyContainerItem;
import com.shinoow.abyssalcraft.core.recipe.AnvilForgingRecipe;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.dev.PlayerDevCompat;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.item.EnchantmentDataCompat;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;
import com.shinoow.abyssalcraft.platform.item.RandomEnchantmentCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

import java.util.Map;

/** Upgrades equipment and energy items, and checks what armor and infused weapons do. */
public final class EquipmentFixture {

    private static final float ENERGY = 1234.0F;

    private EquipmentFixture() {}

    public static void run(ServerLevel level) {
        kits(level);
        energy(level);
        enchanting(level);
        infusions(level);
        armorOnPlayers(level);
        armorAgainstDamage(level);
        System.out.println("RR_EQUIPMENT_OK");
    }

    /** The enchanting table takes the longbow and the staffs, and only offers what fits them. */
    private static void enchanting(ServerLevel level) {
        for (String id : new String[] {"coralium_longbow", "staff_of_rending", "abyssal_wasteland_staff_of_rending",
            "dreadlands_staff_of_rending", "omothol_staff_of_rending"}) {
            ItemStack item = stack("abyssalcraft:" + id);
            require(item.isEnchantable(), id + " does not fit the enchanting table");
            ItemStack enchanted = RandomEnchantmentCompat.enchant(level, level.getRandom(), item, 30);
            require(!EnchantmentDataCompat.read(enchanted).isEmpty(), id + " got no enchantment");
        }
    }

    /** One pickaxe goes through all kits and keeps its enchantment and its name. */
    private static void kits(ServerLevel level) {
        ResourceLocation efficiency = ACRef.vanilla("efficiency");
        ItemStack tool = EnchantmentDataCompat.apply(stack("minecraft:wooden_pickaxe"), Map.of(efficiency, 3),
            level.registryAccess());
        ItemDataCompat.putString(tool, "Mark", "kept");
        for (UpgradeKit kit : UpgradeKit.values()) {
            tool.setDamageValue(20);
            tool = PlayerDevCompat.craft(level, tool, stack(kit.id()));
            require(tool.is(stack(kit.to() + "_pickaxe").getItem()), kit.id() + " made " + tool);
            require(EnchantmentDataCompat.read(tool).getOrDefault(efficiency, 0) == 3, kit.id() + " lost an enchantment");
            require(ItemDataCompat.getString(tool, "Mark").equals("kept"), kit.id() + " lost data");
            require(tool.getDamageValue() == 0, kit.id() + " kept the wear");
        }
        require(PlayerDevCompat.craft(level, stack("minecraft:iron_helmet"), stack("gold_upgrade_kit"))
            .is(stack("minecraft:golden_helmet").getItem()), "the gold kit takes no helmet");
        require(PlayerDevCompat.craft(level, stack("minecraft:netherite_pickaxe"), stack("abyssalnite_upgrade_kit")).isEmpty(),
            "a kit took netherite");
    }

    private static void energy(ServerLevel level) {
        ItemStack book = charged("necronomicon");
        ItemStack skin = stack("skin_of_the_abyssal_wasteland");
        ItemStack bound = PlayerDevCompat.craft(level, skin, skin, ItemStack.EMPTY, skin, book);
        require(bound.is(stack("abyssal_wasteland_necronomicon").getItem()) && energyOf(bound) == ENERGY,
            "a new binding lost the energy of the book");

        ItemStack pedestals = charged("energypedestal");
        pedestals.setCount(3);
        ItemStack rings = stack("ring_omothol");
        AnvilForgingRecipe recipe = AnvilForgingRecipe.find(level, pedestals, rings).orElseThrow();
        require(recipe.forge(pedestals, rings).isEmpty(), "one ring raised three pedestals");
        rings.setCount(3);
        ItemStack raised = recipe.forge(pedestals, rings);
        require(raised.getCount() == 3 && energyOf(raised) == ENERGY, "the anvil lost pedestals or their energy");
    }

    private static void infusions(ServerLevel level) {
        for (String plague : new String[] {"coralium", "dread"}) {
            Mob attacker = mob(level, EntityType.VINDICATOR);
            Mob victim = mob(level, EntityType.COW);
            attacker.setItemSlot(EquipmentSlot.MAINHAND, EnchantmentDataCompat.apply(stack("minecraft:iron_sword"),
                Map.of(ACRef.id(plague + "_infusion"), 1), level.registryAccess()));
            DamageCompat.strike(attacker, victim);
            require(MobEffectCompat.hasEffect(victim, ACEffects.CORALIUM_PLAGUE) == plague.equals("coralium")
                && MobEffectCompat.hasEffect(victim, ACEffects.DREAD_PLAGUE) == plague.equals("dread"),
                "a weapon with " + plague + "_infusion passed on the wrong plagues");
        }
    }

    private static void armorOnPlayers(ServerLevel level) {
        ServerPlayer player = PlayerDevCompat.player(level);
        wear(player, "depths");
        player.addEffect(MobEffectCompat.effectInstance(ACEffects.CORALIUM_PLAGUE, 600, 0));
        ArmorEffects.refresh(player);
        require(player.hasEffect(MobEffects.WATER_BREATHING) && player.hasEffect(MobEffects.NIGHT_VISION)
            && player.hasEffect(MobEffects.DAMAGE_RESISTANCE) && player.getEffect(MobEffects.JUMP).getAmplifier() == 1
            && player.getEffect(MobEffects.MOVEMENT_SPEED).getAmplifier() == 1, "depths armor gives the wrong effects");
        require(!MobEffectCompat.hasEffect(player, ACEffects.CORALIUM_PLAGUE), "a depths helmet does not clear the plague");
        for (EquipmentSlot slot : EquipmentSlot.values()) player.setItemSlot(slot, ItemStack.EMPTY);
        player.removeAllEffects();
    }

    private static void armorAgainstDamage(ServerLevel level) {
        Mob bare = mob(level, EntityType.ZOMBIE);
        Mob samurai = mob(level, EntityType.ZOMBIE);
        wear(samurai, "dreadium_samurai");
        var dread = ACDamageTypes.source(samurai.level(), ACDamageTypes.DREAD);
        require(ArmorEffects.modifyDamage(samurai, dread, 4.0F) == 2.0F && ArmorEffects.modifyDamage(bare, dread, 4.0F) == 4.0F,
            "samurai armor does not halve dread damage");
        Mob ethaxium = mob(level, EntityType.ZOMBIE);
        wear(ethaxium, "ethaxium");
        float health = ethaxium.getHealth();
        ethaxium.hurt(ACDamageTypes.source(ethaxium.level(), ACDamageTypes.ACID), 5.0F);
        require(ethaxium.getHealth() == health, "acid burns through ethaxium armor");
    }

    private static void wear(LivingEntity wearer, String set) {
        wearer.setItemSlot(EquipmentSlot.HEAD, stack(set + "_helmet"));
        wearer.setItemSlot(EquipmentSlot.CHEST, stack(set + "_chestplate"));
        wearer.setItemSlot(EquipmentSlot.LEGS, stack(set + "_leggings"));
        wearer.setItemSlot(EquipmentSlot.FEET, stack(set + "_boots"));
    }

    private static Mob mob(ServerLevel level, EntityType<? extends Mob> type) {
        Mob mob = MobSpawnCompat.create(type, level);
        require(mob != null, "could not create " + type);
        return mob;
    }

    private static ItemStack charged(String id) {
        ItemStack stack = stack(id);
        ItemDataCompat.putFloat(stack, IEnergyContainerItem.ENERGY_KEY, ENERGY);
        return stack;
    }

    private static float energyOf(ItemStack stack) {
        return ItemDataCompat.getFloat(stack, IEnergyContainerItem.ENERGY_KEY);
    }

    private static ItemStack stack(String id) {
        ResourceLocation location = id.contains(":") ? ACRef.parse(id) : ACRef.id(id);
        require(BuiltInRegistries.ITEM.containsKey(location), "there is no item " + id);
        return new ItemStack(BuiltInRegistries.ITEM.get(location));
    }

    private static void require(boolean condition, String reason) {
        if (!condition) throw new IllegalStateException("RR_EQUIPMENT_FAIL " + reason);
    }
}
