package com.shinoow.abyssalcraft.content.machine.transmutator;

import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.menu.MenuCompat;
import com.shinoow.abyssalcraft.platform.ModRegistrar;

/** Block, block entity, menu and recipes of the transmutator. */
public final class Transmutators {

    private Transmutators() {}

    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);
    public static final ModRegistrar<BlockEntityType<?>> BLOCK_ENTITIES = ModRegistrar.of(Registries.BLOCK_ENTITY_TYPE, ModInfo.MOD_ID);
    public static final ModRegistrar<MenuType<?>> MENUS = ModRegistrar.of(Registries.MENU, ModInfo.MOD_ID);

    public static final Supplier<Block> TRANSMUTATOR = BLOCKS.register("transmutator", () ->
        new TransmutatorBlock(BlockBehaviour.Properties.of().strength(2.5F, 12.0F).requiresCorrectToolForDrops()));

    public static final Supplier<BlockItem> TRANSMUTATOR_ITEM = ITEMS.register("transmutator", () ->
        new BlockItem(TRANSMUTATOR.get(), new Item.Properties()));

    public static final Supplier<BlockEntityType<TransmutatorBlockEntity>> TRANSMUTATOR_BE = BLOCK_ENTITIES.register("transmutator", () ->
        BlockEntityType.Builder.<TransmutatorBlockEntity>of(
            (pos, state) -> new TransmutatorBlockEntity(pos, state), TRANSMUTATOR.get()).build(null));

    public static final Supplier<MenuType<TransmutatorMenu>> TRANSMUTATOR_MENU = MENUS.register("transmutator", () ->
        MenuCompat.create(TransmutatorMenu::new));

}
