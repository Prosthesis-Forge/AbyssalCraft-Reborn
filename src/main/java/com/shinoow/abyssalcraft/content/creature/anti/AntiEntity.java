package com.shinoow.abyssalcraft.content.creature.anti;

import com.shinoow.abyssalcraft.content.creature.base.Hardcore;
import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.platform.entity.StrikingMob;
import com.shinoow.abyssalcraft.platform.item.ItemNameCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** What all antimatter creatures share. */
public interface AntiEntity extends StrikingMob {

    /** What happens between the creature and its ordinary counterpart. */
    Annihilation annihilation();

    @Override
    default void beforeBlow(Entity target) {
        Hardcore.pierce((Mob) this, target, 1.5F);
    }

    /** Names a creature after a name tag, read from the other side. */
    static InteractionResult useNameTag(Mob creature, Player player, ItemStack tag) {
        if (!tag.is(Items.NAME_TAG) || !ItemNameCompat.hasCustomName(tag)) return InteractionResult.PASS;
        if (!player.level().isClientSide() && creature.isAlive()) {
            creature.setCustomName(reversed(tag.getHoverName()));
            creature.setPersistenceRequired();
            if (!player.getAbilities().instabuild) tag.shrink(1);
        }
        return InteractionCompat.success(player.level());
    }

    static Component reversed(Component name) {
        return Component.literal(reversed(name.getString())).withStyle(name.getStyle());
    }

    /** Reverses a name; its capitals stay at the same places. */
    static String reversed(String name) {
        StringBuilder result = new StringBuilder(name).reverse();
        for (int index = 0; index < name.length(); index++) {
            char letter = result.charAt(index);
            result.setCharAt(index, Character.isUpperCase(name.charAt(index))
                ? Character.toUpperCase(letter) : Character.toLowerCase(letter));
        }
        return result.toString();
    }
}
