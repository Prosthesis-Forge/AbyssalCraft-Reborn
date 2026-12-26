package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

/** One of the four bosses with a health bar. Each fight has three phases, which begin as the boss loses its health. */
public abstract class BossMob extends ACBossMob {

    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(BossMob.class, EntityDataSerializers.INT);
    private static final int PHASES = 3;
    private static final String[] ANNOUNCEMENTS = {"engage", "phase", "last_phase"};

    private final BossKind kind;
    /** The phase that the players have been told about, 0 before the fight. */
    private int announced;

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
            case JZAHAR -> 400;
            case CHAGAROTH, SACTHOTH, DRAGON_BOSS -> 200;
        };
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        int reached = Mth.clamp(PHASES - (int) (getHealth() / getMaxHealth() * PHASES), 1, PHASES);
        if (isAlive() && reached > phase()) {
            entityData.set(PHASE, reached);
            beginPhase(reached);
        }
        if (getTarget() != null && phase() > announced) {
            announced = phase();
            announce(ANNOUNCEMENTS[announced - 1]);
        }
    }

    /** The phase of the fight, from 1 to 3. It never goes back, even if the boss heals. */
    public final int phase() {
        return entityData.get(PHASE);
    }

    /** Runs on the server when the second or third phase begins. */
    protected void beginPhase(int phase) {}

    @Override
    protected void defineSyncedData(SyncedData data) {
        super.defineSyncedData(data);
        data.define(PHASE, 1);
    }

    /** A boss that falls out of the world is gone without a trace. The kill command overcomes its protection. */
    @Override
    protected final boolean takeDamage(DamageSource source, float amount) {
        if (source.is(DamageTypes.FELL_OUT_OF_WORLD) && getY() < LevelCompat.bottom(level())) {
            discard();
            return false;
        }
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) ? super.takeDamage(source, amount) : takeBlow(source, amount);
    }

    /** Takes damage that the boss may be protected from. */
    protected boolean takeBlow(DamageSource source, float amount) {
        return super.takeDamage(source, Math.min(amount, heaviestBlow()));
    }

    /** What a single blow takes away at most, however strong it is. */
    protected float heaviestBlow() {
        return 30.0F;
    }

    @Override
    protected void tickDeath() {
        int duration = getACDeathDuration();
        if (level().isClientSide()) {
            deathTime = getACDeathTime();
            setDeltaMovement(0.0D, 0.0D, 0.0D);
            if (ACConfig.particleEntity.get()) showDeath(deathTime);
            return;
        }
        int acDeathTime = getACDeathTime() + 1;
        setSyncedDeathTime(acDeathTime);
        deathTime = acDeathTime;
        setDeltaMovement(0.0D, 0.0D, 0.0D);
        if (awardsExperience(acDeathTime)) ExperienceOrb.award((ServerLevel) level(), position(), 500);
        tickACDeath(acDeathTime);
        if (acDeathTime >= duration && !isRemoved()) {
            announce("defeated");
            level().broadcastEntityEvent(this, (byte) 60);
            remove(Entity.RemovalReason.KILLED);
        }
    }

    protected void tickACDeath(int deathTick) {}

    private boolean awardsExperience(int deathTick) {
        return (kind == BossKind.JZAHAR ? deathTick > 350 : deathTick > 150)
            && deathTick % 5 == 0;
    }

    /** Shows one tick of the death on a client. */
    private void showDeath(int time) {
        switch (kind) {
            case CHAGAROTH -> burst(time, ParticleTypes.FLAME, ParticleTypes.LAVA, ParticleTypes.LARGE_SMOKE);
            // They fall apart on their own. Nothing shall hide the coral that eats her, nor the blade that he leaves behind.
            case DRAGON_BOSS, SACTHOTH -> {}
            case JZAHAR -> smoulder(time);
        }
    }

    /** Shows particles at one random place in the body, and an explosion there at the end. */
    private void burst(int time, ParticleOptions... particles) {
        Vec3 place = position().add((random.nextDouble() - 0.5D) * 8.0D, 2.0D + (random.nextDouble() - 0.5D) * 4.0D,
            (random.nextDouble() - 0.5D) * 8.0D);
        for (ParticleOptions particle : particles) show(particle, place);
        if (time >= 190) show(ParticleTypes.EXPLOSION_EMITTER, place);
    }

    private void smoulder(int time) {
        Vec3 chest = position().add(0.0D, 1.5D, 0.0D);
        Vec3 head = position().add(0.0D, 2.5D, 0.0D);
        show(ParticleTypes.LARGE_SMOKE, chest);
        if (time < 200) show(ParticleTypes.LARGE_SMOKE, head);
        if (time >= 50 && time < 200) show(ParticleTypes.SMOKE, around());
        if (time >= 100 && time < 200) {
            show(ParticleTypes.LARGE_SMOKE, around());
            show(ParticleTypes.LAVA, head);
        }
        if (time >= 390) show(ParticleTypes.EXPLOSION_EMITTER, chest);
    }

    private Vec3 around() {
        return position().add(random.nextGaussian() * 1.5D, random.nextGaussian(), random.nextGaussian() * 1.5D);
    }

    private void show(ParticleOptions particle, Vec3 place) {
        level().addParticle(particle, place.x, place.y, place.z, 0.0D, 0.0D, 0.0D);
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        if (getACDeathTime() > 0) out.putInt("ACDeathTime", getACDeathTime());
        out.putInt("Phase", phase());
        out.putInt("DialogPhase", announced);
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        int acDeathTime = in.getInt("ACDeathTime");
        setSyncedDeathTime(acDeathTime);
        if (acDeathTime > 0) deathTime = acDeathTime;
        if (in.has("Phase")) entityData.set(PHASE, Mth.clamp(in.getInt("Phase"), 1, PHASES));
        announced = Math.max(0, in.getInt("DialogPhase"));
    }

    /** Lets the boss say something to the players around. */
    protected final void say(Component line) {
        announce(speech(line));
    }

    protected final Component speech(Component line) {
        return Component.translatable("chat.type.text", getDisplayName(), line);
    }

    private void announce(String event) {
        announce(Component.translatable("message.abyssalcraft.boss." + event, getDisplayName()));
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
