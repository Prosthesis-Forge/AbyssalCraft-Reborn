package com.shinoow.abyssalcraft.content.creature.demon;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.creature.EntityAttributeCompat;
import com.shinoow.abyssalcraft.platform.creature.SpawnPlacementCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityTypeCompat;
import com.shinoow.abyssalcraft.platform.item.SpawnEggCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/** The demon and evil animals, their attributes and spawn eggs. */
public final class DemonEntities {

    private DemonEntities() {}

    /** {@code minecraft:entity_type} registrar in the AbyssalCraft namespace. */
    public static final ModRegistrar<EntityType<?>> ENTITIES =
        ModRegistrar.of(Registries.ENTITY_TYPE, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    private static final Map<AnimalKind, Supplier<EntityType<DemonAnimal>>> DEMON_TYPES = new EnumMap<>(AnimalKind.class);
    private static final Map<AnimalKind, Supplier<EntityType<EvilAnimal>>> EVIL_TYPES = new EnumMap<>(AnimalKind.class);

    public static final Supplier<EntityType<DemonAnimal>> DEMON_CHICKEN = demon(AnimalKind.CHICKEN);
    public static final Supplier<EntityType<DemonAnimal>> DEMON_COW = demon(AnimalKind.COW);
    public static final Supplier<EntityType<DemonAnimal>> DEMON_PIG = demon(AnimalKind.PIG);
    public static final Supplier<EntityType<DemonAnimal>> DEMON_SHEEP = demon(AnimalKind.SHEEP);

    public static final Supplier<EntityType<EvilAnimal>> EVIL_CHICKEN = evil(AnimalKind.CHICKEN);
    public static final Supplier<EntityType<EvilAnimal>> EVIL_COW = evil(AnimalKind.COW);
    public static final Supplier<EntityType<EvilAnimal>> EVIL_PIG = evil(AnimalKind.PIG);
    public static final Supplier<EntityType<EvilAnimal>> EVIL_SHEEP = evil(AnimalKind.SHEEP);

    public static final Supplier<Item> DEMON_CHICKEN_SPAWN_EGG = egg("demon_chicken", DEMON_CHICKEN, 0xA1A1A1, 0xFF0000);
    public static final Supplier<Item> DEMON_COW_SPAWN_EGG = egg("demon_cow", DEMON_COW, 0x443626, 0xA1A1A1);
    public static final Supplier<Item> DEMON_PIG_SPAWN_EGG = egg("demon_pig", DEMON_PIG, 0xF0A5A2, 0xDB635F);
    public static final Supplier<Item> DEMON_SHEEP_SPAWN_EGG = egg("demon_sheep", DEMON_SHEEP, 0xE7E7E7, 0xFFB5B5);
    public static final Supplier<Item> EVIL_CHICKEN_SPAWN_EGG = egg("evil_chicken", EVIL_CHICKEN, 0xA1A1A1, 0xFF0000);
    public static final Supplier<Item> EVIL_COW_SPAWN_EGG = egg("evil_cow", EVIL_COW, 0x443626, 0xA1A1A1);
    public static final Supplier<Item> EVIL_PIG_SPAWN_EGG = egg("evil_pig", EVIL_PIG, 0xF0A5A2, 0xDB635F);
    public static final Supplier<Item> EVIL_SHEEP_SPAWN_EGG = egg("evil_sheep", EVIL_SHEEP, 0xE7E7E7, 0xFFB5B5);

    private static Supplier<EntityType<DemonAnimal>> demon(AnimalKind kind) {
        String name = "demon_" + kind.id();
        Supplier<EntityType<DemonAnimal>> type = EntityTypeCompat.register(ENTITIES, name,
            EntityTypeCompat.<DemonAnimal>monster((self, level) -> demon(self, level, kind), kind.width(), kind.height()).fireImmune());
        DEMON_TYPES.put(kind, type);
        EntityAttributeCompat.register(type, () -> DemonAnimal.createAttributes(kind.health()));
        SpawnPlacementCompat.registerGroundMonster(type);
        return type;
    }

    private static DemonAnimal demon(EntityType<? extends Monster> type, Level level, AnimalKind kind) {
        return switch (kind) {
            case CHICKEN -> new DemonChicken(type, level);
            case COW -> new DemonCow(type, level);
            case PIG -> new DemonPig(type, level);
            case SHEEP -> new DemonSheep(type, level);
        };
    }

    private static Supplier<EntityType<EvilAnimal>> evil(AnimalKind kind) {
        String name = "evil_" + kind.id();
        Supplier<EntityType<EvilAnimal>> type = EntityTypeCompat.register(ENTITIES, name,
            EntityTypeCompat.<EvilAnimal>monster((self, level) -> new EvilAnimal(self, level, kind), kind.width(), kind.height()).fireImmune());
        EVIL_TYPES.put(kind, type);
        EntityAttributeCompat.register(type, () -> DemonAnimal.createAttributes(kind.health()));
        SpawnPlacementCompat.registerGroundMonster(type);
        return type;
    }

    private static Supplier<Item> egg(String id, Supplier<? extends EntityType<? extends Mob>> type,
                                      int background, int highlight) {
        return ITEMS.register(id + "_spawn_egg", () -> SpawnEggCompat.create(type, background, highlight));
    }

    public static Supplier<EntityType<DemonAnimal>> demonType(AnimalKind kind) {
        return DEMON_TYPES.get(kind);
    }

    public static Supplier<EntityType<EvilAnimal>> evilType(AnimalKind kind) {
        return EVIL_TYPES.get(kind);
    }
}
