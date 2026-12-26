package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.content.creature.anti.AntiEntities;
import com.shinoow.abyssalcraft.content.creature.anti.AntiEntity;
import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.boss.RemnantMob;
import com.shinoow.abyssalcraft.content.creature.ghoul.GhoulEntities;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.creature.mob.DreadSpawn;
import com.shinoow.abyssalcraft.content.creature.mob.Golem;
import com.shinoow.abyssalcraft.content.creature.shoggoth.ShoggothEntities;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.content.plague.ACEffects;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.data.RegistryCompat;
import com.shinoow.abyssalcraft.platform.dev.PlayerDevCompat;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityDataCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityPartCompat;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Checks how the common creatures fight, merge and fall apart, and what the hardcore mode does to them. */
public final class CreatureFixture {

    private static final int PATIENCE = 400;

    private CreatureFixture() {}

    public static void run(ServerLevel level) {
        BlockPos pos = new BlockPos(360, LevelCompat.top(level) - 8, 328);
        living(level, pos);
        dragonFlight(level, pos.below(24));
        hunting(level, pos);
        factions(level, pos);
        annihilation(level, pos);
        remnants(level, pos);
        golems(level, pos);
        dreadSpawn(level, pos);
        hardcore(level, pos);
        System.out.println("RR_CREATURE_OK");
    }

