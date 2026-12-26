package com.shinoow.abyssalcraft.content.creature.projectile;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.entity.EntityTypeCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import java.util.function.Supplier;

/** The projectiles. */
public final class ProjectileEntities {

    private ProjectileEntities() {}

    /** {@code minecraft:entity_type} registrar in the AbyssalCraft namespace. */
    public static final ModRegistrar<EntityType<?>> ENTITIES =
        ModRegistrar.of(Registries.ENTITY_TYPE, ModInfo.MOD_ID);

    public static final Supplier<EntityType<AcidProjectile>> ACID_PROJECTILE = EntityTypeCompat.register(ENTITIES, "acidprojectile",
        EntityType.Builder.<AcidProjectile>of(AcidProjectile::new, MobCategory.MISC).sized(0.25F, 0.25F));

    public static final Supplier<EntityType<DreadSlug>> DREAD_SLUG = EntityTypeCompat.register(ENTITIES, "dreadslug",
        EntityType.Builder.<DreadSlug>of(DreadSlug::new, MobCategory.MISC).sized(0.25F, 0.25F));

    public static final Supplier<EntityType<InkProjectile>> INK_PROJECTILE = EntityTypeCompat.register(ENTITIES, "inkprojectile",
        EntityType.Builder.<InkProjectile>of(InkProjectile::new, MobCategory.MISC).sized(0.25F, 0.25F));

    public static final Supplier<EntityType<CoraliumArrow>> CORALIUM_ARROW = EntityTypeCompat.register(ENTITIES, "coraliumarrow",
        EntityType.Builder.<CoraliumArrow>of(CoraliumArrow::new, MobCategory.MISC).sized(0.5F, 0.5F));

    public static final Supplier<EntityType<DreadedCharge>> DREADED_CHARGE = EntityTypeCompat.register(ENTITIES, "dreadedcharge",
        EntityType.Builder.<DreadedCharge>of(DreadedCharge::new, MobCategory.MISC).sized(1.0F, 1.0F));

    public static final Supplier<EntityType<GateShard>> GATE_SHARD = EntityTypeCompat.register(ENTITIES, "gateshard",
        EntityType.Builder.<GateShard>of(GateShard::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(6).updateInterval(2)
            .fireImmune().noSave());
}
