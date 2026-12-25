package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.behavior.Breath;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;

/** Sacthoth, who climbs walls, blinds the players around, follows those who run away and breathes shadow. */
public final class SacthothBoss extends BossMob {

    public SacthothBoss(EntityType<? extends Monster> type, Level level) {
        super(type, level, BossKind.SACTHOTH);
        breathes(Breath.Kind.SACTHOTH);
    }

    @Override
    public boolean onClimbable() {
        return horizontalCollision;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        regenerate(ACConfig.sacthothHealingPace, ACConfig.sacthothHealingAmount);
        applyBlindnessAura();
        trackDistantPlayer();
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 60));
        }
        return hurt;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.IN_WALL)) {
            teleportRandomly();
            return false;
        }
        if (source.is(DamageTypes.EXPLOSION) || source.is(DamageTypes.PLAYER_EXPLOSION)
                || source.getDirectEntity() instanceof Projectile) return false;
        if (source.is(DamageTypes.FELL_OUT_OF_WORLD) && getY() <= 0.0D && !level().isClientSide()) {
            discard();
            return false;
        }
        if (amount > 30.0F) amount = 10.0F + getRandom().nextInt(10);
        return super.hurt(source, amount);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BLAZE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BLAZE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.event("sacthoth.death");
    }

    @Override
    protected void tickACDeath(int deathTick) {
        if (!(level() instanceof ServerLevel server)) return;
        if (deathTick >= 100 && deathTick <= 110) spawnShadow(server, CommonEntities.SHADOW_CREATURE.get());
        if (deathTick >= 160 && deathTick <= 165) spawnShadow(server, CommonEntities.SHADOW_MONSTER.get());
        if (deathTick == 200) spawnShadow(server, CommonEntities.SHADOW_BEAST.get());
    }

    private void spawnShadow(ServerLevel level,
                             EntityType<? extends Mob> type) {
        Mob shadow = MobSpawnCompat.create(type, level);
        if (shadow == null) return;
        shadow.absMoveTo(getX(), getY(), getZ(), getYRot(), getXRot());
        MobSpawnCompat.finalizeSpawn(level, shadow, MobSpawnType.SPAWNER);
        level.addFreshEntity(shadow);
    }

    private void applyBlindnessAura() {
        for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(30.0D),
                player -> player.isAlive() && !player.isCreative() && !player.isSpectator())) {
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40));
        }
    }

    private void trackDistantPlayer() {
        Player player = level().getNearestPlayer(this, 160.0D);
        if (player == null || player.isCreative() || player.isSpectator() || distanceTo(player) < 50.0F) return;
        double dx = player.getX() - getX();
        double dy = player.getY() - getY();
        double dz = player.getZ() - getZ();
        if (dx > 50.0D) attemptTeleport(player.getX() + 30.0D, player.getY(), player.getZ());
        else if (dx < -50.0D) attemptTeleport(player.getX() - 30.0D, player.getY(), player.getZ());
        else if (dz > 50.0D) attemptTeleport(player.getX(), player.getY(), player.getZ() - 30.0D);
        else if (dz < -50.0D) attemptTeleport(player.getX(), player.getY(), player.getZ() + 30.0D);
        else if (Math.abs(dy) > 50.0D) attemptTeleport(player.getX(), player.getY(), player.getZ());
    }

    private boolean teleportRandomly() {
        return attemptTeleport(getX() + (getRandom().nextDouble() - 0.5D) * 64.0D,
            getY() + getRandom().nextInt(64) - 32.0D,
            getZ() + (getRandom().nextDouble() - 0.5D) * 64.0D);
    }

    private boolean attemptTeleport(double x, double y, double z) {
        double oldX = getX();
        double oldY = getY();
        double oldZ = getZ();
        if (!randomTeleport(x, y, z, true)) return false;
        level().playSound(null, oldX, oldY, oldZ, SoundEvents.ENDERMAN_TELEPORT,
            getSoundSource(), 1.0F, 1.0F);
        playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
        return true;
    }
}
