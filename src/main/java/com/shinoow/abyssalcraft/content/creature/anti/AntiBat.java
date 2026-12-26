package com.shinoow.abyssalcraft.content.creature.anti;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.level.Level;

/**
 * Anti-matter Bat.
 *
 * <p>Extends vanilla {@link Bat}, inheriting hanging / erratic-flight ambient behaviour. Drops nothing (like the
 * vanilla bat), so it carries no loot table.
 */
public class AntiBat extends Bat implements AntiEntity {

    private final Annihilation annihilation = new Annihilation(this);

    public AntiBat(EntityType<? extends Bat> type, Level level) {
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

    @Override
    protected BodyRotationControl createBodyControl() {
        return new BackwardsControl(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 6.0D);
    }
}
