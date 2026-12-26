package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import com.shinoow.abyssalcraft.platform.entity.EntityPartCompat;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import software.bernie.geckolib.core.animation.AnimatableManager;

/**
 * The ghost of a dragon that serves Asorah. Its cry says that it is about to fall upon somebody, and a mark on the ground
 * says where. If it hits nobody, it is out of breath for a few seconds and flies so low that a sword reaches it.
 */
public final class DragonMinion extends EliteMob implements EntityPartCompat.Parent, Dragon {

    /** How long it cries before it falls. */
    static final int CRY = 24;

    private static final String DIVE = "attack.dive";
    private static final String TIRED = "misc.low";
    private static final int TIRED_TICKS = 80;

    private final MinionFlight flight = new MinionFlight(this);

    public DragonMinion(EntityType<? extends Monster> type, Level level) {
        super(type, level, EliteKind.DRAGON_MINION);
        noPhysics = true;
        moves().add(DIVE).lasts(CRY, MinionFlight.FALL + 7, 10).cooldown(120).reach(18.0D)
            .when(target -> flight.mayDive())
            .windingUp(flight::cry)
            .acting(flight::fall)
            .breaksAt(8.0F, () -> moves().start(TIRED))
            .onEnd(() -> {
                if (flight.land()) moves().start(TIRED);
            });
        moves().add("attack.bite").lasts(12, 3, 12).reach(1.0D)
            .when(target -> flight.mayBite() && Reach.isAhead(this, target, 70.0D))
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(this, "entity.phantom.ambient", 1.5F, 0.6F);
            })
            .hits(flight::bite);
        moves().add(TIRED).lastsUntilStopped().windingUp(tick -> {
            if (tick >= TIRED_TICKS) moves().stop();
        });
        moves().add(RestGoal.RISE).lasts(16, 10, 14).onCommand();
    }

    boolean isDiving() {
        return moves().is(DIVE);
    }

    /** Whether it flies low and slowly. */
    boolean isTired() {
        return moves().is(TIRED);
    }

    @Override
    protected void registerGoals() {
        Fighting.stand(this, goalSelector);
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        flight.tick();
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.performer(this, controllers, CreatureAnimations.Gait.FLIES, true, () -> moves().cue());
    }

    @Override
    public float pastYaw(int ticks, float partialTick) {
        return flight.pastYaw(ticks, partialTick) + 180.0F;
    }

    @Override
    public double pastY(int ticks, float partialTick) {
        return flight.pastY(ticks, partialTick);
    }

    @Override
    protected boolean isFlyingGiant() {
        return true;
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public EntityPartCompat.Part<?>[] getParts() {
        return flight.parts();
    }

    @Override
    public boolean hurtPart(EntityPartCompat.Part<?> part, DamageSource source, float amount) {
        if (!(source.getEntity() instanceof Player) && !source.is(DamageTypes.EXPLOSION)
                && !source.is(DamageTypes.PLAYER_EXPLOSION)) return false;
        return super.takeDamage(source, flight.isHead(part) ? amount : amount * 0.5F + 1.0F);
    }

    @Override
    protected boolean takeDamage(DamageSource source, float amount) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && super.takeDamage(source, amount);
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        flight.save(out);
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        flight.load(in);
    }

    @Override
    protected void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty) {
        super.onSpawn(level, difficulty);
        moves().start(RestGoal.RISE);
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.3F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENDER_DRAGON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENDER_DRAGON_HURT;
    }
}
