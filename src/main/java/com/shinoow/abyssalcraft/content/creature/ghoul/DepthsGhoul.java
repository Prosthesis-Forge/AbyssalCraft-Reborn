package com.shinoow.abyssalcraft.content.creature.ghoul;

import com.shinoow.abyssalcraft.platform.entity.AttributeCompat;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import com.shinoow.abyssalcraft.content.plague.EffectHooks;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.entity.MobEffectCompat;
import com.shinoow.abyssalcraft.content.plague.ACEffects;
import com.shinoow.abyssalcraft.core.registry.ModSounds;


import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

/**
 * The Depths Ghoul (owned by PD-5, Stage D2a).
 *
 * <p>Faithful port of 1.12.2 {@code EntityDepthsGhoul}: 35 health, 6 attack damage, four named
 * variants, a rare baby form, underwater breathing and coralium plague on hit.
 */
public class DepthsGhoul extends AbstractGhoul {

    private static final EntityDataAccessor<Integer> TYPE =
        SynchedEntityData.defineId(DepthsGhoul.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BABY =
        SynchedEntityData.defineId(DepthsGhoul.class, EntityDataSerializers.BOOLEAN);
    private static final ResourceLocation BABY_SPEED = ACRef.id("depths_ghoul_baby_speed");

    public DepthsGhoul(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        super.defineSyncedData(data);
        data.define(TYPE, 0);
        data.define(BABY, false);
    }

    public int getGhoulType() {
        return entityData.get(TYPE);
    }

    public void setGhoulType(int type) {
        entityData.set(TYPE, Math.max(0, Math.min(3, type)));
    }

    @Override
    public boolean isBaby() {
        return entityData.get(BABY);
    }

    @Override
    public void setBaby(boolean baby) {
        entityData.set(BABY, baby);
        AttributeCompat.setBonus(getAttribute(Attributes.MOVEMENT_SPEED), BABY_SPEED, 0.5D, baby);
        refreshDimensions();
    }

    @Override
    public void aiStep() {
        burnInSunlightWhenConfigured();
        super.aiStep();
    }

    @Override
    public Component getName() {
        return switch (getGhoulType()) {
            case 1 -> Component.literal("Pete");
            case 2 -> Component.literal("Mr. Wilson");
            case 3 -> Component.literal("Dr. Orange");
            default -> super.getName();
        };
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return switch (getGhoulType()) {
            case 1 -> ModSounds.event("ghoul.pete.idle");
            case 2 -> ModSounds.event("ghoul.wilson.idle");
            case 3 -> ModSounds.event("ghoul.orange.idle");
            default -> super.getAmbientSound();
        };
    }

    @Override
    protected void onSpawn(ServerLevelAccessor level, DifficultyInstance difficulty) {
        super.onSpawn(level, difficulty);
        if (getRandom().nextFloat() < 0.2F) setGhoulType(getRandom().nextInt(4));
        setBaby(getRandom().nextFloat() < 0.05F);
    }

    @Override
    protected void saveData(DataWriter out) {
        super.saveData(out);
        out.putInt("GhoulType", getGhoulType());
        out.putBoolean("IsBaby", isBaby());
    }

    @Override
    protected void loadData(DataReader in) {
        super.loadData(in);
        if (in.has("GhoulType")) setGhoulType(in.getInt("GhoulType"));
        setBaby(in.getBoolean("IsBaby"));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return ghoulAttributes()
            .add(Attributes.MAX_HEALTH, 35.0D)
            .add(Attributes.ATTACK_DAMAGE, 6.0D);
    }

    @Override
    protected String lootTable() {
        return switch (getGhoulType()) {
            case 1 -> "depths_ghoul_pete";
            case 2 -> "depths_ghoul_wilson";
            case 3 -> "depths_ghoul_orange";
            default -> "depths_ghoul";
        };
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hurt = super.doHurtTarget(target);
        if (hurt && target instanceof LivingEntity living && !EffectHooks.isCoraliumImmune(living)
                && (ACConfig.shouldInfect.get() || isInAbyssalWasteland())) {
            living.addEffect(MobEffectCompat.effectInstance(ACEffects.CORALIUM_PLAGUE, 100, 0));
        }
        return hurt;
    }

    private boolean isInAbyssalWasteland() {
        return level().dimension().location().getNamespace().equals("abyssalcraft")
            && level().dimension().location().getPath().equals("abyssal_wasteland");
    }
}
