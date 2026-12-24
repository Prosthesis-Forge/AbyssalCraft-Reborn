package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.core.registry.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Gatekeeper minion that can rally nearby Remnants against its attacker. */
public final class GatekeeperMinionMob extends EliteMob {

    public GatekeeperMinionMob(EntityType<? extends Monster> type, Level level) {
        super(type, level, EliteKind.GATEKEEPER_MINION);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide() && source.getEntity() instanceof LivingEntity attacker
                && getRandom().nextInt(10) == 0) {
            RemnantMob.callForHelp(this, attacker);
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.event("shadow.death");
    }

    @Override
    protected SoundEvent stepSound() {
        return SoundEvents.SPIDER_STEP;
    }
}
