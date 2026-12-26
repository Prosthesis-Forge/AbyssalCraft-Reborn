package com.shinoow.abyssalcraft.content.creature.misc;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.entity.ACSimpleEntity;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * One of the spells of J'zahar. It pulls everybody around towards its center, more and more, and then bursts. The burst
 * does not reach behind walls.
 */
public class Implosion extends ACSimpleEntity {

    /** The ticks until the burst. */
    public static final int PULLING = 70;
    /** How far the burst reaches. */
    public static final double BURST = 5.5D;
    private static final double RANGE = 16.0D;
    private static final double WEAKEST = 0.05D;
    private static final double STRONGEST = 0.13D;
    /** The damage in its center and at the rim. */
    private static final float WORST = 20.0F;
    private static final float LEAST = 10.0F;
    /** What it does in hardcore mode to those who are closer than this many blocks. */
    private static final float HARDCORE = 100.0F;
    private static final double HARDCORE_BURST = 5.0D;
    private static final double CORE = 2.0D;

    private UUID ownerUuid;

    public Implosion(EntityType<?> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public Implosion setOwner(LivingEntity owner) {
        ownerUuid = owner == null ? null : owner.getUUID();
        return this;
    }

    /** How close the burst is, from 0 to 1. */
    public float progress(float partialTick) {
        return Mth.clamp((tickCount + partialTick) / PULLING, 0.0F, 1.0F);
    }

    @Override
    public void tick() {
        super.tick();
        if (tickCount == 1) playSound(ModSounds.event("jzahar.charge"), 5.0F, 1.0F);
        if (tickCount > PULLING) {
            if (level() instanceof ServerLevel server) burst(server);
            discard();
            return;
        }
        Pull.drag(this, RANGE, Mth.lerp(progress(0.0F), WEAKEST, STRONGEST));
        if (level().isClientSide()) return;
        for (LivingEntity victim : Pull.victims(this, CORE)) {
            victim.hurt(damageSources().lightningBolt(), ACConfig.hardcoreMode.get() ? 8.0F : 4.0F);
        }
    }

    private void burst(ServerLevel server) {
        server.levelEvent(null, 3000, blockPosition(), 0);
        playSound(ModSounds.event("jzahar.blast"), 5.0F, 1.0F);
        for (LivingEntity victim : Pull.victims(this, RANGE)) {
            if (Pull.isSheltered(this, victim)) continue;
            double distance = Math.max(0.0D, Pull.distance(this, victim) - victim.getBbWidth() * 0.5D);
            boolean near = distance <= BURST;
            if (near) {
                DamageCompat.endCooldown(victim);
                victim.hurt(damageSources().lightningBolt(), ACConfig.hardcoreMode.get() && distance <= HARDCORE_BURST ? HARDCORE
                    : (float) Mth.lerp(distance / BURST, WORST, LEAST));
            }
            Vec3 way = victim.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D).normalize().scale(near ? 1.2D : 0.4D);
            EntityCompat.push(victim, way.x, near ? 0.6D : 0.2D, way.z);
        }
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
