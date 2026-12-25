package com.shinoow.abyssalcraft.content.energy.disruption;

import com.shinoow.abyssalcraft.content.creature.CorruptionRegistry;
import com.shinoow.abyssalcraft.content.creature.ghoul.GhoulEntities;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.entity.TamableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.function.Predicate;

/** What becomes of the animals within 64 blocks. */
final class Corruption {

    private Corruption() {}

    private static <T extends Mob> List<T> around(ServerLevel level, BlockPos pos, Class<T> kind, Predicate<? super T> which) {
        return level.getEntitiesOfClass(kind, new AABB(pos).inflate(64.0D), which);
    }

    /** Everything that can be sacrificed becomes a depths ghoul. */
    static void sacrifices(ServerLevel level, BlockPos pos, List<? extends Player> players) {
        around(level, pos, Mob.class, CorruptionRegistry::isSacrifice)
            .forEach(mob -> replace(level, mob, GhoulEntities.DEPTHS_GHOUL.get()));
    }

    /** Farm animals turn evil, horses undead and rabbits murderous, and pets forget their owners. */
    static void animals(ServerLevel level, BlockPos pos, List<? extends Player> players) {
        for (Animal animal : around(level, pos, Animal.class, animal -> true)) {
            EntityType<? extends Mob> evil = CorruptionRegistry.evilForm(animal.getType());
            if (evil != null) {
                replace(level, animal, evil);
            } else if (animal instanceof AbstractHorse && !isUndead(animal.getType())) {
                replace(level, animal, level.getRandom().nextBoolean() ? EntityType.ZOMBIE_HORSE : EntityType.SKELETON_HORSE);
            } else if (animal instanceof Wolf wolf && wolf.isTame()) {
                TamableCompat.untame(wolf);
                if (!players.isEmpty()) enrage(wolf, players.get(level.getRandom().nextInt(players.size())));
            } else if (animal instanceof Cat cat && cat.isTame()) {
                TamableCompat.untame(cat);
            } else if (animal instanceof Rabbit rabbit) {
                rabbit.setVariant(Rabbit.Variant.EVIL);
            }
        }
    }

    private static boolean isUndead(EntityType<?> horse) {
        return horse == EntityType.ZOMBIE_HORSE || horse == EntityType.SKELETON_HORSE;
    }

    private static void enrage(Wolf wolf, Player player) {
        wolf.setPersistentAngerTarget(player.getUUID());
        wolf.startPersistentAngerTimer();
        wolf.setTarget(player);
    }

    private static void replace(ServerLevel level, Mob mob, EntityType<? extends Mob> type) {
        Mob corrupted = MobSpawnCompat.spawnInPlaceOf(level, mob, type);
        if (corrupted == null) return;
        corrupted.setPersistenceRequired();
        mob.discard();
    }
}
