package com.shinoow.abyssalcraft.content.creature.misc;

import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.config.ComplexConfig;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.core.world.DimensionDataRegistry;
import com.shinoow.abyssalcraft.core.world.DimensionTeleport;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.ACSimpleEntity;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.UUID;

/**
 * Black hole, one of Jzahar's attacks. Drags nearby living entities toward its centre for its 300-tick lifetime,
 * excludes eldritch entities, and teleports close victims to a random available dimension while preserving the
 * J'zahar owner link across save/reload.
 */
public class BlackHole extends ACSimpleEntity {

    private UUID ownerUuid;
    private double speed = 0.05D;

    public BlackHole(EntityType<?> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public BlackHole setOwner(LivingEntity owner) {
        ownerUuid = owner == null ? null : owner.getUUID();
        return this;
    }

    @Override
    public void tick() {
        super.tick();
        if (tickCount > 300) {
            discard();
            return;
        }
        LivingEntity owner = owner();
        for (LivingEntity target : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(48.0D))) {
            if (!target.isAlive() || CreatureKinds.isEldritch(target)) continue;
            if (target.getY() < getY()) target.push(0.0D, 0.025D, 0.0D);
            double dx = getX() + (random.nextDouble() * 8.0D - 4.0D) - target.getX();
            double dy = getY() + (random.nextDouble() * 8.0D - 4.0D) - target.getY();
            double dz = getZ() + (random.nextDouble() * 8.0D - 4.0D) - target.getZ();
            double distanceSquared = Math.max(0.25D, dx * dx + dy * dy + dz * dz);
            target.push(dx / distanceSquared * 7.0D * speed,
                dy / distanceSquared * 7.0D * speed,
                dz / distanceSquared * 7.0D * speed);
            if (owner != null && ACConfig.hardcoreMode.get() && target.distanceToSqr(this) <= 36.0D) {
                target.hurt(damageSources().fellOutOfWorld(), 4.0F);
            }
            if (owner != null && target.distanceToSqr(this) <= 9.0D && level() instanceof ServerLevel) {
                teleport(target);
                if (ACConfig.hardcoreMode.get()) {
                    target.setHealth(target.getHealth() - 20.0F);
                    target.hurt(damageSources().cramming(), 50.0F);
                }
            }
        }
        speed += 0.0005D;
    }

    private LivingEntity owner() {
        if (ownerUuid == null || !(level() instanceof ServerLevel server)) return null;
        Entity entity = server.getEntity(ownerUuid);
        return entity instanceof LivingEntity living ? living : null;
    }

    private void teleport(LivingEntity target) {
        if (target.isOnPortalCooldown()) {
            target.setPortalCooldown();
            return;
        }
        List<ResourceKey<Level>> candidates = DimensionDataRegistry.instance().values().stream()
            .map(data -> data.dimension())
            .filter(dimension -> !dimension.equals(level().dimension()))
            .filter(dimension -> !ComplexConfig.blackHoleDimensionBlacklist().contains(ACRef.of(dimension)))
            .filter(dimension -> level().getServer().getLevel(dimension) != null)
            .toList();
        if (candidates.isEmpty()) return;
        // The same choice for the same creature, which may have to wait until the chunks there are loaded.
        int choice = Math.floorMod(31 * getId() + target.getId(), candidates.size());
        if (!(DimensionTeleport.teleport(target, candidates.get(choice)) instanceof LivingEntity moved)) return;
        moved.addEffect(MobEffectCompat.vanillaEffect(MobEffects.DAMAGE_RESISTANCE, 80, 255));
        moved.setPortalCooldown(ACConfig.portalCooldown.get());
    }

    @Override
    protected void saveData(DataWriter out) {
        out.putUuid("Owner", ownerUuid);
        out.putDouble("PullSpeed", speed);
    }

    @Override
    protected void loadData(DataReader in) {
        ownerUuid = in.getUuid("Owner");
        speed = in.getDouble("PullSpeed", 0.05D);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }
}
