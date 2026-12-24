package com.shinoow.abyssalcraft.content.creature.shoggoth;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** The shoggoth. */
public class Shoggoth extends AbstractShoggoth {

    public Shoggoth(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return shoggothAttributes()
            .add(Attributes.MAX_HEALTH, 50.0D)
            .add(Attributes.ATTACK_DAMAGE, 8.0D);
    }

    @Override
    protected void performFoodAction() {
        AbstractShoggoth offspring = spawnShoggoth(ShoggothEntities.LESSER_SHOGGOTH.get(),
            net.minecraft.world.entity.MobSpawnType.BREEDING);
        if (offspring != null) {
            playSound(com.shinoow.abyssalcraft.core.registry.ModSounds.event("shoggoth.birth"), 1.0F,
                (getRandom().nextFloat() - getRandom().nextFloat()) * 0.2F + 1.0F);
            launchOffspring(offspring);
        }
    }

    @Override
    protected PartProfile partProfile() {
        return new PartProfile(1.1F, 0.6F, 1.2F, 1.4F, 0.5D, 1.2D, 0.5D);
    }
}
