package com.shinoow.abyssalcraft.content.creature.demon;

import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;
import com.shinoow.abyssalcraft.content.creature.block.DemonBlocks;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.content.creature.move.Move;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.InteractionCompat;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import com.shinoow.abyssalcraft.platform.item.DurabilityCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.AnimatableManager;

/**
 * A corrupted farm animal: hostile, fireproof and able to set the ground on fire. It is grey and brittle, crumbles at
 * every blow, and breaks out of the hide of the animal that it has been.
 */
public abstract class DemonAnimal extends ModeledMob {

    /** What it breaks out of the hide with. The model wears the hide only then. */
    public static final String RISE = "misc.rise";
    private static final int RISING = 26;
    /** The tick in which the hide bursts. */
    private static final int BURST = 12;
    /** What it does now and then when it is alone, once in so many ticks. */
    private static final int BOREDOM = 500;
    private static final String DUST = "minecraft:light_gray_concrete_powder";

    private final AnimalKind kind;
    private final Move habit;
    private boolean canBurn;

    /** @param habit how many ticks {@code misc.habit} lasts */
    protected DemonAnimal(EntityType<? extends Monster> type, Level level, AnimalKind kind, int habit) {
        super(type, level);
        this.kind = kind;
        moves().add(RISE).lasts(RISING, 0, 0).onCommand().windingUp(this::breakOut);
        this.habit = moves().add("misc.habit").lasts(habit, 0, 0).onCommand().windingUp(this::showHabit);
    }

    @Override
    protected void registerAttack() {
        Fighting.begin(this, goalSelector, 1.0D);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.performer(this, controllers, CreatureAnimations.Gait.WALKS, true, () -> moves().cue());
    }

    private void breakOut(int tick) {
        Vec3 middle = position().add(0.0D, getBbHeight() * 0.6D, 0.0D);
        if (tick < BURST && tick % 3 == 0) {
            Blows.sound(this, "item.axe.strip", 0.8F, 0.5F + tick * 0.03F);
            Blows.shards(this, kind.hide(), middle, 5, getBbWidth() * 0.3D);
        } else if (tick == BURST) {
            Blows.sound(this, "entity.turtle.egg_break", 1.2F, 0.5F);
            playSound(kind.ambient(), 1.5F, 0.4F);
            Blows.shards(this, kind.hide(), middle, 40, getBbWidth() * 0.4D);
        }
    }

    /** Runs in every tick of its habit. */
    protected void showHabit(int tick) {}

    @Override
    protected void serverStep() {
        super.serverStep();
        if (getTarget() != null) {
            if (moves().current() == habit) moves().stop();
        } else if (moves().current() == null && onGround() && getRandom().nextInt(BOREDOM) == 0) {
            moves().start(habit);
        }
    }

    @Override
    protected boolean takeDamage(DamageSource source, float amount) {
        boolean hurt = super.takeDamage(source, amount);
        if (hurt) crumble(6);
        return hurt;
    }

    @Override
    protected void tickDeath() {
        super.tickDeath();
        if (deathTime % 4 == 1) crumble(4 + deathTime);
    }

    private void crumble(int count) {
        Blows.shards(this, DUST, position().add(0.0D, getBbHeight() * 0.5D, 0.0D), count, getBbWidth() * 0.35D);
    }

    public AnimalKind kind() {
        return kind;
    }

    public boolean canBurn() {
        return canBurn;
    }

    @Override
    public void tick() {
        super.tick();
        if (isOnFire() && fireEnabled()) canBurn = true;
        if (canBurn && isInWaterOrRain()) canBurn = false;
        if (!level().isClientSide() && fireEnabled()) {
            if (!canBurn && hasFlammableBlock()) canBurn = true;
            if (canBurn) spreadFire();
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (fireEnabled() && held.is(Items.FLINT_AND_STEEL) && !canBurn) {
            player.playSound(SoundEvents.FLINTANDSTEEL_USE, 1.0F, getRandom().nextFloat() * 0.4F + 0.8F);
            canBurn = true;
            if (!level().isClientSide()) DurabilityCompat.damageHeld(held, 1, player, hand);
            return InteractionCompat.success(level());
        }
        return super.mobInteract(player, hand);
    }

    @Override
    protected void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty) {
        super.onSpawn(level, difficulty);
        if (level.getLevel().dimension() == Level.OVERWORLD && ACConfig.demonAnimalFire.get()
                && getRandom().nextInt(3) == 0
            || level.getLevel().dimension() == Level.NETHER && getRandom().nextBoolean()) {
            canBurn = true;
        }
        if (takesThePlaceOfAnother(level)) moves().start(RISE);
    }

    /** Whether it appears where an evil animal is sheared, or where an animal has just died. */
    private boolean takesThePlaceOfAnother(ServerLevelAccessor level) {
        return !level.getEntitiesOfClass(LivingEntity.class, getBoundingBox(), other -> other != this
            && (other instanceof EvilAnimal || other.isDeadOrDying()) && other.distanceToSqr(this) < 0.01D).isEmpty();
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        out.putBoolean("CanBurn", canBurn);
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        canBurn = in.getBoolean("CanBurn");
    }

    private boolean fireEnabled() {
        return ACConfig.demonAnimalFire.get() || ACConfig.hardcoreMode.get();
    }

    private boolean hasFlammableBlock() {
        BlockPos min = BlockPos.containing(getBoundingBox().minX, getBoundingBox().minY, getBoundingBox().minZ);
        BlockPos max = BlockPos.containing(getBoundingBox().maxX, getBoundingBox().maxY, getBoundingBox().maxZ);
        return BlockPos.betweenClosedStream(min, max)
            .anyMatch(pos -> level().getBlockState(pos).ignitedByLava());
    }

    private void spreadFire() {
        for (int corner = 0; corner < 4; corner++) {
            double offsetX = (corner % 2 * 2 - 1) * 0.25D;
            double offsetZ = (corner / 2 % 2 * 2 - 1) * 0.25D;
            BlockPos pos = BlockPos.containing(getX() + offsetX, getY(), getZ() + offsetZ);
            if (level().isEmptyBlock(pos) && BaseFireBlock.canBePlacedAt(level(), pos, Direction.UP)) {
                level().setBlockAndUpdate(pos, ACConfig.mimicFire.get()
                    ? DemonBlocks.MIMIC_FIRE.get().defaultBlockState()
                    : BaseFireBlock.getState(level(), pos));
            }
        }
    }

    /** The attributes of the demon and evil animals. */
    public static AttributeSupplier.Builder createAttributes(double maxHealth) {
        return createAttributes(maxHealth, 3.0D, 0.25D);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return kind.ambient();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return kind.death();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.GHAST_HURT;
    }

    @Override
    protected SoundEvent stepSound() {
        return kind.step();
    }

    /** The voice of the animal, much too deep. */
    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6F;
    }
}
