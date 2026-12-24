package com.shinoow.abyssalcraft.content.ritual.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import com.shinoow.abyssalcraft.content.ritual.item.GatekeeperStaffItem;
import com.shinoow.abyssalcraft.content.ritual.item.InterdimensionalCageItem;
import com.shinoow.abyssalcraft.content.ritual.network.InterdimensionalCageMessage;
import com.shinoow.abyssalcraft.content.ritual.network.StaffModeMessage;
import com.shinoow.abyssalcraft.core.client.KeyBindings;
import com.shinoow.abyssalcraft.core.network.ACNetwork;
import com.shinoow.abyssalcraft.core.spell.SpellUtils;

/** The keys for the Staff of the Gatekeeper and the Interdimensional Cage. */
public final class RitualKeys {

    private static final float CAGE_REACH = 3.0F;

    private RitualKeys() {}

    public static void register() {
        KeyBindings.add("staff_mode", InputConstants.KEY_M, RitualKeys::changeStaffMode);
        KeyBindings.add("use_cage", InputConstants.KEY_N, RitualKeys::useCage);
    }

    private static void changeStaffMode(Player player) {
        if (player.isHolding(stack -> stack.getItem() instanceof GatekeeperStaffItem)) {
            ACNetwork.sendToServer(new StaffModeMessage());
        }
    }

    private static void useCage(Player player) {
        for (InteractionHand hand : InteractionHand.values()) {
            if (!isEmptyCage(player.getItemInHand(hand))) continue;
            LivingEntity target = SpellUtils.rayTraceTarget(player, CAGE_REACH);
            if (target != null) ACNetwork.sendToServer(new InterdimensionalCageMessage(target.getId(), hand));
            return;
        }
    }

    private static boolean isEmptyCage(ItemStack stack) {
        return stack.getItem() instanceof InterdimensionalCageItem && !InterdimensionalCageItem.hasCreature(stack);
    }
}
