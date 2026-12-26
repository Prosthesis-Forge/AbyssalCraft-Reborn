package com.shinoow.abyssalcraft.content.creature.ghoul;

import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Shadow ghoul, immune to poison. In the dark one sees only its eyes, until it leaps. Its leap blinds. */
public class ShadowGhoul extends AbstractGhoul {

    private static final int BLINDNESS = 50;
    /** How much of it takes shape and fades in a tick. */
    private static final float APPEARING = 0.15F;
    private static final float FADING = 0.03F;

    /** How far it has given up its hiding, from 0 to 1, now and a tick ago. */
    private float shown;
    private float shownBefore;

    public ShadowGhoul(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    protected void pounced(LivingEntity victim) {
        victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, BLINDNESS));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide()) return;
        shownBefore = shown;
        boolean betrayed = moves().current() != null || hurtTime > 0;
        shown = Mth.clamp(shown + (betrayed ? APPEARING : -FADING), 0.0F, 1.0F);
    }

    /** How far one sees it because of what it does, from 0 to 1. */
    public float shown(float partialTick) {
        return isDeadOrDying() ? 1.0F : Mth.lerp(partialTick, shownBefore, shown);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect() != MobEffects.POISON && super.canBeAffected(effect);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return ghoulAttributes(35.0D, 6.0D);
    }
}
