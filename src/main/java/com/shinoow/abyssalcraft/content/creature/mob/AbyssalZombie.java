package com.shinoow.abyssalcraft.content.creature.mob;

import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;
import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.config.ComplexConfig;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.AttributeCompat;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import com.shinoow.abyssalcraft.platform.entity.IgniteCompat;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FleeSunGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.AnimatableManager;

/**
 * Somebody who drowned in liquid coralium. Coral has made a hammer of one arm, which no shield stands. It lies on its
 * face on the ground of a pool, where it looks like a small reef, until somebody comes near.
 */
public final class AbyssalZombie extends ModeledMob {

    private static final EntityDataAccessor<Boolean> BABY =
        SynchedEntityData.defineId(AbyssalZombie.class, EntityDataSerializers.BOOLEAN);
    private static final ResourceLocation BABY_SPEED = ACRef.id("abyssal_zombie_baby_speed");
    private static final double BABY_BONUS = 0.5D;
    private static final double SWIMMING = 0.02D;
    /** How near somebody has to come to the pool in which it lies. */
    private static final double WAKING = 7.0D;
    private static final int CALM = 60;
    private static final double HAMMER_RADIUS = 1.8D;
    private static final int SIGN = 12;
    private static final int CORAL = 0x35C9AE;

    private Omen omen;

    public AbyssalZombie(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        moves().add("attack.slash").lasts(10, 2, 10).reach(1.2D).turning(20.0F, 4.0F)
            .hits(() -> {
                Blows.sound(this, "entity.player.attack.sweep", 0.7F, 0.6F);
                Blows.strikeTarget(this, 1.9D, 1.0F);
            });
        moves().add("attack.hammer").lasts(22, 2, 20).cooldown(110).reach(2.0D).turning(12.0F, 0.0F).weight(14)
            .windingUp(tick -> {
                if (tick == 2) Blows.sound(this, "entity.drowned.ambient", 1.2F, 0.5F);
                if (tick == 22 - SIGN) omen = Omen.mark((ServerLevel) level(), anvil(), HAMMER_RADIUS, SIGN, CORAL);
                else if (omen != null) omen.setPos(anvil());
            })
            .hits(this::hammer)
            .onEnd(() -> {
                if (omen != null) omen.discard();
                omen = null;
            });
        moves().add(RestGoal.REST).lastsUntilStopped();
        moves().add(RestGoal.RISE).lasts(12, 14, 8).onCommand().windingUp(tick -> {
            if (tick == 4) Blows.sound(this, "entity.drowned.ambient_water", 1.0F, 0.6F);
        }).acting(tick -> {
            if (tick == 0 && PoolGoal.isIn(this)) Blows.sound(this, "entity.player.splash.high_speed", 0.7F, 0.7F);
        });
    }

    /** Where the hammer comes down. */
    private Vec3 anvil() {
        return Reach.before(this, 1.7D * getScaleOfAge());
    }

    private void hammer() {
        Vec3 place = anvil();
        Blows.sound(this, "entity.zombie.attack_iron_door", 0.8F, 0.5F);
        Blows.crack(this, place, HAMMER_RADIUS * 0.6D);
        Blows.shards(this, "minecraft:tube_coral_block", place.add(0.0D, 0.3D, 0.0D), 14, 0.4D);
        for (LivingEntity victim : Reach.near(this, place, HAMMER_RADIUS)) {
            boolean shielded = DamageCompat.isBlocked(victim, damageSources().mobAttack(this));
            boolean hurt = Blows.strike(this, victim, 1.5F);
            if (shielded) knockShieldAside(victim);
            if (hurt || shielded) Body.knock(victim, position(), 0.9D, 0.35D);
        }
    }

    /** The shield takes the blow, but the arm that holds it does not stand it. */
    private static void knockShieldAside(LivingEntity victim) {
        DamageCompat.disableShield(victim);
        Blows.sound(victim, "item.shield.break", 0.8F, 0.8F);
    }

