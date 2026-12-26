package com.shinoow.abyssalcraft.content.creature.ghoul;

import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.content.creature.move.Move;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.AttributeCompat;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import com.shinoow.abyssalcraft.platform.entity.IgniteCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.AnimatableManager;

import java.util.List;

/**
 * What all ghouls share. They run on all fours, leap at their prey, dig themselves out of soft ground and back into it
 * before the day, and forget everything over a piece of meat.
 */
public abstract class AbstractGhoul extends ModeledMob {

    static final String POUNCE = "attack.pounce";
    static final String STUMBLE = "misc.stumble";
    static final String RISE = "misc.rise";
    static final String BURROW = "misc.burrow";
    static final String EAT = "misc.eat";
    static final String HOWL = "misc.howl";

    /** How much faster they run than they walk. */
    protected static final double CHASE = 1.3D;
    /** How far one hears a howl. */
    protected static final double EARSHOT = 24.0D;
    private static final ResourceLocation SPURRED = ACRef.id("ghoul_spurred_on");
    private static final double SPURRED_SPEED = 0.2D;
    /** About as many ticks a leap lasts on level ground. */
    private static final double FLIGHT = 10.0D;
    private static final double FASTEST_LEAP = 0.85D;
    /** For so long after a wound a ghoul thinks of nothing but its enemy. */
    private static final int ANGRY = 100;

    /** The speed over the ground in a leap, or null while it does not fly. */
    private Vec3 flight;
    private final Move howl;
    private int hurtAt = -ANGRY;
    /** How long a howl still drives it on. */
    private int spurred;
    /** It digs itself in to leave the world. */
    private boolean leaving;

