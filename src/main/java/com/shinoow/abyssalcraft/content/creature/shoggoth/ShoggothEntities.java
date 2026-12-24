package com.shinoow.abyssalcraft.content.creature.shoggoth;

import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.creature.EntityAttributeCompat;
import com.shinoow.abyssalcraft.platform.creature.SpawnPlacementCompat;
import com.shinoow.abyssalcraft.platform.item.SpawnEggCompat;

/** The shoggoths, their attributes, spawn rules and spawn eggs. */
public final class ShoggothEntities {

    public static final ModRegistrar<EntityType<?>> ENTITIES = ModRegistrar.of(Registries.ENTITY_TYPE, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);

    public static final Supplier<EntityType<Shoggoth>> LESSER_SHOGGOTH = register(ShoggothSize.LESSER);
    public static final Supplier<EntityType<Shoggoth>> SHOGGOTH = register(ShoggothSize.NORMAL);
    public static final Supplier<EntityType<Shoggoth>> GREATER_SHOGGOTH = register(ShoggothSize.GREATER);

    private ShoggothEntities() {}

    private static Supplier<EntityType<Shoggoth>> register(ShoggothSize size) {
        Supplier<EntityType<Shoggoth>> type = ENTITIES.register(size.id, () -> EntityType.Builder
            .<Shoggoth>of((self, level) -> new Shoggoth(self, level, size), MobCategory.MONSTER)
            .sized(size.width, size.height).build(size.id));
        ITEMS.register(size.id + "_spawn_egg", () -> SpawnEggCompat.create(type, 0x133133, 0x342122));
        EntityAttributeCompat.register(type, () -> Shoggoth.createAttributes(size));
        SpawnPlacementCompat.registerGroundMonster(type);
        return type;
    }
}
