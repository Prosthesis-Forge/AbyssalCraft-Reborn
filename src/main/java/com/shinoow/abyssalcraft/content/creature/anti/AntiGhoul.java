package com.shinoow.abyssalcraft.content.creature.anti;

import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;

import software.bernie.geckolib.core.animation.AnimatableManager;

/** Anti-matter ghoul. */
public class AntiGhoul extends ModeledMob implements AntiEntity {


    public AntiGhoul(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.walker(this, controllers);
    }

    @Override
    public void push(Entity other) {
        if (!annihilateOnContact(other)) super.push(other);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createAttributes(45.0D, 5.0D, 0.28D);
    }
}
