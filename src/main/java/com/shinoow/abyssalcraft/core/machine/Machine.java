package com.shinoow.abyssalcraft.core.machine;

import com.shinoow.abyssalcraft.core.menu.MachineMenu;
import com.shinoow.abyssalcraft.core.recipe.MachineRecipe;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.block.BlockEntityCompat;
import com.shinoow.abyssalcraft.platform.item.ItemCompat;
import com.shinoow.abyssalcraft.platform.menu.MenuCompat;
import com.shinoow.abyssalcraft.platform.recipe.RecipeKind;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import javax.annotation.Nullable;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * A machine that turns one item at a time into one or two others. What lies in its second slot helps with the work: fuel
 * that burns, or a tool that wears off.
 */
public final class Machine {

    private final String id;
    private final RecipeKind<MachineRecipe> recipes;
    private final int results;
    private final Fuels fuels;
    private final Predicate<ItemStack> helper;
    @Nullable
    private final ParticleOptions spark;
    private Supplier<MachineBlock> block;
    private Supplier<BlockEntityType<MachineBlockEntity>> blockEntity;
    private Supplier<MenuType<MachineMenu>> menu;

    private Machine(String id, RecipeKind<MachineRecipe> recipes, int results, Fuels fuels, Predicate<ItemStack> helper,
                    @Nullable ParticleOptions spark) {
        this.id = id;
        this.recipes = recipes;
        this.results = results;
        this.fuels = fuels;
        this.helper = helper;
        this.spark = spark;
    }

    /** @param spark what comes out of the front of the machine while it works, besides smoke */
    public static Machine withFuel(String id, RecipeKind<MachineRecipe> recipes, int results, ParticleOptions spark, Fuels fuels) {
        return new Machine(id, recipes, results, fuels, fuels::isFuel, spark);
    }

    public static Machine withTool(String id, RecipeKind<MachineRecipe> recipes, int results, Predicate<ItemStack> tool) {
        return new Machine(id, recipes, results, null, tool, null);
    }

    /** Registers the block, its item, its block entity and its menu, all under the id of the machine. */
    public Machine register(ModRegistrar<Block> blocks, ModRegistrar<Item> items,
                            ModRegistrar<BlockEntityType<?>> blockEntities, ModRegistrar<MenuType<?>> menus) {
        block = blocks.register(id, () -> new MachineBlock(this));
        items.register(id, () -> new BlockItem(block.get(), ItemCompat.properties()));
        blockEntity = BlockEntityCompat.register(blockEntities, id,
            (pos, state) -> new MachineBlockEntity(this, pos, state), block);
        menu = menus.register(id, () -> MenuCompat.create((window, inventory, data) -> new MachineMenu(this, window, inventory)));
        return this;
    }

    public String id() {
        return id;
    }

    public Component title() {
        return Component.translatable("container.abyssalcraft." + id);
    }

    public RecipeKind<MachineRecipe> recipes() {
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

    /** What comes out of the machine while it works, or {@code null} for nothing. */
    @Nullable
    public ParticleOptions spark() {
        return spark;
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
