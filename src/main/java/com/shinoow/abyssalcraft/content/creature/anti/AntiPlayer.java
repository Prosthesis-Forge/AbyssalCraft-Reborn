package com.shinoow.abyssalcraft.content.creature.anti;

import com.shinoow.abyssalcraft.content.creature.base.ACMob;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.registry.ModSounds;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Hostile anti-matter copy of a player. */
public class AntiPlayer extends ACMob implements AntiEntity {

    public AntiPlayer(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setCanPickUpLoot(ACConfig.antiPlayersPickupLoot.get());
    }

    @Override
    public void push(Entity other) {
        if (!annihilateOnContact(other)) super.push(other);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.event("antiplayer.hurt");
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createAttributes(30.0D, 3.0D, 0.30D);
    }
}
