package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.item.ItemStack;

import java.util.UUID;
import java.util.function.Predicate;

//? if >=26.1 {
/*import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
*///?}

//? if >=26.4 {
/*import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.component.SwingAnimation;
*///?}

/** What entities do under another name in another Minecraft version. */
public final class EntityCompat {

    private EntityCompat() {}

    /** Drops an item where the entity is. Does nothing on a client. */
    public static void drop(Entity entity, ItemStack stack) {
        //? if >=26.1 {
        /*if (entity.level() instanceof ServerLevel level) entity.spawnAtLocation(level, stack);
        *///?} else {
        entity.spawnAtLocation(stack);
        //?}
    }

    /** Puts a rider on a mount, whatever either thinks of it. */
    public static void mount(Entity rider, Entity mount) {
        //? if >=26.1 {
        /*rider.startRiding(mount, true, true);
        *///?} else {
        rider.startRiding(mount, true);
        //?}
    }

    /** Swings an arm, which everyone sees who follows the creature. */
    public static void swing(LivingEntity creature, InteractionHand hand) {
        creature.swing(hand/*? if >=26.4 {*//*, SwingAnimation.DEFAULT, false*//*?}*/);
    }

    public static boolean isSwinging(LivingEntity creature) {
        //? if >=26.4 {
        /*return creature.isSwinging();
        *///?} else {
        return creature.swinging;
        //?}
    }

    /** How far the swing of an arm has come, from 0 to 1. */
    public static float swingProgress(LivingEntity creature, float partialTick) {
        return creature./*? if >=26.4 {*//*getSwingAnimation*//*?} else {*/getAttackAnim/*?}*/(partialTick);
    }

    /** Moves a creature like an enderman to the ground at or below a place. Returns whether there is room for it. */
    public static boolean blink(LivingEntity creature, double x, double y, double z) {
        return creature.randomTeleport(x, y, z, true/*? if >=26.4 {*//*, BlockTags.ENDERMAN_DOES_NOT_TELEPORT_TO*//*?}*/);
    }

    /** Moves an entity, and lets also the client know that moves it itself. */
    public static void push(Entity entity, double x, double y, double z) {
        entity.setDeltaMovement(x, y, z);
        entity./*? if >=26.4 {*//*syncVelocity*//*?} else {*/hurtMarked/*?}*/ = true;
    }

    /** Protects an entity from all damage but the void and creative players. */
    public static void protect(Entity entity) {
        entity./*? if >=26.4 {*//*setPermanentlyInvulnerable*//*?} else {*/setInvulnerable/*?}*/(true);
    }

    /** Attacks any creature in sight that passes the test. It looks around once in so many ticks. */
    public static Goal attackAny(Mob hunter, int interval, Predicate<LivingEntity> prey) {
        return new NearestAttackableTargetGoal<>(hunter, LivingEntity.class, interval, true, false,
            /*? if >=26.1 {*//*(target, level) -> prey.test(target)*//*?} else {*/prey/*?}*/);
    }

    /** The bar over the screen that shows how a boss is doing. It darkens the sky. */
    public static ServerBossEvent bossBar(Component name) {
        ServerBossEvent bar = new ServerBossEvent(/*? if >=26.1 {*//*UUID.randomUUID(), *//*?}*/name,
            BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS);
        bar.setDarkenScreen(true);
        return bar;
    }

    /** Makes a rabbit the killer of Caerbannog. */
    public static void enrage(Rabbit rabbit) {
        //? if >=26.1 {
        /*rabbit.setComponent(DataComponents.RABBIT_VARIANT, Rabbit.Variant.EVIL);
        *///?} else {
        rabbit.setVariant(Rabbit.Variant.EVIL);
        //?}
    }
}
