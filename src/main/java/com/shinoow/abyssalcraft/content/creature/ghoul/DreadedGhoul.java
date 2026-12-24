package com.shinoow.abyssalcraft.content.creature.ghoul;

import com.shinoow.abyssalcraft.content.plague.Infection;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Dreaded ghoul: fireproof, spreads the dread plague. */
public class DreadedGhoul extends AbstractGhoul {

    public DreadedGhoul(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt) Infection.dread(target);
        return hurt;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return ghoulAttributes(35.0D, 6.0D);
    }
}
