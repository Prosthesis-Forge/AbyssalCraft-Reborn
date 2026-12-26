package com.shinoow.abyssalcraft.content.creature.anti;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;

/**
 * Anti-matter Abyssal Zombie.
 *
 * <p>Anti counterpart of the Abyssal Zombie (a coralium-plagued zombie). Extends vanilla {@link Zombie} for zombie
 * behaviour; drops {@code anti_plagued_flesh} (loot table {@code entities/antiabyssalzombie}). Attribute values track
 * non-hardcore tuning.
 */
public class AntiAbyssalZombie extends Zombie implements AntiEntity {

    private final Annihilation annihilation = new Annihilation(this);

    public AntiAbyssalZombie(EntityType<? extends Zombie> type, Level level) {
        super(type, level);
    }

    @Override
    public Annihilation annihilation() {
        return annihilation;
    }

    @Override
    public void push(Entity other) {
        if (!annihilation.touch(other)) super.push(other);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        annihilation.tick();
    }

    @Override
    public void handleEntityEvent(byte event) {
        if (!annihilation.show(event)) super.handleEntityEvent(event);
    }

    /** It flares up before each blow. */
    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.removeAllGoals(goal -> goal instanceof MeleeAttackGoal);
        goalSelector.addGoal(3, new FlaringAttackGoal<>(this));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Zombie.createAttributes()
            .add(Attributes.MAX_HEALTH, 25.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.23D)
            .add(Attributes.FOLLOW_RANGE, 42.0D)
            .add(Attributes.ATTACK_DAMAGE, 6.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D);
    }
}
