package com.shinoow.abyssalcraft.content.creature.anti;

import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.AnimatableManager;

/** Anti-matter ghoul. It claws and bites like a living one, but it has forgotten all that the others can besides. */
public class AntiGhoul extends ModeledMob implements AntiEntity {

    private final Annihilation annihilation = new Annihilation(this);

    public AntiGhoul(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        moves().add("attack.claw").lasts(9, 2, 9).reach(1.3D).turning(25.0F, 5.0F)
            .hits(() -> {
                Blows.sound(this, "entity.player.attack.sweep", 0.7F, 1.4F);
                Blows.strikeTarget(this, 2.0D, 1.0F);
            });
        moves().add("attack.bite").lasts(10, 2, 10).cooldown(40).reach(1.3D).turning(25.0F, 0.0F).weight(6)
            .hits(() -> {
                Blows.sound(this, "entity.phantom.bite", 1.0F, 1.4F);
                Blows.strikeTarget(this, 2.0D, 1.1F);
            });
    }

    @Override
    protected void registerAttack() {
        Fighting.begin(this, goalSelector, 1.0D);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.performer(this, controllers, CreatureAnimations.Gait.RUNS, true, () -> moves().cue());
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
        return createAttributes(45.0D, 5.0D, 0.23D);
    }
}