    protected AbstractGhoul(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        moves().add("attack.claw").lasts(9, 2, 9).reach(1.3D).turning(25.0F, 5.0F)
            .hits(() -> {
                Blows.sound(this, "entity.player.attack.sweep", 0.7F, 0.7F);
                Blows.strikeTarget(this, 2.0D, 1.0F);
            });
        moves().add("attack.bite").lasts(10, 2, 10).cooldown(40).reach(1.3D).turning(25.0F, 0.0F).weight(6)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(this, "entity.husk.ambient", 0.8F, 1.3F);
            })
            .hits(() -> {
                Blows.sound(this, "entity.phantom.bite", 1.0F, 0.7F);
                Blows.strikeTarget(this, 2.0D, 1.1F);
            });
        moves().add(POUNCE).lasts(14, 14, 12).cooldown(110).reach(3.0D, 7.0D).turning(30.0F, 0.0F).weight(20)
            .when(target -> canPounce())
            .windingUp(tick -> {
                if (tick == 1) Blows.sound(this, "entity.hoglin.angry", 1.0F, 0.6F);
            })
            .acting(this::fly)
            .onEnd(() -> flight = null);
        moves().add(STUMBLE).lasts(6, 10, 10).onCommand();
        moves().add(RISE).lasts(10, 14, 10).onCommand().windingUp(this::dig).acting(this::dig);
        moves().add(BURROW).lasts(8, 26, 6).onCommand().acting(this::dig).onEnd(() -> {
            if (leaving) discard();
        });
        moves().add(EAT).lasts(10, 70, 10).onCommand();
        howl = moves().add(HOWL).lasts(14, 26, 10).onCommand().harmless().hits(() -> {
            Blows.sound(this, "entity.goat.screaming.prepare_ram", 3.0F, 0.45F);
            Blows.sound(this, "entity.husk.ambient", 2.0F, 0.5F);
            howled();
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.performer(this, controllers, CreatureAnimations.Gait.RUNS, true, () -> moves().cue());
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(1, new MeatGoal(this));
        goalSelector.addGoal(4, new FleeSunGoal(this, 1.0D));
        goalSelector.addGoal(4, new BurrowGoal(this));
    }

    @Override
    protected void registerAttack() {
        Fighting.begin(this, goalSelector, CHASE);
    }

    protected static AttributeSupplier.Builder ghoulAttributes(double health, double damage) {
        return createAttributes(health, damage, 0.23D).add(Attributes.FOLLOW_RANGE, 42.0D);
    }

    protected final void burnInSunlightWhenConfigured() {
        if (ACConfig.ghouls_burn.get() && isHitBySun()) IgniteCompat.ignite(this, 8);
    }

    /** Whether it could leap now. */
    protected boolean canPounce() {
        return onGround();
    }

    /** Its leap has met somebody. */
    protected void pounced(LivingEntity victim) {}

    /** Flies at the target and strikes it on touching it. One that misses falls on its face. */
    private void fly(int tick) {
        LivingEntity target = getTarget();
        if (tick == 0) takeOff(target);
        if (flight == null) return;
        // The air and the ground of the start would slow it down.
        boolean wet = !level().getFluidState(blockPosition()).isEmpty();
        setDeltaMovement(flight.x, wet ? Math.max(getDeltaMovement().y, 0.42D) : getDeltaMovement().y, flight.z);
        boolean meets = target != null && target.isAlive() && Reach.gap(this, target) < 0.5D;
        if (!meets && (tick < 3 || !onGround())) return;
        flight = null;
        setDeltaMovement(getDeltaMovement().multiply(0.2D, 1.0D, 0.2D));
        if (target != null && Reach.gap(this, target) < 1.2D && Reach.isAhead(this, target, 160.0D) && Blows.strike(this, target, 1.25F)) {
            Blows.sound(this, "entity.phantom.bite", 1.0F, 0.6F);
            Body.knock(target, position(), 0.4D, 0.15D);
            pounced(target);
        } else {
            Blows.sound(this, "entity.husk.hurt", 0.8F, 0.6F);
            Blows.crumbs(this, position(), 12);
            moves().start(STUMBLE);
        }
    }

    private void takeOff(LivingEntity target) {
        Vec3 way = target == null ? Body.facing(this).scale(4.0D) : target.position().subtract(position()).multiply(1.0D, 0.0D, 1.0D);
        double length = way.length();
        flight = way.normalize().scale(Math.min(Math.max(length - 0.4D, 1.0D) / FLIGHT, FASTEST_LEAP));
        double height = target == null ? 0.0D : Math.max(0.0D, Math.min(target.getY() - getY(), 2.0D));
        EntityCompat.push(this, flight.x, 0.36D + length * 0.015D + height * 0.09D, flight.z);
        Blows.sound(this, "entity.hoglin.attack", 1.0F, 0.7F);
        Blows.crumbs(this, position(), 10);
    }

    /** Whether the ground under a place is soft enough to lie in it. */
    static boolean isSoft(LevelReader level, BlockPos feet) {
        return level.getBlockState(feet.below()).is(BlockTags.MINEABLE_WITH_SHOVEL);
    }

    private void dig(int tick) {
        if (tick % 3 == 0) Blows.crumbs(this, position().add(getRandom().nextGaussian() * 0.4D, 0.0D, getRandom().nextGaussian() * 0.4D), 8);
        if (tick % 6 == 0) Blows.sound(this, "item.hoe.till", 0.8F, 0.6F + getRandom().nextFloat() * 0.2F);
    }

    @Override
    protected void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty) {
        super.onSpawn(level, difficulty);
        if (isSoft(level, blockPosition())) moves().start(RISE);
    }

    /** Digs itself in and is gone. */
    final void leave() {
        leaving = true;
        moves().start(BURROW);
    }

    /** Something disturbs it on its way into the ground. */
    final void stay() {
        leaving = false;
        if (moves().is(BURROW)) moves().stop();
    }

    /** Whether somebody has hurt it a short time ago. */
    final boolean isAngry() {
        return tickCount - hurtAt < ANGRY;
    }

    /** The move with which it calls the others, usually only made in need. */
    protected final Move howl() {
        return howl;
    }

    /** What its howl does. */
    protected void howled() {
        rally(getTarget(), 0);
    }

    /** Sets all ghouls in earshot on an enemy, and lets them run faster for some ticks. */
    protected final void rally(LivingEntity enemy, int ticks) {
        List<AbstractGhoul> pack = level().getEntitiesOfClass(AbstractGhoul.class, getBoundingBox().inflate(EARSHOT),
            ghoul -> ghoul.isAlive() && ghoul.distanceToSqr(this) <= EARSHOT * EARSHOT);
        for (AbstractGhoul ghoul : pack) {
            if (ghoul != this && enemy != null && ghoul.getTarget() == null && ghoul.canAttack(enemy)) ghoul.setTarget(enemy);
            if (ticks > 0) ghoul.spur(ticks);
        }
    }

    private void spur(int ticks) {
        spurred = ticks;
        AttributeCompat.setBonus(getAttribute(Attributes.MOVEMENT_SPEED), SPURRED, SPURRED_SPEED, true);
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        if (spurred > 0 && --spurred == 0) AttributeCompat.setBonus(getAttribute(Attributes.MOVEMENT_SPEED), SPURRED, 0.0D, false);
    }

    @Override
    protected boolean takeDamage(DamageSource source, float amount) {
        boolean hurt = super.takeDamage(source, amount);
        if (hurt && source.getEntity() != null) hurtAt = tickCount;
        return hurt;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.event("ghoul.normal.idle");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.event("ghoul.hit");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.event("ghoul.death");
    }

    @Override
    protected SoundEvent stepSound() {
        return SoundEvents.ZOMBIE_STEP;
    }
}
