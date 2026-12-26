package com.shinoow.abyssalcraft.content.creature.misc;

import com.shinoow.abyssalcraft.content.creature.boss.ChagarothTentacle;
import com.shinoow.abyssalcraft.content.creature.boss.PlagueFog;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.entity.EntityTypeCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

import java.util.function.Supplier;

/** The entities that are not creatures: portals, bombs, trackers and effects. */
public final class MiscEntities {

    private MiscEntities() {}

    /** {@code minecraft:entity_type} registrar in the AbyssalCraft namespace. */
    public static final ModRegistrar<EntityType<?>> ENTITIES =
        ModRegistrar.of(Registries.ENTITY_TYPE, ModInfo.MOD_ID);

    public static final Supplier<EntityType<BlackHole>> BLACK_HOLE = EntityTypeCompat.register(ENTITIES, "blackhole",
        EntityType.Builder.<BlackHole>of(BlackHole::new, MobCategory.MISC).sized(2.0F, 2.0F));

    public static final Supplier<EntityType<Omen>> OMEN = EntityTypeCompat.register(ENTITIES, "omen",
        EntityType.Builder.<Omen>of(Omen::new, MobCategory.MISC).sized(2.0F, 0.5F).fireImmune().noSave());

    public static final Supplier<EntityType<DarknessWave>> DARKNESS_WAVE = EntityTypeCompat.register(ENTITIES, "darkness_wave",
        EntityType.Builder.<DarknessWave>of(DarknessWave::new, MobCategory.MISC).sized(2.0F, 2.0F).fireImmune().noSave());

    public static final Supplier<EntityType<ShadowClaws>> SHADOW_CLAWS = EntityTypeCompat.register(ENTITIES, "shadow_claws",
        EntityType.Builder.<ShadowClaws>of(ShadowClaws::new, MobCategory.MISC).sized(2.0F, 2.5F).fireImmune().noSave());

    public static final Supplier<EntityType<CoralGrowth>> CORAL_GROWTH = EntityTypeCompat.register(ENTITIES, "coral_growth",
        EntityType.Builder.<CoralGrowth>of(CoralGrowth::new, MobCategory.MISC).sized(CoralGrowth.RADIUS * 2.0F, 2.5F).fireImmune().noSave());

    public static final Supplier<EntityType<LifeLink>> LIFE_LINK = EntityTypeCompat.register(ENTITIES, "life_link",
        EntityType.Builder.<LifeLink>of(LifeLink::new, MobCategory.MISC).sized(1.0F, 1.0F).fireImmune().noSave());

    public static final Supplier<EntityType<Quake>> QUAKE = EntityTypeCompat.register(ENTITIES, "quake",
        EntityType.Builder.<Quake>of(Quake::new, MobCategory.MISC).sized(Quake.RADIUS * 2.0F, 1.0F).fireImmune().noSave());

    public static final Supplier<EntityType<ChagarothTentacle>> CHAGAROTH_TENTACLE = EntityTypeCompat.register(ENTITIES, "chagaroth_tentacle",
        EntityType.Builder.<ChagarothTentacle>of(ChagarothTentacle::new, MobCategory.MISC).sized(2.4F, 1.1F).fireImmune().noSave());

    public static final Supplier<EntityType<PlagueFog>> PLAGUE_FOG = EntityTypeCompat.register(ENTITIES, "plague_fog",
        EntityType.Builder.<PlagueFog>of(PlagueFog::new, MobCategory.MISC).sized(2.0F, 1.0F).fireImmune().noSave());

    public static final Supplier<EntityType<Implosion>> IMPLOSION = EntityTypeCompat.register(ENTITIES, "implosion",
        EntityType.Builder.<Implosion>of(Implosion::new, MobCategory.MISC).sized(2.0F, 2.0F));

    public static final Supplier<EntityType<PrimedODB>> PRIMED_ODB = EntityTypeCompat.register(ENTITIES, "primedodb",
        EntityType.Builder.<PrimedODB>of((t, l) -> new PrimedODB(t, l, false), MobCategory.MISC).sized(0.98F, 0.98F));

    public static final Supplier<EntityType<PrimedODB>> PRIMED_ODB_CORE = EntityTypeCompat.register(ENTITIES, "primedodbcore",
        EntityType.Builder.<PrimedODB>of((t, l) -> new PrimedODB(t, l, true), MobCategory.MISC).sized(0.98F, 0.98F));

    public static final Supplier<EntityType<CompassTentacle>> COMPASS_TENTACLE = EntityTypeCompat.register(ENTITIES, "compasstentacle",
        EntityType.Builder.<CompassTentacle>of(CompassTentacle::new, MobCategory.MISC).sized(0.5F, 0.5F));

    public static final Supplier<EntityType<PSDLTracker>> POWERSTONE_TRACKER = EntityTypeCompat.register(ENTITIES, "powerstonetracker",
        EntityType.Builder.<PSDLTracker>of(PSDLTracker::new, MobCategory.MISC).sized(0.25F, 0.25F));

    public static final Supplier<EntityType<DimensionPortal>> PORTAL = EntityTypeCompat.register(ENTITIES, "portal",
        EntityType.Builder.<DimensionPortal>of((t, l) -> new DimensionPortal(t, l, false), MobCategory.MISC).sized(1.0F, 2.0F));

    public static final Supplier<EntityType<DimensionPortal>> SINGLE_PORTAL = EntityTypeCompat.register(ENTITIES, "singleportal",
        EntityType.Builder.<DimensionPortal>of((t, l) -> new DimensionPortal(t, l, true), MobCategory.MISC).sized(1.0F, 2.0F));

    public static final Supplier<EntityType<SpiritItem>> SPIRIT_ITEM = EntityTypeCompat.register(ENTITIES, "spirititem",
        EntityType.Builder.<SpiritItem>of(SpiritItem::new, MobCategory.MISC).sized(0.25F, 0.25F));

    public static final Supplier<EntityType<GatekeeperEssence>> GATEKEEPER_ESSENCE = EntityTypeCompat.register(ENTITIES, "gatekeeperessence",
        EntityType.Builder.<GatekeeperEssence>of(GatekeeperEssence::new, MobCategory.MISC).sized(0.25F, 0.25F));
}
