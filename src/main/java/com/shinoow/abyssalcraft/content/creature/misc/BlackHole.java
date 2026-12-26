package com.shinoow.abyssalcraft.content.creature.misc;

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
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.UUID;

/**
 * One of the spells of J'zahar. It grows, drags everybody around towards it, and swallows those who come too close: they
 * find themselves in another dimension. Whoever stays on the ground can walk away from its edge.
 */
public class BlackHole extends ACSimpleEntity {

    /** The ticks in which it grows to its full size, and in which it shrinks again. */
    public static final int GROWING = 40;
    private static final int SHRINKING = 15;
    private static final int LIFE = 240;
    /** How close to its middle somebody is swallowed. */
    public static final double MOUTH = 2.4D;
    private static final double RANGE = 14.0D;
    private static final double STRENGTH = 0.1D;
    /** In hardcore mode it hurts whoever is closer than this many blocks. */
    private static final double HARDCORE_RANGE = 6.0D;

    private UUID ownerUuid;

    public BlackHole(EntityType<?> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public BlackHole setOwner(LivingEntity owner) {
        ownerUuid = owner == null ? null : owner.getUUID();
        return this;
    }

    /** How large it is, from 0 to 1. */
    public float size(float partialTick) {
        float age = tickCount + partialTick;
        return Mth.clamp(Math.min(age / GROWING, (LIFE - age) / SHRINKING), 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        super.tick();
        if (tickCount > LIFE) {
            discard();
            return;
        }
        float size = size(0.0F);
        Pull.drag(this, RANGE, STRENGTH * size);
        if (owner() == null) return;
        boolean hardcore = ACConfig.hardcoreMode.get();
        for (LivingEntity victim : Pull.victims(this, HARDCORE_RANGE)) {
            if (hardcore) victim.hurt(damageSources().fellOutOfWorld(), 4.0F);
            if (Pull.distance(this, victim) > MOUTH * size) continue;
            teleport(victim);
            if (!hardcore) continue;
            victim.setHealth(victim.getHealth() - 20.0F);
            victim.hurt(damageSources().cramming(), 50.0F);
        }
    }

    /** Whoever has made it. A client does not know them, nor does a hole that has lost them swallow anybody. */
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
        out.putInt("Age", tickCount);
    }

    @Override
    protected void loadData(DataReader in) {
        ownerUuid = in.getUuid("Owner");
        tickCount = in.getInt("Age");
    }
}
