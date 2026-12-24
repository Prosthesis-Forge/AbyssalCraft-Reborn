package com.shinoow.abyssalcraft.dev.validation.server;

import java.util.ArrayList;
import java.util.List;

import com.shinoow.abyssalcraft.content.creature.anti.AntiEntities;
import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.ghoul.GhoulEntities;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.creature.mob.DreadSpawn;
import com.shinoow.abyssalcraft.content.creature.mob.Golem;
import com.shinoow.abyssalcraft.content.plague.ACEffects;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;

/** Checks how the common creatures fight, merge and fall apart, and what the hardcore mode does to them. */
public final class CreatureFixture {

    private static final int PATIENCE = 400;

    private CreatureFixture() {}

    public static void run(ServerLevel level) {
        BlockPos pos = new BlockPos(360, LevelCompat.top(level) - 8, 328);
        golems(level, pos);
        dreadSpawn(level, pos);
        hardcore(level, pos);
        System.out.println("RR_CREATURE_OK");
    }

    private static void golems(ServerLevel level, BlockPos pos) {
        Golem pure = add(level, pos, CommonEntities.ABYSSALNITE_GOLEM.get());
        Golem friend = add(level, pos.south(2), CommonEntities.ABYSSALNITE_GOLEM.get());
        Golem dreaded = add(level, pos.east(4), CommonEntities.DREADED_ABYSSALNITE_GOLEM.get());
        try {
            require(target(pure) == dreaded && target(friend) == dreaded, "abyssalnite golems spare the dreaded ones");
            require(target(dreaded) instanceof Golem, "dreaded golems spare the pure ones");
            dreaded.doHurtTarget(pure);
            pure.doHurtTarget(dreaded);
            require(MobEffectCompat.hasEffect(pure, ACEffects.DREAD_PLAGUE), "a dreaded golem passes on no plague");
            require(!MobEffectCompat.hasEffect(dreaded, ACEffects.DREAD_PLAGUE), "a dreaded golem caught the plague");
            require(dreaded.getHealth() == dreaded.getMaxHealth() - 4.0F, "a golem deals the wrong damage");
        } finally {
            for (Golem golem : List.of(pure, friend, dreaded)) golem.discard();
        }
    }

    private static LivingEntity target(Mob creature) {
        for (int tick = 0; tick < PATIENCE && creature.getTarget() == null; tick++) creature.targetSelector.tick();
        return creature.getTarget();
    }

    private static void dreadSpawn(ServerLevel level, BlockPos pos) {
        EntityType<DreadSpawn> small = CommonEntities.DREAD_SPAWN.get();
        EntityType<DreadSpawn> greater = CommonEntities.GREATER_DREAD_SPAWN.get();
        try {
            DreadSpawn first = null;
            for (int count = 0; count < 6; count++) first = add(level, pos, small);
            first.tickCount = 20;
            first.aiStep();
            require(count(level, pos, small) == 1 && count(level, pos, greater) == 1, "six dread spawn became "
                + count(level, pos, small) + " small and " + count(level, pos, greater) + " greater ones");
            all(level, pos).stream().filter(mob -> mob.getType() == greater).forEach(Entity::kill);
            require(count(level, pos, small) == 3, "a dying greater dread spawn left "
                + (count(level, pos, small) - 1) + " small ones");
        } finally {
            all(level, pos).forEach(Entity::discard);
        }
    }

    private static List<DreadSpawn> all(ServerLevel level, BlockPos pos) {
        return level.getEntitiesOfClass(DreadSpawn.class, new AABB(pos).inflate(16.0D));
    }

    private static long count(ServerLevel level, BlockPos pos, EntityType<DreadSpawn> type) {
        return all(level, pos).stream().filter(mob -> mob.isAlive() && mob.getType() == type).count();
    }

    /** The bonus is given once: neither unloading a creature nor switching the mode off changes it again. */
    private static void hardcore(ServerLevel level, BlockPos pos) {
        List<Mob> creatures = new ArrayList<>();
        try (ConfigSwitch mode = new ConfigSwitch(ACConfig.hardcoreMode, option -> ACConfig.hardcoreMode = option)) {
            for (EntityType<? extends Mob> type : List.of(CommonEntities.ABYSSALNITE_GOLEM.get(),
                    GhoulEntities.GHOUL.get(), AntiEntities.ANTI_ZOMBIE.get(), BossEntities.DREADGUARD.get())) {
                mode.set(false);
                Mob plain = add(level, pos, type);
                mode.set(true);
                Mob tough = add(level, pos, type);
                creatures.addAll(List.of(plain, tough));
                float health = plain.getMaxHealth();
                require(tough.getHealth() == health * 2.0F && attack(tough) == attack(plain) * 2.0D,
                    EntityType.getKey(type) + " has " + tough.getHealth() + " health and " + attack(tough)
                        + " attack in hardcore mode, otherwise " + health + " and " + attack(plain));
                CompoundTag saved = new CompoundTag();
                tough.saveWithoutId(saved);
                tough.discard();
                Mob loaded = type.create(level);
                loaded.load(saved);
                level.addFreshEntity(loaded);
                creatures.add(loaded);
                require(loaded.getHealth() == health * 2.0F && loaded.getMaxHealth() == health * 2.0F,
                    EntityType.getKey(type) + " has " + loaded.getHealth() + " health after it was loaded");
            }
        } finally {
            creatures.forEach(Entity::discard);
        }
    }

    private static double attack(Mob creature) {
        return creature.getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    private static <T extends Mob> T add(ServerLevel level, BlockPos pos, EntityType<T> type) {
        T creature = type.create(level);
        creature.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        creature.setNoGravity(true);
        level.addFreshEntity(creature);
        return creature;
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("RR_CREATURE_FAIL " + message);
    }
}
