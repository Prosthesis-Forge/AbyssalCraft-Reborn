package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.behavior.BreathAttack;
import com.shinoow.abyssalcraft.content.plague.Infection;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import com.shinoow.abyssalcraft.content.plague.EffectHooks;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;

/** Dreadguard's persistent sixty-tick Dread breath attack. */
public final class DreadguardMob extends EliteMob {

    private static final EntityDataAccessor<Integer> BARF_TIMER =
        SynchedEntityData.defineId(DreadguardMob.class, EntityDataSerializers.INT);

    private static final BreathAttack DREAD_BREATH = new BreathAttack(ACDamageTypes.DREAD, 4.0D, 8.0D, 4.5F, 1.0F,
        EffectHooks::isDreadImmune, (victim, aimedAt) -> Infection.dread(victim));

    public DreadguardMob(EntityType<? extends Monster> type, Level level) {
        super(type, level, EliteKind.DREADGUARD);
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        super.defineSyncedData(data);
        data.define(BARF_TIMER, 0);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        int timer = entityData.get(BARF_TIMER);
        LivingEntity attackTarget = getTarget();
        if (attackTarget != null && attackTarget.isAlive() && distanceToSqr(attackTarget) <= 64.0D
                && timer <= -200) timer = 60;
        if (timer > 0) {
            setDeltaMovement(0.0D, getDeltaMovement().y, 0.0D);
            level().broadcastEntityEvent(this, (byte) 23);
            if (tickCount % 5 == 0 && timer > 30) {
                playSound(ModSounds.event("dreadguard.barf"), 0.7F + getRandom().nextFloat(),
                    0.2F + getRandom().nextFloat() * 0.5F);
            }
            DREAD_BREATH.breathe(this);
        }
        entityData.set(BARF_TIMER, timer - 1);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt) Infection.dread(target);
        return hurt;
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        out.putInt("BarfTimer", entityData.get(BARF_TIMER));
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        entityData.set(BARF_TIMER, in.getInt("BarfTimer"));
    }
}
