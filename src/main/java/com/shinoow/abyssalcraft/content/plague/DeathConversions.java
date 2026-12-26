package com.shinoow.abyssalcraft.content.plague;

import com.shinoow.abyssalcraft.content.creature.PurgeHooks;
import com.shinoow.abyssalcraft.content.creature.anti.AntiEntities;
import com.shinoow.abyssalcraft.content.creature.anti.AntiEntity;
import com.shinoow.abyssalcraft.content.creature.anti.AntiGhoul;
import com.shinoow.abyssalcraft.content.creature.anti.AntiPlayer;
import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.content.creature.boss.ACBossMob;
import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.demon.DemonAnimal;
import com.shinoow.abyssalcraft.content.creature.demon.DemonEntities;
import com.shinoow.abyssalcraft.content.creature.demon.EvilAnimal;
import com.shinoow.abyssalcraft.content.creature.ghoul.AbstractGhoul;
import com.shinoow.abyssalcraft.content.creature.ghoul.GhoulEntities;
import com.shinoow.abyssalcraft.content.creature.mob.AbyssalZombie;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.creature.mob.ShadowMob;
import com.shinoow.abyssalcraft.content.creature.shoggoth.Shoggoth;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.config.ComplexConfig;
import com.shinoow.abyssalcraft.core.world.ACDimensions;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.LevelEvent;

import javax.annotation.Nullable;
import java.util.List;

/** Decides what rises where something dies. */
public final class DeathConversions {

    private interface Rule {

        @Nullable
        EntityType<? extends Mob> risen(ServerLevel level, LivingEntity victim, DamageSource source);
    }

    /** The first rule that fits wins. */
    private static final List<Rule> RULES = List.of(DeathConversions::evilAnimal, DeathConversions::antiGhoul,
        DeathConversions::killedByAntiPlayer, DeathConversions::killedByAbyssalZombie, DeathConversions::coralium,
        DeathConversions::dread, DeathConversions::antimatter, DeathConversions::configured, DeathConversions::shadow);

    private DeathConversions() {}

    public static void onDeath(ServerLevel level, LivingEntity victim, DamageSource source) {
        if (PurgeHooks.isPurged(victim) || isBoss(victim)) return;
        for (Rule rule : RULES) {
            EntityType<? extends Mob> type = rule.risen(level, victim, source);
            if (type == null) continue;
            Mob risen = MobSpawnCompat.spawnInPlaceOf(level, victim, type);
            if (risen != null) {
                name(risen, victim);
                greet(level, victim, source);
                if (!(victim instanceof Player)) MobSpawnCompat.vanish(level, victim);
            }
            return;
        }
    }

    /** Antimatter reads names from the other side; only what is made of a player's own being keeps the player's name. */
    private static void name(Mob risen, LivingEntity victim) {
        boolean ownBeing = risen instanceof AntiPlayer || risen instanceof ShadowMob;
        if (ownBeing && victim instanceof Player) risen.setCustomName(victim.getName());
        Component name = risen.getCustomName();
        if (name != null && risen instanceof AntiEntity) risen.setCustomName(AntiEntity.reversed(name));
    }

    private static void greet(ServerLevel level, LivingEntity victim, DamageSource source) {
        if (source.getEntity() instanceof AbyssalZombie) {
            level.levelEvent(LevelEvent.SOUND_ZOMBIE_INFECTED, victim.blockPosition(), 0);
        } else if (victim instanceof Player) {
            level.levelEvent(LevelEvent.SOUND_GHAST_FIREBALL, victim.blockPosition(), 0);
        }
    }

    private static EntityType<? extends Mob> evilAnimal(ServerLevel level, LivingEntity victim, DamageSource source) {
        return victim instanceof EvilAnimal animal && ACConfig.demonAnimalsSpawnOnDeath.get()
            && !(source.getEntity() instanceof Shoggoth) ? DemonEntities.demonType(animal.kind()).get() : null;
    }

    private static EntityType<? extends Mob> antiGhoul(ServerLevel level, LivingEntity victim, DamageSource source) {
        return victim instanceof AntiGhoul && (source.is(ACDamageTypes.CORALIUM) || source.is(ACDamageTypes.DREAD))
            ? GhoulEntities.OMOTHOL_GHOUL.get() : null;
    }

    private static EntityType<? extends Mob> killedByAntiPlayer(ServerLevel level, LivingEntity victim, DamageSource source) {
        return victim instanceof Player && source.getEntity() instanceof AntiPlayer && level.getRandom().nextBoolean()
            ? AntiEntities.ANTI_PLAYER.get() : null;
    }

    private static EntityType<? extends Mob> killedByAbyssalZombie(ServerLevel level, LivingEntity victim, DamageSource source) {
        if (!(source.getEntity() instanceof AbyssalZombie)) return null;
        if (!(victim instanceof Zombie || victim instanceof Villager || victim instanceof Player)) return null;
        Difficulty difficulty = level.getDifficulty();
        return difficulty == Difficulty.HARD || difficulty == Difficulty.NORMAL && level.getRandom().nextBoolean()
            ? CommonEntities.ABYSSAL_ZOMBIE.get() : null;
    }

