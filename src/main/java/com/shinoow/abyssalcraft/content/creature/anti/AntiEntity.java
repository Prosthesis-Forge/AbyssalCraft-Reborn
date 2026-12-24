package com.shinoow.abyssalcraft.content.creature.anti;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.content.creature.ghoul.AbstractGhoul;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.platform.item.ItemNameCompat;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Shared identity and normal-counterpart annihilation for all anti-matter entities. */
public interface AntiEntity {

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

	private static boolean isNormalCounterpart(Entity self, Entity other) {
		EntityType<?> type = self.getType();
		if (type == AntiEntities.ANTI_ZOMBIE.get()) return other.getType() == EntityType.ZOMBIE;
		if (type == AntiEntities.ANTI_ABYSSAL_ZOMBIE.get()) return other.getType() == CommonEntities.ABYSSAL_ZOMBIE.get();
		if (type == AntiEntities.ANTI_CREEPER.get()) return other.getType() == EntityType.CREEPER;
		if (type == AntiEntities.ANTI_SKELETON.get()) return other.getType() == EntityType.SKELETON;
		if (type == AntiEntities.ANTI_SPIDER.get()) return other.getType() == EntityType.SPIDER;
		if (type == AntiEntities.ANTI_GHOUL.get()) return other instanceof AbstractGhoul;
		if (type == AntiEntities.ANTI_PLAYER.get()) return other instanceof Player;
		if (type == AntiEntities.ANTI_COW.get()) return other.getType() == EntityType.COW;
		if (type == AntiEntities.ANTI_PIG.get()) return other.getType() == EntityType.PIG;
		if (type == AntiEntities.ANTI_CHICKEN.get()) return other.getType() == EntityType.CHICKEN;
		return type == AntiEntities.ANTI_BAT.get() && other.getType() == EntityType.BAT;
	}
}