    private double getScaleOfAge() {
        return isBaby() ? 0.5D : 1.0D;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createAttributes(25.0D, 6.0D, 0.23D)
            .add(Attributes.FOLLOW_RANGE, 42.0D)
            .add(Attributes.ARMOR, 2.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // The drowned sink. They swim only to get at somebody.
        goalSelector.removeAllGoals(goal -> goal instanceof FloatGoal);
        goalSelector.addGoal(0, new FloatGoal(this) {
            @Override
            public boolean canUse() {
                return getTarget() != null && super.canUse();
            }
        });
        goalSelector.addGoal(4, new FleeSunGoal(this, 1.0D));
        goalSelector.addGoal(4, new PoolGoal(this));
    }

    @Override
    protected void registerAttack() {
        goalSelector.addGoal(1, new RestGoal<>(this, WAKING, CALM, () -> onGround() && PoolGoal.isIn(this)));
        Fighting.begin(this, goalSelector, 1.0D);
    }

    /** Like all walking dead it wants to get at villagers, traders and their iron golems too. */
    @Override
    protected void registerPrey() {
        addPlayersAsPrey();
        targetSelector.addGoal(3, EntityCompat.attackAny(this, 10, other -> other.getType() == EntityType.IRON_GOLEM
            || other instanceof Merchant && !(other instanceof Monster)));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.performer(this, controllers, CreatureAnimations.Gait.WALKS, true, () -> moves().cue());
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        super.defineSyncedData(data);
        data.define(BABY, false);
    }

    @Override
    public boolean isBaby() {
        return entityData.get(BABY);
    }

    @Override
    public void setBaby(boolean baby) {
        entityData.set(BABY, baby);
        AttributeCompat.setBonus(getAttribute(Attributes.MOVEMENT_SPEED), BABY_SPEED, BABY_BONUS, baby);
        refreshDimensions();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (BABY.equals(key)) refreshDimensions();
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        if (isHitBySun()) burnInSun();
        if (moves().current() == null && getNavigation().isInProgress() && PoolGoal.isIn(this)) {
            setDeltaMovement(getDeltaMovement().add(Body.facing(this).scale(SWIMMING)));
        }
    }

    /** A helmet keeps the sun off until it falls to pieces. */
    private void burnInSun() {
        ItemStack helmet = getItemBySlot(EquipmentSlot.HEAD);
        if (helmet.isEmpty()) {
            IgniteCompat.ignite(this, 8);
        } else if (helmet.isDamageableItem()) {
            helmet.setDamageValue(helmet.getDamageValue() + getRandom().nextInt(2));
            if (helmet.getDamageValue() >= helmet.getMaxDamage()) setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        }
    }

    @Override
    public void afterBlow(Entity target) {
        Infection.byCarrierOfCoralium(target);
    }

    @Override
    protected void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty) {
        super.onSpawn(level, difficulty);
        setCanPickUpLoot(ACConfig.hardcoreMode.get()
            || getRandom().nextFloat() < 0.55F * difficulty.getSpecialMultiplier());
        setBaby(getRandom().nextFloat() < 0.05F);
        populateDefaultEquipmentSlots(getRandom(), difficulty);
        moves().start(RestGoal.RISE);
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource random, DifficultyInstance difficulty) {
        super.populateDefaultEquipmentSlots(random, difficulty);
        if (random.nextFloat() >= (difficulty.getDifficulty() == Difficulty.HARD ? 0.05F : 0.01F)) return;
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(random.nextInt(3) == 0 ? Items.IRON_SWORD : Items.IRON_SHOVEL));
    }

    @Override
    public boolean canHoldItem(ItemStack stack) {
        return !ComplexConfig.mobItemPickupBlacklist().contains(BuiltInRegistries.ITEM.getKey(stack.getItem()))
            && super.canHoldItem(stack);
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        out.putBoolean("IsBaby", isBaby());
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        setBaby(in.getBoolean("IsBaby"));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return moves().is(RestGoal.REST) ? null : ModSounds.event("abyssalzombie.idle");
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.event("abyssalzombie.hit");
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.event("abyssalzombie.death");
    }

    @Override
    protected SoundEvent stepSound() {
        return SoundEvents.ZOMBIE_STEP;
    }
}
