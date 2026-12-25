package com.shinoow.abyssalcraft.content.creature.block;

import com.shinoow.abyssalcraft.content.creature.ghoul.GhoulEntities;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.block.BlockEntityCompat;
import com.shinoow.abyssalcraft.platform.block.BlockFactory;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Supplier;

/** The tombstones, each raising the ghouls of the stone it is made of. */
public final class TombstoneBlocks {

    private TombstoneBlocks() {}

    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);
    public static final ModRegistrar<BlockEntityType<?>> BLOCK_ENTITIES =
        ModRegistrar.of(Registries.BLOCK_ENTITY_TYPE, ModInfo.MOD_ID);

    public static final Supplier<Block> STONE = tombstone("tombstone_stone", () -> GhoulEntities.GHOUL.get());
    public static final Supplier<Block> ABYSSAL_STONE = tombstone("tombstone_abyssal_stone", () -> GhoulEntities.DEPTHS_GHOUL.get());
    public static final Supplier<Block> CORALIUM_STONE = tombstone("tombstone_coralium_stone", () -> GhoulEntities.DEPTHS_GHOUL.get());
    public static final Supplier<Block> DARKSTONE = tombstone("tombstone_darkstone", () -> GhoulEntities.SHADOW_GHOUL.get());
    public static final Supplier<Block> DREADSTONE = tombstone("tombstone_dreadstone", () -> GhoulEntities.DREADED_GHOUL.get());
    public static final Supplier<Block> ELYSIAN_STONE = tombstone("tombstone_elysian_stone", () -> GhoulEntities.DREADED_GHOUL.get());
    public static final Supplier<Block> ETHAXIUM = tombstone("tombstone_ethaxium", () -> GhoulEntities.OMOTHOL_GHOUL.get());
    public static final Supplier<Block> MONOLITH_STONE = tombstone("tombstone_monolith_stone", () -> GhoulEntities.GHOUL.get());
    public static final Supplier<Block> OMOTHOL_STONE = tombstone("tombstone_omothol_stone", () -> GhoulEntities.OMOTHOL_GHOUL.get());

    public static final Supplier<BlockEntityType<TombstoneBlockEntity>> BLOCK_ENTITY =
        BlockEntityCompat.register(BLOCK_ENTITIES, "tombstone",
            TombstoneBlockEntity::new, BLOCKS.entries());

    private static Supplier<Block> tombstone(String id, Supplier<EntityType<? extends Mob>> ghoul) {
        Supplier<Block> block = BLOCKS.register(id, () -> new TombstoneBlock(BlockFactory.properties().mapColor(MapColor.STONE)
            .strength(2.5F, 20.0F).requiresCorrectToolForDrops().sound(SoundType.STONE).noOcclusion(), ghoul));
        ITEMS.register(id, () -> new BlockItem(block.get(), ItemCompat.properties()));
        return block;
    }
}
