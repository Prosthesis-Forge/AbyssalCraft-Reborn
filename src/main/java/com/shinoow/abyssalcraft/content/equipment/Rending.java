package com.shinoow.abyssalcraft.content.equipment;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.content.equipment.enchant.EnchantmentEffects;
import com.shinoow.abyssalcraft.content.equipment.network.RendMessage;
import com.shinoow.abyssalcraft.core.network.ACNetwork;
import com.shinoow.abyssalcraft.core.recipe.ModRecipes;
import com.shinoow.abyssalcraft.core.recipe.RendingRecipe;
import com.shinoow.abyssalcraft.core.spell.SpellUtils;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.platform.item.EnchantmentDataCompat;
import com.shinoow.abyssalcraft.platform.recipe.DataRecipeCompat;

/** Draws energy out of creatures into a staff, and turns full stores into essences. The four tiers differ in strength. */
public enum Rending {
    BASIC(0xE6D6F8FF, 0xE629A8E0),
    ABYSSAL_WASTELAND(0xE6D9FFD0, 0xE643D45B),
    DREADLANDS(0xE6FFD2D2, 0xE6E63E45),
    OMOTHOL(0xE6FFF3B8, 0xE6F0A91B);

    private static final float RANGE = 50.0F;

    private final int lineStartColor;
    private final int lineEndColor;

    Rending(int lineStartColor, int lineEndColor) {
        this.lineStartColor = lineStartColor;
        this.lineEndColor = lineEndColor;
    }

    /** An item that rends the creature it points at. */
    public interface Tool {

        /** How the item rends, or null if it does not at the moment. */
        Rending rending(ItemStack stack);
    }

    public int lineStartColor() {
        return lineStartColor;
    }

    public int lineEndColor() {
        return lineEndColor;
    }

    /** Right click: the client names the target, the server hands out the essences that are complete. */
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer owner) {
            redeem(owner, player.getItemInHand(hand));
        } else if (SpellUtils.rayTraceTarget(player, RANGE) instanceof Mob target) {
            ACNetwork.sendToServer(new RendMessage(target.getId(), hand));
        }
        return InteractionCompat.success(level);
    }

    public boolean rend(ServerPlayer player, LivingEntity target, ItemStack stack) {
        if (!(target instanceof Mob) || !target.isAlive() || player.distanceToSqr(target) > RANGE * RANGE
            || !player.hasLineOfSight(target)) return false;
        List<RendingEnergyType> energies = DataRecipeCompat.allOfType(player.level(), ModRecipes.RENDING.get()).stream()
            .flatMap(recipe -> RendingEnergyType.fromRecipe(recipe).filter(type -> type.validates(recipe)).stream())
            .filter(type -> type.matches(target)).toList();
        int amount = drainAmount(stack);
        if (energies.isEmpty() || !target.hurt(player.damageSources().playerAttack(player), amount)) return false;
        energies.forEach(energy -> energy.add(stack, amount));
        return true;
    }

    public int drainAmount(ItemStack stack) {
        int sapping = EnchantmentDataCompat.read(stack).getOrDefault(ACRef.id("sapping"), 0);
        return EnchantmentEffects.sappingDrainAmount(ordinal(), sapping);
    }

    private static void redeem(ServerPlayer player, ItemStack stack) {
        for (RendingRecipe recipe : DataRecipeCompat.allOfType(player.level(), ModRecipes.RENDING.get())) {
            RendingEnergyType energy = RendingEnergyType.fromRecipe(recipe).orElse(null);
            if (energy == null || !energy.validates(recipe)) continue;
            int stored = energy.get(stack);
            for (; stored >= recipe.maxEnergy(); stored -= recipe.maxEnergy()) {
                ItemStack essence = recipe.result().copy();
                if (!player.getInventory().add(essence)) player.drop(essence, false);
            }
            energy.set(stack, stored);
        }
    }

    public static void describe(ItemStack stack, List<Component> tooltip) {
        for (RendingEnergyType energy : RendingEnergyType.values()) {
            tooltip.add(Component.translatable("tooltip.abyssalcraft.rending_energy",
                Component.translatable(energy.translationKey()), energy.get(stack), energy.threshold()));
        }
    }
}
