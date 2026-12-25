package com.shinoow.abyssalcraft.api;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

/** Where a plugin registers creatures. */
public interface ACPluginContext {

    /** Shoggoths hunt these creatures. */
    void registerShoggothFood(EntityType<? extends LivingEntity> entityType);

    /** The Dread Plague does not harm these creatures. */
    void registerDreadPlagueImmunity(EntityType<? extends LivingEntity> entityType);

    /** These creatures pass the Dread Plague on, and it does not harm them. */
    void registerDreadPlagueCarrier(EntityType<? extends LivingEntity> entityType);

    /** The Coralium Plague does not harm these creatures. */
    void registerCoraliumPlagueImmunity(EntityType<? extends LivingEntity> entityType);

    /** These creatures pass the Coralium Plague on, and it does not harm them. */
    void registerCoraliumPlagueCarrier(EntityType<? extends LivingEntity> entityType);
}
