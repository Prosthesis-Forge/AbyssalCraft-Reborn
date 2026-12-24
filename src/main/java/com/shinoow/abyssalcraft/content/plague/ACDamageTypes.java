package com.shinoow.abyssalcraft.content.plague;

import com.shinoow.abyssalcraft.platform.data.RegistryCompat;
import com.shinoow.abyssalcraft.platform.ACRef;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;

/** The three armor-piercing legacy AbyssalCraft damage sources. */
public final class ACDamageTypes {

    public static final ResourceKey<DamageType> CORALIUM = key("coralium");
    public static final ResourceKey<DamageType> DREAD = key("dread");
    public static final ResourceKey<DamageType> ANTIMATTER = key("antimatter");
    public static final ResourceKey<DamageType> ACID = key("acid");
    public static final ResourceKey<DamageType> SPELL = key("spell");
    public static final ResourceKey<DamageType> SHADOW = key("shadow");

    private ACDamageTypes() {}

    public static DamageSource source(LivingEntity entity, ResourceKey<DamageType> key) {
        return new DamageSource(RegistryCompat.holder(entity.level(), Registries.DAMAGE_TYPE, key));
    }

    public static DamageSource attributedSource(LivingEntity caster, ResourceKey<DamageType> key) {
        return new DamageSource(RegistryCompat.holder(caster.level(), Registries.DAMAGE_TYPE, key), caster, caster);
    }

    public static DamageSource projectile(net.minecraft.world.entity.projectile.Projectile projectile,
                                          ResourceKey<DamageType> key) {
        return new DamageSource(RegistryCompat.holder(projectile.level(), Registries.DAMAGE_TYPE, key), projectile, projectile.getOwner());
    }

    private static ResourceKey<DamageType> key(String id) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, ACRef.id(id));
    }
}