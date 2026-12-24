package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

/** One of the four bosses with a health bar. */
public abstract class BossMob extends ACBossMob {

    private final BossKind kind;
    private int dialogPhase;

    protected BossMob(EntityType<? extends Monster> type, Level level, BossKind kind) {
        super(type, level);
        this.kind = kind;
    }

    public BossKind kind() {
        return kind;
    }

    public int getACDeathTime() {
        return getSyncedDeathTime();
    }

    public int getACDeathDuration() {
        return switch (kind) {
            case JZAHAR -> 800;
            case CHAGAROTH, SACTHOTH, DRAGON_BOSS -> 200;
        };
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        int phase = getTarget() == null ? 0 : getHealth() <= getMaxHealth() * 0.5F ? 2 : 1;
        if (phase > dialogPhase) {
            dialogPhase = phase;
            announcePhase(phase == 1 ? "engage" : "phase");
        }
    }

    @Override
    protected void tickDeath() {
        int duration = getACDeathDuration();
        if (level().isClientSide()) {
            deathTime = getACDeathTime();
            setDeltaMovement(0.0D, 0.0D, 0.0D);
            return;
        }
        int acDeathTime = getACDeathTime() + 1;
        setSyncedDeathTime(acDeathTime);
        deathTime = acDeathTime;
        setDeltaMovement(0.0D, 0.0D, 0.0D);
        tickDeathEffects((ServerLevel) level(), acDeathTime);
        tickACDeath(acDeathTime);
        if (acDeathTime >= duration && !isRemoved()) {
            announcePhase("defeated");
            level().broadcastEntityEvent(this, (byte) 60);
            remove(Entity.RemovalReason.KILLED);
        }
    }

    protected void tickACDeath(int deathTick) {}

    private void tickDeathEffects(ServerLevel server, int deathTick) {
        if (awardsExperience(deathTick)) {
            ExperienceOrb.award(server, position(), 500);
        }
        if (!ACConfig.particleEntity.get()) return;
        switch (kind) {
            case CHAGAROTH -> sendDeathParticles(server, deathTick, ParticleTypes.FLAME, ParticleTypes.LAVA,
                ParticleTypes.LARGE_SMOKE);
            case SACTHOTH -> sendDeathParticles(server, deathTick, ParticleTypes.SMOKE, ParticleTypes.LARGE_SMOKE,
                ParticleTypes.EXPLOSION);
            case DRAGON_BOSS -> {
                if (deathTick >= 180) sendDeathParticles(server, deathTick, ParticleTypes.EXPLOSION_EMITTER);
            }
            case JZAHAR -> tickJzaharDeathParticles(server, deathTick);
        }
    }

    private boolean awardsExperience(int deathTick) {
        return (kind == BossKind.JZAHAR ? deathTick > 750 : deathTick > 150)
            && deathTick % 5 == 0;
    }

    private void sendDeathParticles(ServerLevel server, int deathTick, ParticleOptions... particles) {
        if (deathTick > 200) return;
        double x = getX() + (getRandom().nextDouble() - 0.5D) * 8.0D;
        double y = getY() + 2.0D + (getRandom().nextDouble() - 0.5D) * 4.0D;
        double z = getZ() + (getRandom().nextDouble() - 0.5D) * 8.0D;
        for (ParticleOptions particle : particles) server.sendParticles(particle, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        if (deathTick >= 190) server.sendParticles(ParticleTypes.EXPLOSION_EMITTER,
            x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    private void sendDeathParticles(ServerLevel server, int deathTick, ParticleOptions particle) {
        double x = getX() + (getRandom().nextDouble() - 0.5D) * 8.0D;
        double y = getY() + 2.0D + (getRandom().nextDouble() - 0.5D) * 4.0D;
        double z = getZ() + (getRandom().nextDouble() - 0.5D) * 8.0D;
        server.sendParticles(particle, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    private void tickJzaharDeathParticles(ServerLevel server, int deathTick) {
        if (deathTick < 800) server.sendParticles(ParticleTypes.LARGE_SMOKE,
            getX(), getY() + 1.5D, getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        if (deathTick < 400) server.sendParticles(ParticleTypes.LARGE_SMOKE,
            getX(), getY() + 2.5D, getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        if (deathTick >= 100 && deathTick < 400) {
            server.sendParticles(ParticleTypes.SMOKE, getX(), getY(), getZ(), 1, 1.5D, 1.0D, 1.5D, 0.0D);
        }
        if (deathTick >= 200 && deathTick < 400) {
            server.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(), getZ(), 1, 1.5D, 1.0D, 1.5D, 0.0D);
            server.sendParticles(ParticleTypes.LAVA, getX(), getY() + 2.5D, getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (deathTick >= 790) server.sendParticles(ParticleTypes.EXPLOSION_EMITTER,
            getX(), getY() + 1.5D, getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        if (getACDeathTime() > 0) out.putInt("ACDeathTime", getACDeathTime());
        out.putInt("DialogPhase", dialogPhase);
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        int acDeathTime = in.getInt("ACDeathTime");
        setSyncedDeathTime(acDeathTime);
        if (acDeathTime > 0) deathTime = acDeathTime;
        dialogPhase = Math.max(0, in.getInt("DialogPhase"));
    }

    /** Lets the boss say something to the players around. */
    protected final void say(Component line) {
        announce(speech(line));
    }

    protected final Component speech(Component line) {
        return Component.translatable("chat.type.text", getDisplayName(), line);
    }

    private void announcePhase(String phase) {
        announce(Component.translatable("message.abyssalcraft.boss." + phase, getDisplayName()));
    }

    private void announce(Component message) {
        if (!ACConfig.showBossDialogs.get()) return;
        for (ServerPlayer player : level().getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(64.0D))) {
            player.sendSystemMessage(message);
        }
    }

    /** @param pace the ticks between two times that the boss heals, both as the configuration says */
    protected final void regenerate(Supplier<Integer> pace, Supplier<Integer> amount) {
        if (amount.get() > 0 && pace.get() > 0 && tickCount % pace.get() == 0) heal(amount.get());
    }

    /** A boss is heard from far away. */
    @Override
    protected float getSoundVolume() {
        return 5.0F;
    }

    public static AttributeSupplier.Builder createAttributes(BossKind kind) {
        return createAttributes(kind.health(), kind.attack(), kind.speed())
            .add(Attributes.FOLLOW_RANGE, kind.followRange())
            .add(Attributes.ARMOR, kind.armor())
            .add(Attributes.KNOCKBACK_RESISTANCE, kind.knockbackResistance());
    }
}
