package com.shinoow.abyssalcraft.content.spell;

import com.shinoow.abyssalcraft.core.energy.IEnergyContainerItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;

/**
 * One use of a spell on the server.
 *
 * @param target the creature it is cast on, or the caster for a spell on oneself
 * @param block the block it is cast on, or null
 */
record SpellCast(ServerPlayer caster, ScrollType scroll, LivingEntity target, BlockHitResult block) {

    ServerLevel level() {
        return ((ServerLevel) caster.level());
    }

    int quality() {
        return scroll.quality();
    }

    /** Puts energy into what the caster holds, as far as it fits. */
    void give(float energy) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack held = caster.getItemInHand(hand);
            if (held.getItem() instanceof IEnergyContainerItem container && container.canAcceptPE(held)) {
                container.addEnergy(held, energy);
                return;
            }
        }
    }
}
