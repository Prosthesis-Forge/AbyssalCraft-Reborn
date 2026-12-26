package com.shinoow.abyssalcraft.content.creature.ghoul;

import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.platform.entity.ChaseGoal;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** The common ghoul. It hunts in packs that surround their prey, and calls for help when it is badly hurt. */
public class Ghoul extends AbstractGhoul {

    private SurroundGoal surround;

    public Ghoul(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerAttack() {
        surround = new SurroundGoal(this);
        Fighting.stand(this, goalSelector);
        goalSelector.addGoal(1, new RetreatGoal(this));
        goalSelector.addGoal(2, surround);
        goalSelector.addGoal(3, new ChaseGoal(this, CHASE));
    }

    @Override
    protected boolean canPounce() {
        return super.canPounce() && !surround.isRunning();
    }

    @Override
    public void aiStep() {
        burnInSunlightWhenConfigured();
        super.aiStep();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return ghoulAttributes(30.0D, 5.0D);
    }
}
