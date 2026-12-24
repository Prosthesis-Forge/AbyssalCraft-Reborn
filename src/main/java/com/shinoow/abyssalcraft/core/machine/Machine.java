package com.shinoow.abyssalcraft.core.machine;

import java.util.function.Predicate;
import java.util.function.Supplier;

import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import com.shinoow.abyssalcraft.core.menu.MachineMenu;
import com.shinoow.abyssalcraft.core.recipe.MachineRecipe;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.menu.MenuCompat;

/**
 * A machine that turns one item at a time into one or two others. What lies in its second slot helps with the work: fuel
 * that burns, or a tool that wears off.
 */
public final class Machine {

    private final String id;
    private final MachineRecipe.Kind recipes;
    private final int results;
    private final Fuels fuels;
    private final Predicate<ItemStack> helper;
    private Supplier<MachineBlock> block;
    private Supplier<BlockEntityType<MachineBlockEntity>> blockEntity;
    private Supplier<MenuType<MachineMenu>> menu;

    private Machine(String id, MachineRecipe.Kind recipes, int results, Fuels fuels, Predicate<ItemStack> helper) {
        this.id = id;
        this.recipes = recipes;
        this.results = results;
        this.fuels = fuels;
        this.helper = helper;
    }

    public static Machine withFuel(String id, MachineRecipe.Kind recipes, int results, Fuels fuels) {
        return new Machine(id, recipes, results, fuels, fuels::isFuel);
    }

    public static Machine withTool(String id, MachineRecipe.Kind recipes, int results, Predicate<ItemStack> tool) {
        return new Machine(id, recipes, results, null, tool);
    }

    /** Registers the block, its item, its block entity and its menu, all under the id of the machine. */
    public Machine register(ModRegistrar<Block> blocks, ModRegistrar<Item> items,
                            ModRegistrar<BlockEntityType<?>> blockEntities, ModRegistrar<MenuType<?>> menus) {
        block = blocks.register(id, () -> new MachineBlock(this));
        items.register(id, () -> new BlockItem(block.get(), new Item.Properties()));
        blockEntity = blockEntities.register(id, () -> BlockEntityType.Builder.of(
            (pos, state) -> new MachineBlockEntity(this, pos, state), block.get()).build(null));
        menu = menus.register(id, () -> MenuCompat.create((window, inventory, data) -> new MachineMenu(this, window, inventory)));
        return this;
    }

    public String id() {
        return id;
    }

    public Component title() {
        return Component.translatable("container.abyssalcraft." + id);
    }

    public MachineRecipe.Kind recipes() {
        return recipes;
    }

    /** How many different items the machine can make at once. */
    public int results() {
        return results;
    }

    /** What the machine burns, or {@code null} if it works with a tool. */
    public Fuels fuels() {
        return fuels;
    }

    /** Whether the stack belongs in the second slot. */
    public boolean isHelper(ItemStack stack) {
        return helper.test(stack);
    }

    public MachineBlock block() {
        return block.get();
    }

    public BlockEntityType<MachineBlockEntity> blockEntity() {
        return blockEntity.get();
    }

    public Supplier<MenuType<MachineMenu>> menu() {
        return menu;
    }
}
