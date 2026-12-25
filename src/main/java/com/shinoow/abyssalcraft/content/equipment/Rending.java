package com.shinoow.abyssalcraft.content.equipment;

import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.content.equipment.enchant.EnchantmentEffects;
import com.shinoow.abyssalcraft.content.equipment.network.RendMessage;
import com.shinoow.abyssalcraft.core.network.ACNetwork;
import com.shinoow.abyssalcraft.core.recipe.RendingRecipe;
import com.shinoow.abyssalcraft.core.world.Sight;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.item.EnchantmentDataCompat;
import com.shinoow.abyssalcraft.platform.item.InventoryCompat;
import com.shinoow.abyssalcraft.platform.item.ItemDataCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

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
        } else if (Sight.creature(player, RANGE) instanceof Mob target) {
            ACNetwork.sendToServer(new RendMessage(target.getId(), hand));
        }
        return InteractionCompat.success(level);
    }

    public boolean rend(ServerPlayer player, LivingEntity target, ItemStack stack) {
        if (!(target instanceof Mob) || !target.isAlive() || player.distanceToSqr(target) > RANGE * RANGE
            || !player.hasLineOfSight(target)) return false;
        List<RendingRecipe> energies = RendingRecipe.all(player.level()).stream()
            .filter(energy -> matches(energy, target)).toList();
        int amount = drainAmount(stack);
        if (energies.isEmpty() || !DamageCompat.hurt(target, player.damageSources().playerAttack(player), amount)) return false;
        for (RendingRecipe energy : energies) store(stack, energy.energy(), stored(stack, energy.energy()) + amount);
        return true;
    }

    /** Whether the creature gives the energy where it is. */
    public static boolean matches(RendingRecipe energy, LivingEntity target) {
        return target.isAlive() && CreatureKinds.is(target, energy.creatures()) && !CreatureKinds.isBoss(target)
            && energy.dimension().filter(dimension -> dimension != target.level().dimension()).isEmpty();
    }

    /** How much of an energy the item holds. */
    public static int stored(ItemStack stack, String energy) {
        return ItemDataCompat.getInt(stack, "rending_" + energy, 0);
    }

    public static void store(ItemStack stack, String energy, int amount) {
        if (amount > 0) ItemDataCompat.putInt(stack, "rending_" + energy, amount);
        else ItemDataCompat.remove(stack, "rending_" + energy);
    }

    public int drainAmount(ItemStack stack) {
        int sapping = EnchantmentDataCompat.read(stack).getOrDefault(ACRef.id("sapping"), 0);
        return EnchantmentEffects.sappingDrainAmount(ordinal(), sapping);
    }

    private static void redeem(ServerPlayer player, ItemStack stack) {
        for (RendingRecipe energy : RendingRecipe.all(player.level())) {
            int stored = stored(stack, energy.energy());
            for (; stored >= energy.amount(); stored -= energy.amount()) {
                ItemStack essence = energy.result().copy();
                InventoryCompat.give(player, essence);
            }
            store(stack, energy.energy(), stored);
        }
    }

    public static void describe(ItemStack stack, Level level, List<Component> tooltip) {
        if (level == null) return;
        for (RendingRecipe energy : RendingRecipe.all(level)) {
            tooltip.add(Component.translatable("tooltip.abyssalcraft.rending_energy", energy.energyName(),
                stored(stack, energy.energy()), energy.amount()));
        }
    }
}
