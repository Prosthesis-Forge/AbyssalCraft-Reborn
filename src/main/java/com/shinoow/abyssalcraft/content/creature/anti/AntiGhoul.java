package com.shinoow.abyssalcraft.content.creature.anti;

import com.shinoow.abyssalcraft.content.creature.base.ModeledMob;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.content.creature.ghoul.GhoulEntities;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;

import software.bernie.geckolib.core.animation.AnimatableManager;

/** Anti-matter ghoul. */
public class AntiGhoul extends ModeledMob implements AntiEntity {


    public AntiGhoul(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CreatureAnimations.walker(this, controllers);
    }

    @Override
    public void push(Entity other) {
        if (!annihilateOnContact(other)) super.push(other);
    }

    @Override
    public void die(DamageSource source) {
        boolean transform = !isDeadOrDying() && level() instanceof ServerLevel
            && (source.is(ACDamageTypes.CORALIUM) || source.is(ACDamageTypes.DREAD));
        super.die(source);
        if (transform) transformToOmothol((ServerLevel) level());
    }

    private void transformToOmothol(ServerLevel level) {
        var ghoul = GhoulEntities.OMOTHOL_GHOUL.get().create(level);
        if (ghoul == null) return;
        ghoul.moveTo(getX(), getY(), getZ(), getYRot(), getXRot());
        MobSpawnCompat.finalizeSpawn(level, ghoul, MobSpawnType.CONVERSION);
        if (hasCustomName()) ghoul.setCustomName(getCustomName());
        level.addFreshEntity(ghoul);
        discard();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createAttributes(45.0D, 5.0D, 0.28D);
    }
}