    /** Every creature lives through its first ticks, in which it looks at all of its goals. */
    private static void living(ServerLevel level, BlockPos pos) {
        List<String> failures = new ArrayList<>();
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            if (!EntityType.getKey(type).getNamespace().equals(ModInfo.MOD_ID)
                || !(MobSpawnCompat.create(type, level) instanceof Mob)) continue;
            Mob creature = add(level, pos, mob(type));
            if (creature.isMultipartEntity() && EntityPartCompat.whole(level.getEntityOrPart(creature.getId() + 1)) != creature) {
                failures.add(EntityType.getKey(type) + " has parts that a client cannot name");
            }
            try {
                StageFixture.tick(creature, 3);
            } catch (RuntimeException failure) {
                failures.add(EntityType.getKey(type) + ": " + failure.getMessage());
            } finally {
                creature.discard();
            }
        }
        require(failures.isEmpty(), "creatures cannot live: " + failures);
    }

    /** A dragon moves by its own rules, but a single block still stops it, and nothing else does. */
    private static void dragonFlight(ServerLevel level, BlockPos pos) {
        Mob dragon = add(level, pos, BossEntities.DRAGON_BOSS.get());
        AABB start = dragon.getBoundingBox();
        BlockPos wall = BlockPos.containing(start.maxX + 3.0D, start.minY + 2.0D, pos.getZ());
        BlockPos fence = BlockPos.containing(start.minX + 1.0D, start.minY - 3.0D, pos.getZ());
        try {
            level.setBlockAndUpdate(wall, Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(fence, Blocks.OAK_FENCE.defaultBlockState());
            dragon.move(MoverType.SELF, new Vec3(8.0D, 0.0D, 1.0D));
            AABB box = dragon.getBoundingBox();
            require(dragon.horizontalCollision && !dragon.verticalCollision && Math.abs(box.maxX - wall.getX()) < 1.0E-5D
                && Math.abs(box.minZ - start.minZ - 1.0D) < 1.0E-5D, "a dragon at a wall went from " + start + " to " + box);
            dragon.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
            dragon.move(MoverType.SELF, new Vec3(0.0D, -8.0D, 0.0D));
            box = dragon.getBoundingBox();
            require(dragon.verticalCollision && dragon.onGround() && !dragon.horizontalCollision
                && Math.abs(box.minY - fence.getY() - 1.5D) < 1.0E-5D, "a dragon above a fence went from " + start + " to " + box);
            dragon.move(MoverType.SELF, new Vec3(-2.0D, 3.0D, 0.0D));
            require(!dragon.verticalCollision && !dragon.horizontalCollision && !dragon.onGround()
                && Math.abs(dragon.getBoundingBox().minY - box.minY - 3.0D) < 1.0E-5D, "a dragon does not get off the ground");
        } finally {
            dragon.discard();
            level.setBlockAndUpdate(wall, Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(fence, Blocks.AIR.defaultBlockState());
        }
    }

    /** Every creature with a tag of prey attacks each kind in it. */
    private static void hunting(ServerLevel level, BlockPos pos) {
        List<TagKey<EntityType<?>>> tags = RegistryCompat.tags(BuiltInRegistries.ENTITY_TYPE).filter(tag ->
            tag.location().getNamespace().equals(ModInfo.MOD_ID) && tag.location().getPath().startsWith("prey/")).toList();
        require(tags.size() == 15, "there are " + tags.size() + " tags of prey");
        List<String> spared = new ArrayList<>();
        for (TagKey<EntityType<?>> tag : tags) {
            ResourceLocation id = ACRef.id(tag.location().getPath().substring("prey/".length()));
            require(BuiltInRegistries.ENTITY_TYPE.containsKey(id), "there is prey for the unknown creature " + id);
            for (var kind : BuiltInRegistries.ENTITY_TYPE.getTagOrEmpty(tag)) {
                Mob hunter = add(level, pos, mob(BuiltInRegistries.ENTITY_TYPE.get(id)));
                Mob prey = add(level, pos.east(4), mob(kind.value()));
                try {
                    LivingEntity target = target(hunter);
                    if (target != prey) spared.add(id.getPath() + " attacks " + target + " and not " + prey);
                } finally {
                    hunter.discard();
                    prey.discard();
                }
            }
        }
        require(spared.isEmpty(), String.join("; ", spared));
    }

    @SuppressWarnings("unchecked")
    private static EntityType<? extends Mob> mob(EntityType<?> type) {
        return (EntityType<? extends Mob>) type;
    }

    /** Nobody is hurt by the own kind, nor by the damage that the own kind deals. */
    private static void factions(ServerLevel level, BlockPos pos) {
        Mob zombie = add(level, pos, EntityType.ZOMBIE);
        try {
            unhurt(level, pos, CommonEntities.ABYSSAL_ZOMBIE.get(), GhoulEntities.DEPTHS_GHOUL.get(), zombie, ACDamageTypes.CORALIUM);
            unhurt(level, pos, CommonEntities.DREADLING.get(), BossEntities.DREADGUARD.get(), zombie, ACDamageTypes.DREAD);
            unhurt(level, pos, AntiEntities.ANTI_ZOMBIE.get(), AntiEntities.ANTI_GHOUL.get(), zombie, ACDamageTypes.ANTIMATTER);
            unhurt(level, pos, GhoulEntities.SHADOW_GHOUL.get(), CommonEntities.SHADOW_CREATURE.get(), zombie, ACDamageTypes.SHADOW);
            for (var damage : List.of(ACDamageTypes.CORALIUM, ACDamageTypes.DREAD, ACDamageTypes.ANTIMATTER, ACDamageTypes.ACID,
                    DamageTypes.MAGIC)) {
                unhurt(level, pos, GhoulEntities.OMOTHOL_GHOUL.get(), ShoggothEntities.SHOGGOTH.get(), zombie, damage);
            }
        } finally {
            zombie.discard();
        }
    }

    private static void unhurt(ServerLevel level, BlockPos pos, EntityType<? extends Mob> type, EntityType<? extends Mob> friend,
                               Mob stranger, ResourceKey<DamageType> damage) {
        Mob victim = add(level, pos.south(6), type);
        Mob ally = add(level, pos.south(9), friend);
        try {
            require(!DamageCompat.hurt(victim, level.damageSources().mobAttack(ally), 1.0F), "a " + EntityType.getKey(friend) + " hurts its own kind");
            require(!DamageCompat.hurt(victim, ACDamageTypes.source(level, damage), 1.0F), EntityType.getKey(type) + " is hurt by " + ACRef.of(damage));
            require(DamageCompat.hurt(victim, level.damageSources().mobAttack(stranger), 1.0F), "a zombie cannot hurt a " + EntityType.getKey(type));
            DamageCompat.endCooldown(stranger);
            require(DamageCompat.hurt(stranger, ACDamageTypes.source(level, damage), 0.5F), "a zombie is not hurt by " + ACRef.of(damage));
        } finally {
            victim.discard();
            ally.discard();
        }
    }

    private static void annihilation(ServerLevel level, BlockPos pos) {
        Mob anti = add(level, pos, AntiEntities.ANTI_ZOMBIE.get());
        Mob spider = add(level, pos, EntityType.SPIDER);
        Mob husk = add(level, pos, EntityType.HUSK);
        try {
            anti.push(spider);
            require(!anti.isRemoved(), "an anti zombie annihilates itself with a spider");
            anti.push(husk);
            require(((AntiEntity) anti).annihilation().hasBegun() && !anti.isRemoved(), "an anti zombie gives no sign before it annihilates itself");
            StageFixture.tick(anti, 30);
            require(anti.isRemoved() && husk.getHealth() < husk.getMaxHealth(), "an anti zombie and a husk do not annihilate each other");
        } finally {
            List.of(anti, spider, husk).forEach(Entity::discard);
        }
        Mob twin = add(level, pos, AntiEntities.ANTI_PLAYER.get());
        try (ConfigSwitch mode = new ConfigSwitch(ACConfig.hardcoreMode, option -> ACConfig.hardcoreMode = option)) {
            Player player = PlayerDevCompat.player(level);
            mode.set(false);
            twin.push(player);
            require(!((AntiEntity) twin).annihilation().hasBegun(), "an anti player annihilates itself with a player");
            mode.set(true);
            twin.push(player);
            require(((AntiEntity) twin).annihilation().hasBegun(), "an anti player spares a player in hardcore mode");
        } finally {
            twin.discard();
        }
    }

    /** Remnants stay calm until one of them is hurt, and calm down again. */
    private static void remnants(ServerLevel level, BlockPos pos) {
        RemnantMob victim = (RemnantMob) add(level, pos, BossEntities.REMNANT.get());
        RemnantMob neighbour = (RemnantMob) add(level, pos.east(10), BossEntities.REMNANT.get());
        Mob zombie = add(level, pos.south(5), EntityType.ZOMBIE);
        try {
            for (int tick = 0; tick < PATIENCE; tick++) victim.targetSelector.tick();
            require(victim.getTarget() == null, "a remnant attacks a zombie that did nothing");
            victim.hurt(level.damageSources().mobAttack(zombie), 1.0F);
            require(victim.isAngry() && neighbour.isAngry() && neighbour.getTarget() == zombie, "remnants do not help each other");
            zombie.discard();
            for (int tick = 0; tick < 601; tick++) neighbour.tick();
            require(!neighbour.isAngry() && neighbour.getTarget() == null, "a remnant stays angry");
        } finally {
            List.of(victim, neighbour, zombie).forEach(Entity::discard);
        }
    }

    private static void golems(ServerLevel level, BlockPos pos) {
        Golem pure = add(level, pos, CommonEntities.ABYSSALNITE_GOLEM.get());
        Golem friend = add(level, pos.south(2), CommonEntities.ABYSSALNITE_GOLEM.get());
        Golem dreaded = add(level, pos.east(4), CommonEntities.DREADED_ABYSSALNITE_GOLEM.get());
        try {
            require(target(pure) == dreaded && target(friend) == dreaded, "abyssalnite golems spare the dreaded ones");
            require(target(dreaded) instanceof Golem, "dreaded golems spare the pure ones");
            require(pure.getArmorValue() == 6, "the crystals of a golem give " + pure.getArmorValue() + " armour");
            DamageCompat.strike(dreaded, pure);
            DamageCompat.strike(pure, dreaded);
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
            for (int count = 0; count < 6; count++) add(level, pos, small);
            for (int tick = 0; tick < 160 && count(level, pos, greater) == 0; tick++) {
                all(level, pos).forEach(spawn -> StageFixture.tick(spawn, 1));
            }
            require(count(level, pos, small) == 1 && count(level, pos, greater) == 1, "six dread spawn became "
                + count(level, pos, small) + " small and " + count(level, pos, greater) + " greater ones");
            all(level, pos).stream().filter(mob -> mob.getType() == greater).forEach(DamageCompat::kill);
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
                CompoundTag saved = EntityDataCompat.save(tough);
                tough.discard();
                Mob loaded = MobSpawnCompat.create(type, level);
                EntityDataCompat.load(loaded, saved);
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
        T creature = MobSpawnCompat.create(type, level);
        creature.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        creature.setNoGravity(true);
        level.addFreshEntity(creature);
        return creature;
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException("RR_CREATURE_FAIL " + message);
    }
}
