package com.shinoow.abyssalcraft.content.plague;

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.data.RegistryCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;

/** The kinds of damage that only the mod deals. */
public final class ACDamageTypes {

    public static final ResourceKey<DamageType> CORALIUM = key("coralium");
    public static final ResourceKey<DamageType> DREAD = key("dread");
    public static final ResourceKey<DamageType> ANTIMATTER = key("antimatter");
    public static final ResourceKey<DamageType> ACID = key("acid");
    public static final ResourceKey<DamageType> SPELL = key("spell");
    public static final ResourceKey<DamageType> SHADOW = key("shadow");

    private ACDamageTypes() {}

    /** Damage that nobody causes. */
    public static DamageSource source(Level level, ResourceKey<DamageType> key) {
        return new DamageSource(RegistryCompat.holder(level, Registries.DAMAGE_TYPE, key));
    }

    public static DamageSource source(LivingEntity attacker, ResourceKey<DamageType> key) {
        return new DamageSource(RegistryCompat.holder(attacker.level(), Registries.DAMAGE_TYPE, key), attacker, attacker);
    }

    public static DamageSource projectile(Projectile projectile,
                                          ResourceKey<DamageType> key) {
        return new DamageSource(RegistryCompat.holder(projectile.level(), Registries.DAMAGE_TYPE, key), projectile, projectile.getOwner());
    }

    private static ResourceKey<DamageType> key(String id) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, ACRef.id(id));
    }
}
