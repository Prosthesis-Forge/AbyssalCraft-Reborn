package com.shinoow.abyssalcraft.content.creature.anti;

import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.level.Level;

/**
 * Anti-matter Chicken.
 *
 * <p>Extends vanilla {@link Chicken}, inheriting panic / mate / tempt-with-seeds behaviour and periodic egg-laying.
 * Drops {@code anti_chicken} + feathers (loot table {@code entities/antichicken}).
 */
public class AntiChicken extends Chicken implements AntiEntity {

    private final Annihilation annihilation = new Annihilation(this);

    public AntiChicken(EntityType<? extends Chicken> type, Level level) {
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

    @Override
    public AntiChicken getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return MobSpawnCompat.create(AntiEntities.ANTI_CHICKEN.get(), level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Chicken.createAttributes()
            .add(Attributes.MAX_HEALTH, 8.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }
}
