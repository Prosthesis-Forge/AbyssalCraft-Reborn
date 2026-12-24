package com.shinoow.abyssalcraft.content.creature.shoggoth;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** The lesser shoggoth, which grows into a shoggoth after eight food points. */
public class LesserShoggoth extends AbstractShoggoth {

    public LesserShoggoth(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return shoggothAttributes()
            .add(Attributes.MAX_HEALTH, 25.0D)
            .add(Attributes.ATTACK_DAMAGE, 6.0D);
    }

    @Override
    protected void performFoodAction() {
        if (spawnShoggoth(ShoggothEntities.SHOGGOTH.get(), MobSpawnType.CONVERSION) != null) {
            discard();
        }
    }

    @Override
    protected boolean isLargeShoggoth() {
        return false;
    }

    @Override
    protected PartProfile partProfile() {
        return new PartProfile(0.8F, 0.6F, 0.9F, 1.1F, 0.25D, 0.75D, 0.35D);
    }
}
