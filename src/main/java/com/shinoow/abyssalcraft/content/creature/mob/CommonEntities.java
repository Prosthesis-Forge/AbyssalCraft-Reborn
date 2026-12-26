package com.shinoow.abyssalcraft.content.creature.mob;

import com.shinoow.abyssalcraft.content.creature.base.ACMob;
import com.shinoow.abyssalcraft.content.fluid.ModFluids;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.creature.EntityAttributeCompat;
import com.shinoow.abyssalcraft.platform.creature.SpawnPlacementCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityTypeCompat;
import com.shinoow.abyssalcraft.platform.item.SpawnEggCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

/** The common creatures of the wasteland, of the dread and of the shadow, and the golems. */
public final class CommonEntities {

    private static final int DREAD_RED = 0xE60000;
    private static final int DARK_RED = 0xCC0000;

    public static final ModRegistrar<EntityType<?>> ENTITIES =
        ModRegistrar.of(Registries.ENTITY_TYPE, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    public static final Supplier<EntityType<AbyssalZombie>> ABYSSAL_ZOMBIE = monster("abyssalzombie",
        EntityTypeCompat.monster(AbyssalZombie::new, 0.6F, 1.8F),
        AbyssalZombie::createAttributes);
    public static final Supplier<EntityType<CoraliumSquid>> CORALIUM_SQUID = register("coraliumsquid",
        EntityType.Builder.of(CoraliumSquid::new, MobCategory.WATER_CREATURE).sized(1.1F, 0.9F),
        Squid::createAttributes);
    public static final Supplier<EntityType<Dreadling>> DREADLING = monster("dreadling",
        EntityTypeCompat.monster(Dreadling::new, 0.8F, 1.5F).fireImmune(),
        () -> ACMob.createAttributes(30.0D, 6.0D, 0.25D));
    public static final Supplier<EntityType<DreadSpawn>> DREAD_SPAWN =
        dreadSpawn("dreadspawn", DreadSpawn.Size.SMALL, 0.6F);
    public static final Supplier<EntityType<DreadSpawn>> GREATER_DREAD_SPAWN =
        dreadSpawn("greaterdreadspawn", DreadSpawn.Size.GREATER, 1.2F);
    public static final Supplier<EntityType<DreadSpawn>> LESSER_DREADBEAST =
        dreadSpawn("lesserdreadbeast", DreadSpawn.Size.LESSER_BEAST, 1.8F);
    public static final Supplier<EntityType<ShadowMob>> SHADOW_CREATURE =
        shadow("shadowcreature", ShadowCreature::new, 0.5F, 1.0F, ShadowCreature::createAttributes);
    public static final Supplier<EntityType<ShadowMob>> SHADOW_MONSTER =
        shadow("shadowmonster", ShadowMonster::new, 0.6F, 1.8F, ShadowMonster::createAttributes);
    public static final Supplier<EntityType<ShadowMob>> SHADOW_BEAST =
        shadow("shadowbeast", ShadowBeast::new, 1.0F, 2.8F, ShadowBeast::createAttributes);
    public static final Supplier<EntityType<Golem>> ABYSSALNITE_GOLEM = monster("abyssalnite_golem",
        EntityTypeCompat.monster(Golem::new, 0.9F, 1.9F),
        () -> ACMob.createAttributes(20.0D, 4.0D, 0.25D));
    public static final Supplier<EntityType<Golem.Dreaded>> DREADED_ABYSSALNITE_GOLEM = monster("dreaded_abyssalnite_golem",
        EntityTypeCompat.monster(Golem.Dreaded::new, 0.9F, 1.9F).fireImmune(),
        () -> ACMob.createAttributes(20.0D, 4.0D, 0.25D));

    static {
        egg("abyssalzombie", ABYSSAL_ZOMBIE, 0x36A880, 0x052824);
        egg("coraliumsquid", CORALIUM_SQUID, 0x014E43, 0x148F7E);
        egg("dreadling", DREADLING, DREAD_RED, DARK_RED);
        egg("dreadspawn", DREAD_SPAWN, DREAD_RED, DARK_RED);
        egg("greaterdreadspawn", GREATER_DREAD_SPAWN, DREAD_RED, DARK_RED);
        egg("lesserdreadbeast", LESSER_DREADBEAST, DREAD_RED, DARK_RED);
        egg("shadowcreature", SHADOW_CREATURE, 0x000000, 0xFFFFFF);
        egg("shadowmonster", SHADOW_MONSTER, 0x000000, 0xFFFFFF);
        egg("shadowbeast", SHADOW_BEAST, 0x000000, 0xFFFFFF);
        egg("abyssalnite_golem", ABYSSALNITE_GOLEM, 0x8A00E6, 0x6100A1);
        egg("dreaded_abyssalnite_golem", DREADED_ABYSSALNITE_GOLEM, DREAD_RED, DARK_RED);
        SpawnPlacementCompat.registerSwimmer(CORALIUM_SQUID, "abyssalcraft_in_coralium",
            fluid -> fluid.is(FluidTags.WATER) || ModFluids.CORALIUM.is(fluid.getType()));
    }

    private CommonEntities() {}

    private static Supplier<EntityType<DreadSpawn>> dreadSpawn(String id, DreadSpawn.Size size, float width) {
        return monster(id, EntityTypeCompat.<DreadSpawn>monster((type, level) -> new DreadSpawn(type, level, size), width, width)
            .fireImmune(), size::attributes);
    }

    private static Supplier<EntityType<ShadowMob>> shadow(String id, EntityType.EntityFactory<ShadowMob> factory, float width, float height,
                                                          Supplier<AttributeSupplier.Builder> attributes) {
        return monster(id, EntityTypeCompat.monster(factory, width, height).fireImmune(), attributes);
    }

    private static <T extends Monster> Supplier<EntityType<T>> monster(String id, EntityType.Builder<T> builder,
                                                                       Supplier<AttributeSupplier.Builder> attributes) {
        Supplier<EntityType<T>> type = register(id, builder, attributes);
        SpawnPlacementCompat.registerGroundMonster(type);
        return type;
    }

    private static <T extends Mob> Supplier<EntityType<T>> register(String id, EntityType.Builder<T> builder,
                                                                    Supplier<AttributeSupplier.Builder> attributes) {
        Supplier<EntityType<T>> type = EntityTypeCompat.register(ENTITIES, id, builder);
        EntityAttributeCompat.register(type, attributes);
        return type;
    }

    private static void egg(String id, Supplier<? extends EntityType<? extends Mob>> type, int background, int spots) {
        ITEMS.register(id + "_spawn_egg", () -> SpawnEggCompat.create(type, background, spots));
    }
}
