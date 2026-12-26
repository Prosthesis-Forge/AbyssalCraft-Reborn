package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Fighting;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animation.AnimatableManager;

/**
 * A false Sacthoth. It fights as he does but hardly hurts, and bursts at the first blow. Its blade is only a shadow, its
 * eyes cast no light, and nobody hears its steps. It leaves nothing behind and vanishes with him.
 */
public final class SacthothImage extends ModeledMob {

    private static final double HEALTH = 20.0D;
    /** What is left of the damage of a blow. */
    private static final float MIGHT = 0.2F;

    private final SacthothBlade blade = new SacthothBlade(this, () -> MIGHT, this::burst);
    @Nullable
    private SacthothBoss original;

    public SacthothImage(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        blade.learn(target -> true, target -> true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createAttributes(HEALTH, BossKind.SACTHOTH.attack(), BossKind.SACTHOTH.speed())
            .add(Attributes.FOLLOW_RANGE, 40.0D).add(Attributes.KNOCKBACK_RESISTANCE, BossKind.SACTHOTH.knockbackResistance());
    }

    void belongTo(SacthothBoss original) {
        this.original = original;
        if (original.hasCustomName()) setCustomName(original.getCustomName());
    }

    @Override
    protected void registerAttack() {
        Fighting.begin(this, goalSelector, 1.0D);
    }

    @Override
    protected void serverStep() {
        super.serverStep();
        blade.follow();
        if (original != null && (!original.isAlive() || original.isRemoved())) burst();
    }

    /** Whether it lies on the ground as a flat shadow. */
    public boolean isFlat(float partialTick) {
        return blade.isSunk(partialTick);
    }

    /** Falls apart into smoke. */
    void burst() {
        if (isRemoved()) return;
        Blows.cloud(this, ParticleTypes.LARGE_SMOKE, position().add(0.0D, getBbHeight() * 0.5D, 0.0D), 40, 0.8D, 0.03D);
        Blows.sound(this, "entity.illusioner.mirror_move", 1.2F, 1.4F);
        discard();
    }

    @Override
    protected boolean takeDamage(DamageSource source, float amount) {
        if (level().isClientSide()) return false;
        if (SacthothBlade.isEvaded(source)) {
            blade.evade(source);
            return false;
        }
        if (source.getEntity() == null && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        burst();
        return true;
    }

    @Override
    public boolean onClimbable() {
        return horizontalCollision;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return false;
    }

    @Override
    protected boolean staysInPeaceful() {
        return true;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState ground) {}

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.performer(this, controllers, CreatureAnimations.Gait.WALKS, true, () -> moves().cue());
    }
}
