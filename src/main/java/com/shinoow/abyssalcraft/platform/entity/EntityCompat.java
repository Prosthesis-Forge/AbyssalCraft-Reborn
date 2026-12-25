package com.shinoow.abyssalcraft.platform.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

//? if >=26.1 {
/*import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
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

    /** Attacks any creature in sight that passes the test. It looks around once in so many ticks. */
    public static Goal attackAny(Mob hunter, int interval, Predicate<LivingEntity> prey) {
        return new NearestAttackableTargetGoal<>(hunter, LivingEntity.class, interval, true, false,
            /*? if >=26.1 {*//*(target, level) -> prey.test(target)*//*?} else {*/prey/*?}*/);
    }

    /** The bar over the screen that shows how a boss is doing. It darkens the sky. */
    public static ServerBossEvent bossBar(Component name) {
        ServerBossEvent bar = new ServerBossEvent(/*? if >=26.1 {*//*Mth.createInsecureUUID(), *//*?}*/name,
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
