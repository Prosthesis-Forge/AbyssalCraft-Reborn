package com.shinoow.abyssalcraft.content.creature.demon;

import com.shinoow.abyssalcraft.content.creature.base.ACMob;
import com.shinoow.abyssalcraft.content.creature.block.DemonBlocks;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.InteractionCompat;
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
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.BaseFireBlock;

/** A corrupted farm animal: hostile, fireproof and able to set the ground on fire. */
public class DemonAnimal extends ACMob {

    private final AnimalKind kind;
    private boolean canBurn;

    public DemonAnimal(EntityType<? extends Monster> type, Level level, AnimalKind kind) {
        super(type, level);
        this.kind = kind;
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
        if (canBurn && isInWaterRainOrBubble()) canBurn = false;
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
}
