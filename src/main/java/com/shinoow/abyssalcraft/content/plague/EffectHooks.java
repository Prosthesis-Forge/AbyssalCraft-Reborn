package com.shinoow.abyssalcraft.content.plague;

import com.shinoow.abyssalcraft.api.ACPluginRegistry;
import com.shinoow.abyssalcraft.api.ACPluginRegistry.Role;
import com.shinoow.abyssalcraft.content.creature.PurgeHooks;
import com.shinoow.abyssalcraft.content.creature.anti.AntiEntity;
import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.content.creature.mob.Dreadling;
import com.shinoow.abyssalcraft.content.knowledge.KnowledgeHooks;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.config.ComplexConfig;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

import java.util.function.Predicate;
import java.util.function.Supplier;

/** Server-side plague, antidote and antimatter behavior. */
public final class EffectHooks {

    private EffectHooks() {}

    public static void coraliumTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide()) return;
        if (entity instanceof ServerPlayer player && entity.tickCount % 200 == 0) {
            KnowledgeHooks.onPlagueTick(player, "coralium_plague");
        }
        if (entity.tickCount % 200 == 0 && entity.getRandom().nextFloat() > 0.7F && !isPurged(entity)) {
            spreadNearby(entity, ACEffects.CORALIUM_PLAGUE, 2.0D, EffectHooks::isCoraliumImmune);
        }
        if (!isCoraliumImmune(entity) && entity.tickCount % Math.max(1, 40 >> amplifier) == 0) {
            entity.hurt(ACDamageTypes.source(entity.level(), ACDamageTypes.CORALIUM), 2.0F);
        }
    }

    public static void dreadTick(LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide()) return;
        DreadPlagueSpread.tick((ServerLevel) entity.level(), entity.blockPosition(), amplifier, entity.tickCount);
        if (entity instanceof ServerPlayer player) {
            if (entity.tickCount % 200 == 0) KnowledgeHooks.onPlagueTick(player, "dread_plague");
            player.causeFoodExhaustion(0.025F * (amplifier + 2));
        }
        if (entity.tickCount % 100 == 0 && entity.getRandom().nextFloat() > 0.3F && !isPurged(entity)) {
            spreadNearby(entity, ACEffects.DREAD_PLAGUE, 3.0D, EffectHooks::isDreadImmune);
        }
        if (!isDreadImmune(entity) && entity.tickCount % Math.max(1, 25 >> amplifier) == 0) {
            entity.hurt(ACDamageTypes.source(entity.level(), ACDamageTypes.DREAD), 1.0F);
        }
    }

    public static void antimatterTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide() && !isAntimatterImmune(entity)) {
            entity.hurt(ACDamageTypes.source(entity.level(), ACDamageTypes.ANTIMATTER), 5.0F);
        }
    }

    public static void coraliumAntidoteTick(LivingEntity entity, int amplifier) {
        MobEffectCompat.removeEffect(entity, ACEffects.CORALIUM_PLAGUE);
    }

    public static void dreadAntidoteTick(LivingEntity entity, int amplifier) {
        MobEffectCompat.removeEffect(entity, ACEffects.DREAD_PLAGUE);
    }

    public static void onLivingHurt(LivingEntity victim, DamageSource source) {
        if (victim.level().isClientSide() || isPurged(victim) || !(source.getEntity() instanceof LivingEntity attacker)) return;
        if (MobEffectCompat.hasEffect(attacker, ACEffects.CORALIUM_PLAGUE)
                && !isCoraliumImmune(victim) && victim.getRandom().nextFloat() > 0.5F) {
            copyEffect(attacker, victim, ACEffects.CORALIUM_PLAGUE);
        } else if (isCoraliumCarrier(attacker) && !isCoraliumImmune(victim)
                && victim.getRandom().nextFloat() > 0.5F) {
            victim.addEffect(MobEffectCompat.effectInstance(ACEffects.CORALIUM_PLAGUE, 600, 0));
        }
        if (MobEffectCompat.hasEffect(attacker, ACEffects.DREAD_PLAGUE)
                && !isDreadImmune(victim) && victim.getRandom().nextFloat() > 0.5F) {
            copyEffect(attacker, victim, ACEffects.DREAD_PLAGUE);
        } else if (isDreadCarrier(attacker) && !isDreadImmune(victim)
                && victim.getRandom().nextFloat() > 0.5F) {
            victim.addEffect(MobEffectCompat.effectInstance(ACEffects.DREAD_PLAGUE, 600, 0));
        }
    }

    public static void onDeath(LivingEntity victim) {
        if (isPurged(victim)) return;
        boolean hasCoralium = MobEffectCompat.hasEffect(victim, ACEffects.CORALIUM_PLAGUE);
        boolean hasDread = MobEffectCompat.hasEffect(victim, ACEffects.DREAD_PLAGUE);
        if (hasCoralium) {
            spreadDeath(victim, ACEffects.CORALIUM_PLAGUE, EffectHooks::isCoraliumImmune);
        }
        if (hasDread) {
            spreadDeath(victim, ACEffects.DREAD_PLAGUE, EffectHooks::isDreadImmune);
        } else if (isDreadCarrier(victim) && !(victim instanceof Dreadling)) {
            createCarrierCloud(victim, ACEffects.DREAD_PLAGUE);
        }
        if (!hasCoralium && isCoraliumCarrier(victim)) {
            createCarrierCloud(victim, ACEffects.CORALIUM_PLAGUE);
        }
    }

    private static void createCarrierCloud(LivingEntity source, Supplier<MobEffect> effect) {
        if (ACConfig.no_potion_clouds.get()) return;
        AreaEffectCloud cloud = new AreaEffectCloud(source.level(), source.getX(), source.getY(), source.getZ());
        cloud.addEffect(MobEffectCompat.effectInstance(effect, 600, 0));
        cloud.setRadius(Math.max(1.0F, source.getBbWidth()));
        cloud.setDuration(100 + source.getRandom().nextInt(100));
        cloud.setRadiusPerTick((3.0F - cloud.getRadius()) / cloud.getDuration());
        source.level().addFreshEntity(cloud);
    }

    private static void spreadNearby(LivingEntity source, Supplier<MobEffect> effect, double radius,
                                     Predicate<LivingEntity> immune) {
        MobEffectInstance active = MobEffectCompat.getEffect(source, effect);
        if (active == null) return;
        for (LivingEntity target : source.level().getEntitiesOfClass(LivingEntity.class,
                source.getBoundingBox().inflate(radius), entity -> entity != source && !immune.test(entity))) {
            if (target.getRandom().nextBoolean()) copyEffect(active, target, effect);
        }
    }

    private static void spreadDeath(LivingEntity source, Supplier<MobEffect> effect,
                                    Predicate<LivingEntity> immune) {
        MobEffectInstance active = MobEffectCompat.getEffect(source, effect);
        if (active == null) return;
        if (!ACConfig.no_potion_clouds.get() && source.getRandom().nextFloat() > 0.1F) {
            AreaEffectCloud cloud = new AreaEffectCloud(source.level(), source.getX(), source.getY(), source.getZ());
            cloud.addEffect(MobEffectCompat.effectInstance(effect, 600, active.getAmplifier()));
            cloud.setRadius(Math.max(1.0F, source.getBbWidth()));
            cloud.setDuration(100 + source.getRandom().nextInt(100));
            cloud.setRadiusPerTick((3.0F - cloud.getRadius()) / cloud.getDuration());
            source.level().addFreshEntity(cloud);
            return;
        }
        AABB area = source.getBoundingBox().inflate(6.0D, 2.0D, 6.0D);
        for (LivingEntity target : source.level().getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != source && !immune.test(entity))) {
            double distance = source.distanceToSqr(target);
            if (distance < 32.0D) {
                int duration = (int) ((1.0D - Math.sqrt(distance) / 8.0D) * active.getDuration() + 0.5D);
                if (duration > 20) target.addEffect(MobEffectCompat.effectInstance(effect, duration, active.getAmplifier()));
            }
        }
    }

    private static void copyEffect(LivingEntity source, LivingEntity target, Supplier<MobEffect> effect) {
        MobEffectInstance active = MobEffectCompat.getEffect(source, effect);
        if (active != null) copyEffect(active, target, effect);
    }

    private static void copyEffect(MobEffectInstance active, LivingEntity target, Supplier<MobEffect> effect) {
        target.addEffect(MobEffectCompat.effectInstance(effect, Math.max(600, active.getDuration()), active.getAmplifier()));
    }

    private static boolean isPurged(LivingEntity entity) {
        return PurgeHooks.isPurged(entity);
    }

    public static boolean isCoraliumImmune(LivingEntity entity) {
        ResourceLocation id = entityId(entity);
        return isCoraliumCarrier(entity) || CreatureKinds.isEldritch(entity) || ComplexConfig.coraliumImmunity().contains(id)
            || ACPluginRegistry.has(Role.CORALIUM_PLAGUE_IMMUNITY, entity.getType());
    }

    public static boolean isDreadImmune(LivingEntity entity) {
        ResourceLocation id = entityId(entity);
        return isDreadCarrier(entity) || CreatureKinds.isEldritch(entity) || ComplexConfig.dreadImmunity().contains(id)
            || ACPluginRegistry.has(Role.DREAD_PLAGUE_IMMUNITY, entity.getType());
    }

    public static boolean isAntimatterImmune(LivingEntity entity) {
        return entity instanceof AntiEntity || CreatureKinds.isEldritch(entity)
            || entity.getItemBySlot(EquipmentSlot.CHEST)
                .is(BuiltInRegistries.ITEM.get(ACRef.id("ethaxium_chestplate")));
    }

    public static boolean isCoraliumCarrier(LivingEntity entity) {
        return CreatureKinds.is(entity, CreatureKinds.CORALIUM_CARRIERS);
    }

    public static boolean isDreadCarrier(LivingEntity entity) {
        return CreatureKinds.is(entity, CreatureKinds.DREAD_CARRIERS);
    }

    private static ResourceLocation entityId(LivingEntity entity) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
    }
}