    private static EntityType<? extends Mob> coralium(ServerLevel level, LivingEntity victim, DamageSource source) {
        if (!MobEffectCompat.hasEffect(victim, ACEffects.CORALIUM_PLAGUE) || EffectHooks.isCoraliumImmune(victim)) return null;
        if (victim instanceof Squid) return level.getRandom().nextBoolean() ? CommonEntities.CORALIUM_SQUID.get() : null;
        boolean ghoul = victim instanceof AbstractGhoul;
        if (!ghoul && !(victim instanceof Zombie) && !(victim instanceof Player)) return null;
        boolean turns = level.getDifficulty() == Difficulty.HARD && level.getRandom().nextBoolean() || level.getRandom().nextInt(8) == 0;
        if (!turns) return null;
        return ghoul ? GhoulEntities.DEPTHS_GHOUL.get() : CommonEntities.ABYSSAL_ZOMBIE.get();
    }

    private static EntityType<? extends Mob> dread(ServerLevel level, LivingEntity victim, DamageSource source) {
        if (!MobEffectCompat.hasEffect(victim, ACEffects.DREAD_PLAGUE) || EffectHooks.isDreadImmune(victim)
            || !level.getRandom().nextBoolean()) return null;
        if (victim.getType() == BossEntities.SKELETON_GOLIATH.get()) return BossEntities.DREADGUARD.get();
        if (victim instanceof Pig) return DemonEntities.DEMON_PIG.get();
        if (victim instanceof Cow) return DemonEntities.DEMON_COW.get();
        if (victim instanceof Chicken) return DemonEntities.DEMON_CHICKEN.get();
        if (victim instanceof Sheep) return DemonEntities.DEMON_SHEEP.get();
        if (victim instanceof AbstractGhoul) return GhoulEntities.DREADED_GHOUL.get();
        return victim instanceof Zombie || victim instanceof AbyssalZombie || victim instanceof Skeleton || victim instanceof Player
            ? CommonEntities.DREADLING.get() : CommonEntities.DREAD_SPAWN.get();
    }

    private static EntityType<? extends Mob> antimatter(ServerLevel level, LivingEntity victim, DamageSource source) {
        if (!MobEffectCompat.hasEffect(victim, ACEffects.ANTIMATTER) || EffectHooks.isAntimatterImmune(victim)) return null;
        if (victim instanceof AbyssalZombie) return AntiEntities.ANTI_ABYSSAL_ZOMBIE.get();
        if (victim instanceof AbstractGhoul) return AntiEntities.ANTI_GHOUL.get();
        if (victim instanceof Zombie) return AntiEntities.ANTI_ZOMBIE.get();
        if (victim instanceof Bat) return AntiEntities.ANTI_BAT.get();
        if (victim instanceof Chicken) return AntiEntities.ANTI_CHICKEN.get();
        if (victim instanceof Cow) return AntiEntities.ANTI_COW.get();
        if (victim instanceof Creeper) return AntiEntities.ANTI_CREEPER.get();
        if (victim instanceof Pig) return AntiEntities.ANTI_PIG.get();
        if (victim instanceof Skeleton) return AntiEntities.ANTI_SKELETON.get();
        if (victim instanceof Spider) return AntiEntities.ANTI_SPIDER.get();
        return victim instanceof Player ? AntiEntities.ANTI_PLAYER.get() : null;
    }

    private static EntityType<? extends Mob> configured(ServerLevel level, LivingEntity victim, DamageSource source) {
        if (victim instanceof DemonAnimal || victim instanceof EvilAnimal) return null;
        ComplexConfig.DemonTransformation change = ComplexConfig.demonTransformations().get(EntityType.getKey(victim.getType()));
        if (change == null || level.getRandom().nextFloat() >= change.chance()) return null;
        return switch (change.demonType()) {
            case 0 -> DemonEntities.DEMON_PIG.get();
            case 1 -> DemonEntities.DEMON_COW.get();
            case 2 -> DemonEntities.DEMON_CHICKEN.get();
            case 3 -> DemonEntities.DEMON_SHEEP.get();
            default -> null;
        };
    }

    /** What dies in the Dark Realm, by the hand of a shadow or by shadow itself can rise again as a shadow of its size. */
    private static EntityType<? extends Mob> shadow(ServerLevel level, LivingEntity victim, DamageSource source) {
        boolean amongShadows = level.dimension() == ACDimensions.DARK_REALM || source.is(ACDamageTypes.SHADOW)
            || source.getEntity() instanceof LivingEntity killer && CreatureKinds.isShadow(killer);
        if (!amongShadows || CreatureKinds.isShadow(victim)) return null;
        if (victim instanceof Player) return CommonEntities.SHADOW_MONSTER.get();
        if (victim instanceof AbstractGhoul) return GhoulEntities.SHADOW_GHOUL.get();
        if (level.getRandom().nextBoolean()) return null;
        if (victim.getBbHeight() >= 2.2F) return CommonEntities.SHADOW_BEAST.get();
        return victim.getBbHeight() >= 1.2F ? CommonEntities.SHADOW_MONSTER.get() : CommonEntities.SHADOW_CREATURE.get();
    }

    /** Bosses take their time to die. */
    private static boolean isBoss(LivingEntity victim) {
        return victim instanceof ACBossMob || victim instanceof EnderDragon || victim instanceof WitherBoss;
    }
}
