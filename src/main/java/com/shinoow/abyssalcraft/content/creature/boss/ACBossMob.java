package com.shinoow.abyssalcraft.content.creature.boss;

import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;

/**
 * A boss with a health bar that changes colour as its health falls and is shown to the players who track the boss.
 */
public abstract class ACBossMob extends ModeledMob {

    private static final EntityDataAccessor<Integer> AC_DEATH_TIME =
        SynchedEntityData.defineId(ACBossMob.class, EntityDataSerializers.INT);

    private final ServerBossEvent bossEvent;

    protected ACBossMob(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.bossEvent = (ServerBossEvent) new ServerBossEvent(
                getDisplayName(), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.PROGRESS).setDarkenScreen(true);
    }

    @Override
    protected float piercingDamage() {
        return 4.5F;
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        super.defineSyncedData(data);
        data.define(AC_DEATH_TIME, 0);
    }

    protected final int getSyncedDeathTime() {
        return entityData.get(AC_DEATH_TIME);
    }

    protected final void setSyncedDeathTime(int deathTime) {
        entityData.set(AC_DEATH_TIME, deathTime);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        float health = getHealth() / getMaxHealth();
        bossEvent.setProgress(health);
        bossEvent.setColor(health > 0.75F ? BossEvent.BossBarColor.BLUE
            : health > 0.5F ? BossEvent.BossBarColor.GREEN
            : health > 0.25F ? BossEvent.BossBarColor.YELLOW
            : BossEvent.BossBarColor.RED);
    }

    /** The way through the mod leads past its bosses, in a peaceful world too. */
    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossEvent.removePlayer(player);
    }
}
