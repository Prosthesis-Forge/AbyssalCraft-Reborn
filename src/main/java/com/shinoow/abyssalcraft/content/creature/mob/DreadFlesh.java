package com.shinoow.abyssalcraft.content.creature.mob;

import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.AnimatableManager;

/**
 * Flesh that the dread plague has melted and shaped anew. Its blows pass on the plague, and it rises out of a puddle of
 * itself, for which it needs the move {@link RestGoal#RISE}.
 */
abstract class DreadFlesh extends ModeledMob {

    /** The colour of the signs on the ground. */
    static final int SIGN = 0xE0561E;

    DreadFlesh(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    /** How deep its voice is, compared to that of others. */
    abstract float voice();

    @Override
    protected void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty) {
        super.onSpawn(level, difficulty);
        moves().start(RestGoal.RISE);
    }

    /** What Cha'garoth throws does not rise in the air. */
    @Override
    protected void serverStep() {
        super.serverStep();
        if (isPassenger() && moves().is(RestGoal.RISE)) moves().stop();
    }

    @Override
    public void afterBlow(Entity target) {
        Infection.dread(target);
    }

    /** Lets shreds of its flesh fly from a place. */
    final void shred(Vec3 place, int count, double size) {
        Blows.shards(this, "minecraft:nether_wart_block", place, count, size);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.performer(this, controllers, CreatureAnimations.Gait.WALKS, true, () -> moves().cue());
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * voice();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.event("dreadspawn.idle");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.event("dreadspawn.hit");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.event("dreadspawn.death");
    }

    @Override
    protected SoundEvent stepSound() {
        return SoundEvents.ZOMBIE_STEP;
    }
}
