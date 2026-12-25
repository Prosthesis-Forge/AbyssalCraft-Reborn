package com.shinoow.abyssalcraft.content.machine.statetransformer;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.block.BlockEntityCompat;
import com.shinoow.abyssalcraft.platform.block.BlockFactory;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import com.shinoow.abyssalcraft.platform.menu.MenuCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Supplier;

public final class StateTransformers {

    private StateTransformers() {}

    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);
    public static final ModRegistrar<BlockEntityType<?>> BLOCK_ENTITIES =
        ModRegistrar.of(Registries.BLOCK_ENTITY_TYPE, ModInfo.MOD_ID);
    public static final ModRegistrar<MenuType<?>> MENUS = ModRegistrar.of(Registries.MENU, ModInfo.MOD_ID);

    public static final Supplier<Block> STATE_TRANSFORMER = BLOCKS.register("state_transformer", () ->
        new StateTransformerBlock(BlockFactory.properties().mapColor(MapColor.STONE).strength(6.0F, 12.0F).requiresCorrectToolForDrops()
            .sound(SoundType.STONE).noOcclusion()));
    public static final Supplier<BlockItem> STATE_TRANSFORMER_ITEM = ITEMS.register("state_transformer", () ->
        new BlockItem(STATE_TRANSFORMER.get(), ItemCompat.properties()));
    public static final Supplier<BlockEntityType<StateTransformerBlockEntity>> STATE_TRANSFORMER_BE =
        BlockEntityCompat.register(BLOCK_ENTITIES, "state_transformer",
            StateTransformerBlockEntity::new, STATE_TRANSFORMER);
    public static final Supplier<MenuType<StateTransformerMenu>> STATE_TRANSFORMER_MENU =
        MENUS.register("state_transformer", () -> MenuCompat.create(StateTransformerMenu::new));
}
