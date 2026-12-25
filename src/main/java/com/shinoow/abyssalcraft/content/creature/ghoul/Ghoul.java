package com.shinoow.abyssalcraft.content.creature.ghoul;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** The common ghoul. */
public class Ghoul extends AbstractGhoul {

    public Ghoul(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    public void aiStep() {
        burnInSunlightWhenConfigured();
        super.aiStep();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return ghoulAttributes(30.0D, 5.0D);
    }
}
