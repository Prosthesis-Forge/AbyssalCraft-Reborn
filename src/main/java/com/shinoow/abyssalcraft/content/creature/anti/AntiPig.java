package com.shinoow.abyssalcraft.content.creature.anti;

import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.Level;

/**
 * Anti-matter Pig.
 *
 * <p>Extends vanilla {@link Pig}, inheriting panic / mate / tempt / saddle-ride behaviour. Drops {@code anti_pork}
 * (loot table {@code entities/antipig}).
 */
public class AntiPig extends Pig implements AntiEntity {

    private final Annihilation annihilation = new Annihilation(this);

    public AntiPig(EntityType<? extends Pig> type, Level level) {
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
    public AntiPig getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return MobSpawnCompat.create(AntiEntities.ANTI_PIG.get(), level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Pig.createAttributes()
            .add(Attributes.MAX_HEALTH, 20.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }
}
