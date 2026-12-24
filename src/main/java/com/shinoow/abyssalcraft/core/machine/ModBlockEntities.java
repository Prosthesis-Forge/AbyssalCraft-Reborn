package com.shinoow.abyssalcraft.core.machine;

import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;

/** Block entity types of the shared bases. */
public final class ModBlockEntities {

    private ModBlockEntities() {}

    /** {@code minecraft:block_entity_type} registrar in the AbyssalCraft namespace. */
    public static final ModRegistrar<BlockEntityType<?>> BLOCK_ENTITIES =
        ModRegistrar.of(Registries.BLOCK_ENTITY_TYPE, ModInfo.MOD_ID);

    /** Example directional BE type over {@link DirectionalBlockEntity}. */
    public static final Supplier<BlockEntityType<DirectionalBlockEntity>> DIRECTIONAL = BLOCK_ENTITIES.register("directional", () ->
        BlockEntityType.Builder.<DirectionalBlockEntity>of(
            (pos, state) -> new DirectionalBlockEntity(ModBlockEntities.DIRECTIONAL.get(), pos, state)).build(null));

    /** Example single-slot inventory BE type over {@link InventoryBlockEntity}. */
    public static final Supplier<BlockEntityType<InventoryBlockEntity>> INVENTORY = BLOCK_ENTITIES.register("inventory", () ->
        BlockEntityType.Builder.<InventoryBlockEntity>of(
            (pos, state) -> new InventoryBlockEntity(ModBlockEntities.INVENTORY.get(), pos, state, 1)).build(null));
}
