package com.shinoow.abyssalcraft.content.machine;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.core.machine.Fuels;
import com.shinoow.abyssalcraft.core.machine.Machine;
import com.shinoow.abyssalcraft.core.recipe.ModRecipes;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.List;

/** The machines that work on one item at a time. */
public final class Machines {

    public static final ModRegistrar<Block> BLOCKS = ModRegistrar.of(Registries.BLOCK, ModInfo.MOD_ID);
    public static final ModRegistrar<Item> ITEMS = ModRegistrar.of(Registries.ITEM, ModInfo.MOD_ID);
    public static final ModRegistrar<BlockEntityType<?>> BLOCK_ENTITIES = ModRegistrar.of(Registries.BLOCK_ENTITY_TYPE, ModInfo.MOD_ID);
    public static final ModRegistrar<MenuType<?>> MENUS = ModRegistrar.of(Registries.MENU, ModInfo.MOD_ID);

    private static final TagKey<Item> ENGRAVINGS = TagKey.create(Registries.ITEM, ACRef.id("engravings"));

    /** Breaks an item down to the crystals of its elements. */
    public static final Machine CRYSTALLIZER = register(Machine.withFuel("crystallizer", ModRecipes.CRYSTALLIZATION, 2, ParticleTypes.FLAME,
        new Fuels()
            .item("dense_carbon_cluster", 12800)
            .item("methane", 10000)
            .item("minecraft:blaze_rod", 2400)
            .item("carbon_crystal_cluster", 1800)
            .item("carbon_cluster", 1600)
            .item("minecraft:blaze_powder", 1200)
            .item("dreaded_shard_of_abyssalnite", 1000)
            .item("crystal_carbon", 200)
            .item("dread_fragment", 100)));

    /** Turns a substance into its counterpart. */
    public static final Machine TRANSMUTATOR = register(Machine.withFuel("transmutator", ModRecipes.TRANSMUTATION, 1, ParticleTypes.GLOW,
        new Fuels()
            .item("chunk_of_coralium", 16200)
            .item("transmutation_gem", 10000)
            .item("methane", 10000)
            .item("minecraft:blaze_rod", 2400)
            .item("coralium_pearl", 2000)
            .item("coralium_gem_cluster_9", 1800)
            .item("coralium_gem_cluster_8", 1600)
            .item("coralium_gem_cluster_7", 1400)
            .item("coralium_gem_cluster_6", 1200)
            .item("minecraft:blaze_powder", 1200)
            .item("coralium_gem_cluster_5", 1000)
            .item("coralium_gem_cluster_4", 800)
            .item("coralium_gem_cluster_3", 600)
            .item("coralium_gem_cluster_2", 400)
            .item("coralium_gem", 200)
            .item("coralium_brick", 200)
            .item("coralium_plagued_flesh", 100)
            .item("abyssal_ghoul_flesh", 100)
            .fluid("liquid_coralium", 20)));

    /** Stamps coins. */
    public static final Machine ENGRAVER = register(Machine.withTool("engraver", ModRecipes.ENGRAVING, 1,
        stack -> stack.is(ENGRAVINGS)));

    public static final List<Machine> ALL = List.of(CRYSTALLIZER, TRANSMUTATOR, ENGRAVER);

    private Machines() {}

    private static Machine register(Machine machine) {
        return machine.register(BLOCKS, ITEMS, BLOCK_ENTITIES, MENUS);
    }
}
