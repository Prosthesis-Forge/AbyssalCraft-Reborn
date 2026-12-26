package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.content.equipment.ToolItems;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import com.shinoow.abyssalcraft.platform.entity.IgniteCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.ai.goal.RestrictSunGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.AnimatableManager;

import java.util.List;

/**
 * The bones of a giant that was never quite human. It kneels like one more fossil until somebody comes near. The
 * cudgel that it carries has grown together with its arm; when a blow with it hits nothing, its weight pulls the giant over.
 */
public final class SkeletonGoliathMob extends EliteMob {

    private static final String STAGGER = "misc.stagger";
    private static final double WAKING = 9.0D;
    private static final int CALM = 100;
    private static final double SWEEP = 4.0D;
    private static final double STOMP_RADIUS = 2.8D;
    private static final int SIGN = 14;
    private static final int BONE = 0xD8CAA2;
    /** How much harder one hits it while it has lost its balance. */
    private static final float EXPOSED = 1.5F;

    private Omen omen;
    private boolean missed;

    public SkeletonGoliathMob(EntityType<? extends Monster> type, Level level) {
        super(type, level, EliteKind.SKELETON_GOLIATH);
        moves().add("attack.swat").lasts(12, 2, 12).reach(2.2D).turning(16.0F, 2.0F)
            .hits(() -> {
                Blows.sound(this, "entity.player.attack.sweep", 1.0F, 0.5F);
                Blows.strikeTarget(this, 2.9D, 1.0F);
            });
        moves().add("attack.sweep").lasts(22, 4, 16).cooldown(90).reach(3.6D).turning(10.0F, 0.0F).weight(12)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(this, "entity.wither_skeleton.ambient", 1.6F, 0.4F);
                if (tick == 16) Blows.sound(this, "entity.ravager.attack", 1.0F, 0.5F);
            })
            .acting(tick -> {
                if (tick == 0) sweep();
                if (tick == 3 && missed) stagger();
            });
        moves().add("attack.stomp").lasts(18, 2, 14).cooldown(130).reach(2.6D).turning(8.0F, 0.0F).weight(9)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(this, "entity.skeleton_horse.ambient", 1.5F, 0.4F);
                if (tick == 18 - SIGN) omen = Omen.mark((ServerLevel) level(), foot(), STOMP_RADIUS, SIGN, BONE);
                else if (omen != null) omen.setPos(foot());
            })
            .acting(tick -> {
                if (tick == 0) stomp();
                if (tick == 1 && missed) stagger();
            })
            .onEnd(() -> {
                if (omen != null) omen.discard();
                omen = null;
            });
        moves().add(STAGGER).lasts(6, 20, 8).onCommand();
        moves().add(RestGoal.REST).lastsUntilStopped();
        moves().add(RestGoal.RISE).lasts(16, 24, 14).onCommand().windingUp(this::rattle).acting(tick -> {
            rattle(tick);
            if (tick == 22) Blows.sound(this, "entity.wither_skeleton.ambient", 2.5F, 0.3F);
        });
    }

    /** The club passes everyone before and beside the giant. */
    private void sweep() {
        Blows.sound(this, "entity.player.attack.sweep", 1.6F, 0.3F);
        List<LivingEntity> victims = Reach.ahead(this, SWEEP, 200.0D);
        missed = victims.isEmpty();
        for (LivingEntity victim : victims) {
            if (Blows.strike(this, victim, 1.1F)) Body.knock(victim, position(), 0.9D, 0.3D);
        }
    }

    /** Where it puts its foot down. */
    private Vec3 foot() {
        return Reach.before(this, 1.3D);
    }

    private void stomp() {
        Vec3 place = foot();
        Blows.sound(this, "entity.generic.explode", 0.7F, 0.6F);
        Blows.crack(this, place, STOMP_RADIUS);
        List<LivingEntity> victims = Reach.near(this, place, STOMP_RADIUS);
        missed = victims.isEmpty();
        for (LivingEntity victim : victims) {
            if (Blows.strike(this, victim, 1.0F)) Body.knock(victim, place, 0.4D, 0.5D);
        }
    }

    private void stagger() {
        Blows.sound(this, "entity.skeleton.hurt", 1.5F, 0.4F);
        moves().start(STAGGER);
    }

    /** One bone after the other falls into its place. */
    private void rattle(int tick) {
        if (tick % 4 != 0) return;
        Blows.sound(this, "entity.skeleton.step", 1.0F, 0.4F + getRandom().nextFloat() * 0.3F);
        Blows.crumbs(this, position(), 6);
    }

    @Override
    protected boolean takeDamage(DamageSource source, float amount) {
        return super.takeDamage(source, moves().is(STAGGER) ? amount * EXPOSED : amount);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(5, new RestrictSunGoal(this));
        goalSelector.addGoal(6, new FleeSunGoal(this, 1.0D));
    }

    @Override
    protected void registerAttack() {
        goalSelector.addGoal(1, new RestGoal<>(this, WAKING, CALM, () -> onGround() && !isOnFire()));
        Fighting.begin(this, goalSelector, 1.0D);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.performer(this, controllers, CreatureAnimations.Gait.WALKS, true, () -> moves().cue());
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        if (isHitBySun()) IgniteCompat.ignite(this, 8);
    }

    @Override
    protected void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty) {
        super.onSpawn(level, difficulty);
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ToolItems.CUDGEL.get()));
        setDropChance(EquipmentSlot.MAINHAND, 0.085F);
        setCanPickUpLoot(ACConfig.hardcoreMode.get()
            || getRandom().nextFloat() < 0.55F * difficulty.getSpecialMultiplier());
        moves().start(RestGoal.RISE);
    }

    /** It cannot let go of its cudgel, so it only takes armor. */
    @Override
    public boolean canHoldItem(ItemStack stack) {
        return getEquipmentSlotForItem(stack) != EquipmentSlot.MAINHAND && super.canHoldItem(stack);
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.5F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return moves().is(RestGoal.REST) ? null : SoundEvents.SKELETON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SKELETON_DEATH;
    }

    @Override
    protected SoundEvent stepSound() {
        return SoundEvents.SKELETON_STEP;
    }
}
