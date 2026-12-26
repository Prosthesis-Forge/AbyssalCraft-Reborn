package com.shinoow.abyssalcraft.content.creature.anti;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;

/**
 * Anti-matter Spider.
 *
 * <p>Extends vanilla {@link Spider}, inheriting wall-climbing, leaping, day-neutral aggression, and the skeleton
 * jockey. Drops string + {@code anti_spider_eye} (loot table {@code entities/antispider}).
 */
public class AntiSpider extends Spider implements AntiEntity {

    private final Annihilation annihilation = new Annihilation(this);

    public AntiSpider(EntityType<? extends Spider> type, Level level) {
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

    public static AttributeSupplier.Builder createAttributes() {
        return Spider.createAttributes()
            .add(Attributes.MAX_HEALTH, 24.0D)
            .add(Attributes.MOVEMENT_SPEED, 0.30D);
    }
}
