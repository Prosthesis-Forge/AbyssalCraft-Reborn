package com.shinoow.abyssalcraft.content.creature.base;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.AttributeCompat;

/** What the hardcore mode changes about the creatures of the mod. */
public final class Hardcore {

    private static final ResourceLocation TOUGHER = ACRef.id("hardcore_mode");

    private Hardcore() {}

    /** Doubles the health and the attack damage of a creature, once in its life. */
    public static void toughen(Entity entity) {
        if (!ACConfig.hardcoreMode.get() || !(entity instanceof Mob creature)
            || !EntityType.getKey(creature.getType()).getNamespace().equals(ModInfo.MOD_ID)) return;
        AttributeCompat.addLastingBonus(creature.getAttribute(Attributes.ATTACK_DAMAGE), TOUGHER, 1.0D);
        if (AttributeCompat.addLastingBonus(creature.getAttribute(Attributes.MAX_HEALTH), TOUGHER, 1.0D)) {
            creature.setHealth(creature.getHealth() * 2.0F);
        }
    }

    /** A blow against a player also deals damage that passes through armor. */
    public static void pierce(Mob attacker, Entity target, float damage) {
        if (damage <= 0.0F || attacker.level().isClientSide() || !ACConfig.hardcoreMode.get()
            || !(target instanceof Player)) return;
        target.hurt(ACDamageTypes.attributedSource(attacker, ACDamageTypes.DREAD),
            piercingDamage(damage, ACConfig.damageAmpl.get()));
    }

    public static float piercingDamage(float damage, double amplifier) {
        return (float) (damage * Math.max(amplifier, 1.0D));
    }
}
