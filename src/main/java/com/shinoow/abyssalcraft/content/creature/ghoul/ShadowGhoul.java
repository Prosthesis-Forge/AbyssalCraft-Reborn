package com.shinoow.abyssalcraft.content.creature.ghoul;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Shadow ghoul, immune to poison. */
public class ShadowGhoul extends AbstractGhoul {

    public ShadowGhoul(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return ghoulAttributes(35.0D, 6.0D);
    }
}
