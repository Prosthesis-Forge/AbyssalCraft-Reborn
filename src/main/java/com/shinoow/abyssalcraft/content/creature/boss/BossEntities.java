package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.creature.EntityAttributeCompat;
import com.shinoow.abyssalcraft.platform.creature.SpawnPlacementCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityTypeCompat;
import com.shinoow.abyssalcraft.platform.item.SpawnEggCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

/** The bosses and elites with their attributes and spawn eggs. */
public final class BossEntities {

    private BossEntities() {}

    public static final ModRegistrar<EntityType<?>> ENTITIES =
        ModRegistrar.of(Registries.ENTITY_TYPE, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    // The four bosses with a health bar
    public static final Supplier<EntityType<BossMob>> CHAGAROTH = boss(BossKind.CHAGAROTH, ChagarothBoss::new);
    public static final Supplier<EntityType<BossMob>> JZAHAR = boss(BossKind.JZAHAR, JzaharBoss::new);
    public static final Supplier<EntityType<BossMob>> SACTHOTH = boss(BossKind.SACTHOTH, SacthothBoss::new);
    public static final Supplier<EntityType<BossMob>> DRAGON_BOSS = boss(BossKind.DRAGON_BOSS, DragonBoss::new);

    /** What Sacthoth splits into. It lives only as long as he fights, so it has no egg and is never saved. */
    public static final Supplier<EntityType<SacthothImage>> SACTHOTH_IMAGE = EntityTypeCompat.register(ENTITIES, "shadowboss_image",
        EntityType.Builder.<SacthothImage>of(SacthothImage::new, MobCategory.MISC)
            .sized(BossKind.SACTHOTH.width(), BossKind.SACTHOTH.height()).fireImmune().noSave());

    // The elites, who have none
    public static final Supplier<EntityType<EliteMob>> DREADGUARD = elite(EliteKind.DREADGUARD, DreadguardMob::new);
    public static final Supplier<EntityType<EliteMob>> SKELETON_GOLIATH = elite(EliteKind.SKELETON_GOLIATH, SkeletonGoliathMob::new);
    public static final Supplier<EntityType<EliteMob>> REMNANT = elite(EliteKind.REMNANT, RemnantMob::new);
    public static final Supplier<EntityType<EliteMob>> SHUB_OFFSPRING = elite(EliteKind.SHUB_OFFSPRING, DarkOffspringMob::new);
    public static final Supplier<EntityType<EliteMob>> GATEKEEPER_MINION = elite(EliteKind.GATEKEEPER_MINION, GatekeeperMinionMob::new);
    public static final Supplier<EntityType<EliteMob>> CHAGAROTH_FIST = elite(EliteKind.CHAGAROTH_FIST, ChagarothFistMob::new);
    public static final Supplier<EntityType<EliteMob>> CHAGAROTH_SPAWN = elite(EliteKind.CHAGAROTH_SPAWN, ChagarothSpawnMob::new);
    public static final Supplier<EntityType<EliteMob>> DRAGON_MINION = elite(EliteKind.DRAGON_MINION, DragonMinion::new);

    static {
        EntityAttributeCompat.register(SACTHOTH_IMAGE, SacthothImage::createAttributes);
    }

    private static Supplier<EntityType<BossMob>> boss(BossKind kind, EntityType.EntityFactory<BossMob> factory) {
        Supplier<EntityType<BossMob>> type = EntityTypeCompat.register(ENTITIES, kind.id(),
            EntityType.Builder.of(factory, MobCategory.MONSTER).sized(kind.width(), kind.height()).fireImmune());
        EntityAttributeCompat.register(type, () -> BossMob.createAttributes(kind));
        egg(kind.id(), kind.eggPrimary(), kind.eggSecondary(), type);
        return type;
    }

    private static Supplier<EntityType<EliteMob>> elite(EliteKind kind, EntityType.EntityFactory<EliteMob> factory) {
        EntityType.Builder<EliteMob> builder = EntityTypeCompat.monster(factory, kind.width(), kind.height());
        if (kind.fireImmune()) builder.fireImmune();
        Supplier<EntityType<EliteMob>> type = EntityTypeCompat.register(ENTITIES, kind.id(), builder);
        EntityAttributeCompat.register(type, () -> EliteMob.createAttributes(kind));
        SpawnPlacementCompat.registerGroundMonster(type);
        egg(kind.id(), kind.eggPrimary(), kind.eggSecondary(), type);
        return type;
    }

    private static void egg(String id, int background, int highlight,
                            Supplier<? extends EntityType<? extends Mob>> type) {
        ITEMS.register(id + "_spawn_egg", () -> SpawnEggCompat.create(type, background, highlight));
    }
}
