package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.AnimatableManager;

/** A servant that Cha'garoth has made of himself. Its blows pass on the plague. It needs the move {@link RestGoal#RISE}. */
abstract class DreadMinion extends EliteMob {

    /** The colour of the signs on the ground. */
    static final int SIGN = 0xE0561E;

    DreadMinion(EntityType<? extends Monster> type, Level level, EliteKind kind) {
        super(type, level, kind);
    }

    @Override
    protected void registerAttack() {
        Fighting.begin(this, goalSelector, 1.0D);
    }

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
}
