package com.shinoow.abyssalcraft.content.building.data;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import com.shinoow.abyssalcraft.content.building.SummoningStatueBlock;
import com.shinoow.abyssalcraft.core.datagen.BlockModels;
import com.shinoow.abyssalcraft.platform.datagen.Datagen;

/** The models of the building blocks. */
public final class BuildingModels {

    private BuildingModels() {}

    public static void generate(Datagen.Sink sink) {
        BlockModels models = new BlockModels(sink);
        // Darkstone
        models.cube(BaseBlocks.DARKSTONE.get(), "darkstone");
        models.cube(BaseBlocks.DARKSTONE_COBBLESTONE.get(), "darkstone_cobblestone");
        models.cube(BaseBlocks.DARKSTONE_BRICK.get(), "darkstone_brick");
        models.cube(BaseBlocks.CHISELED_DARKSTONE_BRICK.get(), "chiseled_darkstone_brick");
        models.cube(BaseBlocks.CRACKED_DARKSTONE_BRICK.get(), "cracked_darkstone_brick");
        models.column(BaseBlocks.GLOWING_DARKSTONE_BRICKS.get(), "glowing_darkstone_bricks", "darkstone_brick");
        models.slab(BaseBlocks.DARKSTONE_SLAB.get(),
            "darkstone_slab_side", "darkstone_slab", "darkstone_slab");
        models.slab(BaseBlocks.DARKSTONE_BRICK_SLAB.get(), "darkstone_brick");
        models.slab(BaseBlocks.DARKSTONE_COBBLESTONE_SLAB.get(), "darkstone_cobblestone");
        models.stairs(BaseBlocks.DARKSTONE_BRICK_STAIRS.get(), "darkstone_brick");
        models.stairs(BaseBlocks.DARKSTONE_COBBLESTONE_STAIRS.get(), "darkstone_cobblestone");
        models.wall(BaseBlocks.DARKSTONE_COBBLESTONE_WALL.get(), "darkstone_cobblestone");
        models.fence(BaseBlocks.DARKSTONE_BRICK_FENCE.get(), "darkstone_brick");

        // Abyssal stone
        models.cube(BaseBlocks.ABYSSAL_STONE.get(), "abyssal_stone");
        models.cube(BaseBlocks.ABYSSAL_COBBLESTONE.get(), "abyssal_cobblestone");
        models.cube(BaseBlocks.ABYSSAL_STONE_BRICK.get(), "abyssal_stone_brick");
        models.cube(BaseBlocks.CHISELED_ABYSSAL_STONE_BRICK.get(), "chiseled_abyssal_stone_brick");
        models.cube(BaseBlocks.CRACKED_ABYSSAL_STONE_BRICK.get(), "cracked_abyssal_stone_brick");
        models.slab(BaseBlocks.ABYSSAL_STONE_BRICK_SLAB.get(), "abyssal_stone_brick");
        models.slab(BaseBlocks.ABYSSAL_COBBLESTONE_SLAB.get(), "abyssal_cobblestone");
        models.stairs(BaseBlocks.ABYSSAL_STONE_BRICK_STAIRS.get(), "abyssal_stone_brick");
        models.stairs(BaseBlocks.ABYSSAL_COBBLESTONE_STAIRS.get(), "abyssal_cobblestone");
        models.wall(BaseBlocks.ABYSSAL_COBBLESTONE_WALL.get(), "abyssal_cobblestone");
        models.fence(BaseBlocks.ABYSSAL_STONE_BRICK_FENCE.get(), "abyssal_stone_brick_fence");

        // Dreadstone
        models.cube(BaseBlocks.DREADSTONE.get(), "dreadstone");
        models.cube(BaseBlocks.DREADSTONE_COBBLESTONE.get(), "dreadstone_cobblestone");
        models.cube(BaseBlocks.DREADSTONE_BRICK.get(), "dreadstone_brick");
        models.cube(BaseBlocks.CHISELED_DREADSTONE_BRICK.get(), "chiseled_dreadstone_brick");
        models.cube(BaseBlocks.CRACKED_DREADSTONE_BRICK.get(), "cracked_dreadstone_brick");
        models.slab(BaseBlocks.DREADSTONE_BRICK_SLAB.get(), "dreadstone_brick");
        models.slab(BaseBlocks.DREADSTONE_COBBLESTONE_SLAB.get(), "dreadstone_cobblestone");
        models.stairs(BaseBlocks.DREADSTONE_BRICK_STAIRS.get(), "dreadstone_brick");
        models.stairs(BaseBlocks.DREADSTONE_COBBLESTONE_STAIRS.get(), "dreadstone_cobblestone");
        models.wall(BaseBlocks.DREADSTONE_COBBLESTONE_WALL.get(), "dreadstone_cobblestone");
        models.fence(BaseBlocks.DREADSTONE_BRICK_FENCE.get(), "dreadstone_brick");

        // Elysian stone
        models.cube(BaseBlocks.ELYSIAN_STONE.get(), "elysian_stone");
        models.cube(BaseBlocks.ELYSIAN_COBBLESTONE.get(), "elysian_cobblestone");
        models.cube(BaseBlocks.ELYSIAN_STONE_BRICK.get(), "elysian_stone_brick");
        models.cube(BaseBlocks.CHISELED_ELYSIAN_STONE_BRICK.get(), "chiseled_elysian_stone_brick");
        models.cube(BaseBlocks.CRACKED_ELYSIAN_STONE_BRICK.get(), "cracked_elysian_stone_brick");
        models.slab(BaseBlocks.ELYSIAN_STONE_BRICK_SLAB.get(), "elysian_stone_brick");
        models.slab(BaseBlocks.ELYSIAN_COBBLESTONE_SLAB.get(), "elysian_cobblestone");
        models.stairs(BaseBlocks.ELYSIAN_STONE_BRICK_STAIRS.get(), "elysian_stone_brick");
        models.stairs(BaseBlocks.ELYSIAN_COBBLESTONE_STAIRS.get(), "elysian_cobblestone");
        models.wall(BaseBlocks.ELYSIAN_COBBLESTONE_WALL.get(), "elysian_cobblestone");
        models.fence(BaseBlocks.ELYSIAN_STONE_BRICK_FENCE.get(), "elysian_stone_brick");

        // Coralium stone
        models.cube(BaseBlocks.CORALIUM_STONE.get(), "coralium_stone");
        models.cube(BaseBlocks.CORALIUM_COBBLESTONE.get(), "coralium_cobblestone");
        models.cube(BaseBlocks.CORALIUM_STONE_BRICK.get(), "coralium_stone_brick");
        models.cube(BaseBlocks.CHISELED_CORALIUM_STONE_BRICK.get(), "chiseled_coralium_stone_brick");
        models.cube(BaseBlocks.CRACKED_CORALIUM_STONE_BRICK.get(), "cracked_coralium_stone_brick");
        models.slab(BaseBlocks.CORALIUM_STONE_BRICK_SLAB.get(), "coralium_stone_brick");
        models.slab(BaseBlocks.CORALIUM_COBBLESTONE_SLAB.get(), "coralium_cobblestone");
        models.stairs(BaseBlocks.CORALIUM_STONE_BRICK_STAIRS.get(), "coralium_stone_brick");
        models.stairs(BaseBlocks.CORALIUM_COBBLESTONE_STAIRS.get(), "coralium_cobblestone");
        models.wall(BaseBlocks.CORALIUM_COBBLESTONE_WALL.get(), "coralium_cobblestone");
        models.fence(BaseBlocks.CORALIUM_STONE_BRICK_FENCE.get(), "coralium_stone_brick");

        // Ethaxium
        models.cube(BaseBlocks.ETHAXIUM.get(), "ethaxium");
        models.pillar(BaseBlocks.ETHAXIUM_PILLAR.get(), "ethaxium_pillar", "ethaxium_pillar_top");
        models.weightedSlab(BaseBlocks.ETHAXIUM_BRICK_SLAB.get(), "ethaxium_bricks/composite");
        models.weightedStairs(BaseBlocks.ETHAXIUM_BRICK_STAIRS.get(), "ethaxium_bricks/composite");
        models.fence(BaseBlocks.ETHAXIUM_BRICK_FENCE.get(), "ethaxium_legacy_brick");

        // Dark ethaxium
        models.pillar(BaseBlocks.DARK_ETHAXIUM_PILLAR.get(), "dark_ethaxium_pillar", "dark_ethaxium_pillar_top");
        models.weightedSlab(BaseBlocks.DARK_ETHAXIUM_BRICK_SLAB.get(), "ethaxium_bricks/dark_composite");
        models.weightedStairs(BaseBlocks.DARK_ETHAXIUM_BRICK_STAIRS.get(), "ethaxium_bricks/dark_composite");
        models.fence(BaseBlocks.DARK_ETHAXIUM_BRICK_FENCE.get(), "dark_ethaxium_brick");

        // Omothol / Monolith stone
        models.cube(BaseBlocks.OMOTHOL_STONE.get(), "omothol_stone");
        models.cube(BaseBlocks.MONOLITH_STONE.get(), "monolith_stone");

        // Darklands oak (wood)
        models.leaves(BaseBlocks.DARKLANDS_OAK_LEAVES.get(), "darklands_oak_leaves");
        models.layeredPillar(BaseBlocks.DARKLANDS_OAK_LOG.get(), "darklands_oak_log",
            "darklands_oak_log_top", "darklands_oak_log_overlay");
        models.cube(BaseBlocks.DARKLANDS_OAK_PLANKS.get(), "darklands_oak_planks");
        models.slab(BaseBlocks.DARKLANDS_OAK_SLAB.get(), "darklands_oak_planks");
        models.stairs(BaseBlocks.DARKLANDS_OAK_STAIRS.get(), "darklands_oak_planks");
        models.fence(BaseBlocks.DARKLANDS_OAK_FENCE.get(), "darklands_oak_planks");

        // Dreadwood
        models.leaves(BaseBlocks.DREADWOOD_LEAVES.get(), "dreadwood_leaves");
        models.pillar(BaseBlocks.DREADWOOD_LOG.get(), "dreadwood_log", "dreadwood_log_top");
        models.cube(BaseBlocks.DREADWOOD_PLANKS.get(), "dreadwood_planks");
        models.slab(BaseBlocks.DREADWOOD_SLAB.get(), "dreadwood_planks");
        models.stairs(BaseBlocks.DREADWOOD_STAIRS.get(), "dreadwood_planks");
        models.fence(BaseBlocks.DREADWOOD_FENCE.get(), "dreadwood_planks");

        models.pillar(BaseBlocks.DEAD_TREE_LOG.get(), "dead_tree", "dead_tree_top");

        models.button(BaseBlocks.DARKSTONE_BUTTON.get(), "darkstone");
        models.button(BaseBlocks.ABYSSAL_STONE_BUTTON.get(), "abyssal_stone");
        models.button(BaseBlocks.CORALIUM_STONE_BUTTON.get(), "coralium_stone");
        models.button(BaseBlocks.DARKLANDS_OAK_BUTTON.get(), "darklands_oak_planks");
        models.button(BaseBlocks.DREADWOOD_BUTTON.get(), "dreadwood_planks");

        models.pressurePlate(BaseBlocks.DARKSTONE_PRESSURE_PLATE.get(), "darkstone");
        models.pressurePlate(BaseBlocks.ABYSSAL_STONE_PRESSURE_PLATE.get(), "abyssal_stone");
        models.pressurePlate(BaseBlocks.CORALIUM_STONE_PRESSURE_PLATE.get(), "coralium_stone");
        models.pressurePlate(BaseBlocks.DARKLANDS_OAK_PRESSURE_PLATE.get(), "darklands_oak_planks");
        models.pressurePlate(BaseBlocks.DREADWOOD_PRESSURE_PLATE.get(), "dreadwood_planks");

        models.cross(BaseBlocks.DARKLANDS_OAK_SAPLING.get(), "darklands_oak_sapling");
        models.cross(BaseBlocks.DREADWOOD_SAPLING.get(), "dreadwood_sapling");

        models.door(BaseBlocks.DARKLANDS_OAK_DOOR.get(), "darklands_oak_door_bottom", "darklands_oak_door_top");
        models.door(BaseBlocks.DREADWOOD_DOOR.get(), "dreadwood_door_bottom", "dreadwood_door_top");

        models.fenceGate(BaseBlocks.DARKLANDS_OAK_FENCE_GATE.get(), "darklands_oak_planks");
        models.fenceGate(BaseBlocks.DREADWOOD_FENCE_GATE.get(), "dreadwood_planks");

        models.sharedFacing(DecoBlocks.MURAL.get(), "deco_mural");
        models.shared(DecoBlocks.ALTAR.get(), "altar");
        models.sharedFacing(DecoBlocks.SUMMONING_STATUE.get(),
            state -> "summoning_statue_" + state.getValue(SummoningStatueBlock.PART).getSerializedName());

        models.cube(DecoBlocks.BLOCK_OF_ABYSSALNITE.get(), "block_of_abyssalnite");
        models.cube(DecoBlocks.BLOCK_OF_REFINED_CORALIUM.get(), "block_of_refined_coralium");
        models.cube(DecoBlocks.BLOCK_OF_DREADIUM.get(), "block_of_dreadium");
        models.cube(DecoBlocks.BLOCK_OF_ETHAXIUM.get(), "block_of_ethaxium");
        models.cube(DecoBlocks.CALCIFIED_STONE.get(), "calcified_stone");
        models.cube(DecoBlocks.DREADLANDS_DIRT.get(), "dreadlands_dirt");
        models.cube(DecoBlocks.DREADLANDS_MUCK.get(), "dreadlands_muck");
        models.cube(DecoBlocks.ABYSSAL_SAND.get(), "abyssal_sand");
        models.translucentCube(DecoBlocks.ABYSSAL_SAND_GLASS.get(), "abyssal_sand_glass");
        models.cross(DecoBlocks.LUMINOUS_THISTLE.get(), "luminous_thistle");
        models.cross(DecoBlocks.WASTELANDS_THORN.get(), "wastelands_thorn");
    }
}
