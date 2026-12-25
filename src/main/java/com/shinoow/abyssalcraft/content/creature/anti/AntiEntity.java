package com.shinoow.abyssalcraft.content.creature.anti;

import com.shinoow.abyssalcraft.content.creature.base.Hardcore;
import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityTypeCompat;
import com.shinoow.abyssalcraft.platform.entity.StrikingMob;
import com.shinoow.abyssalcraft.platform.item.ItemNameCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Shared identity and normal-counterpart annihilation for all anti-matter entities. */
public interface AntiEntity extends StrikingMob {

    /** The entity type tag {@code counterparts/<creature>} names what each creature annihilates itself with. */
    Map<EntityType<?>, TagKey<EntityType<?>>> COUNTERPARTS = new ConcurrentHashMap<>();

    @Override
    default void beforeBlow(Entity target) {
        Hardcore.pierce((Mob) this, target, 1.5F);
    }

    default boolean annihilateOnContact(Entity other) {
        Entity self = (Entity) this;
        if (self.level().isClientSide() || !self.isAlive() || !isNormalCounterpart(self, other)) return false;

        float strength = ACConfig.nuclearAntimatterExplosions.get()
            ? ACConfig.antimatterExplosionSize.get()
            : 5.0F;
        self.level().explode(self, self.getX(), self.getY(), self.getZ(), strength, Level.ExplosionInteraction.MOB);
        self.discard();
        return true;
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

    /** The players meet their counterparts unharmed, unless the hardcore mode is on. */
    private static boolean isNormalCounterpart(Entity self, Entity other) {
        if (other instanceof Player) return self instanceof AntiPlayer && ACConfig.hardcoreMode.get();
        return EntityTypeCompat.is(other.getType(), COUNTERPARTS.computeIfAbsent(self.getType(),
            type -> CreatureKinds.tag("counterparts/" + EntityType.getKey(type).getPath())));
    }
}
