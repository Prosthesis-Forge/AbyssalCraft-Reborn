package com.shinoow.abyssalcraft.content;

import com.shinoow.abyssalcraft.content.building.BaseBlocks;
import com.shinoow.abyssalcraft.content.building.DecoBlocks;
import com.shinoow.abyssalcraft.content.creature.anti.AntiEntities;
import com.shinoow.abyssalcraft.content.creature.block.DemonBlocks;
import com.shinoow.abyssalcraft.content.creature.block.GhoulHeadBlocks;
import com.shinoow.abyssalcraft.content.creature.block.ShoggothBlocks;
import com.shinoow.abyssalcraft.content.creature.block.TombstoneBlocks;
import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.demon.DemonEntities;
import com.shinoow.abyssalcraft.content.creature.ghoul.GhoulEntities;
import com.shinoow.abyssalcraft.content.creature.misc.MiscEntities;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.creature.projectile.ProjectileEntities;
import com.shinoow.abyssalcraft.content.creature.shoggoth.ShoggothEntities;
import com.shinoow.abyssalcraft.content.energy.EnergyBlocks;
import com.shinoow.abyssalcraft.content.energy.EnergyItems;
import com.shinoow.abyssalcraft.content.equipment.ArmorItems;
import com.shinoow.abyssalcraft.content.equipment.SoulReaperItems;
import com.shinoow.abyssalcraft.content.equipment.ToolItems;
import com.shinoow.abyssalcraft.content.food.FoodItems;
import com.shinoow.abyssalcraft.content.food.MiscItems;
import com.shinoow.abyssalcraft.content.knowledge.BookItems;
import com.shinoow.abyssalcraft.content.machine.Engravings;
import com.shinoow.abyssalcraft.content.machine.Machines;
import com.shinoow.abyssalcraft.content.machine.bag.CrystalBagItems;
import com.shinoow.abyssalcraft.content.machine.brewing.BrewingStands;
import com.shinoow.abyssalcraft.content.machine.materializer.Materializers;
import com.shinoow.abyssalcraft.content.machine.rendingpedestal.RendingPedestals;
import com.shinoow.abyssalcraft.content.machine.researchtable.ResearchTables;
import com.shinoow.abyssalcraft.content.machine.statetransformer.StateTransformers;
import com.shinoow.abyssalcraft.content.material.Crystals;
import com.shinoow.abyssalcraft.content.material.MachineContentItems;
import com.shinoow.abyssalcraft.content.material.MaterialItems;
import com.shinoow.abyssalcraft.content.material.OreBlocks;
import com.shinoow.abyssalcraft.content.plague.ACEffects;
import com.shinoow.abyssalcraft.content.ritual.RitualBlocks;
import com.shinoow.abyssalcraft.content.ritual.item.RitualItems;
import com.shinoow.abyssalcraft.content.spell.ScrollItems;
import com.shinoow.abyssalcraft.content.spell.Spells;
import com.shinoow.abyssalcraft.content.tablet.TabletItems;
import com.shinoow.abyssalcraft.content.transfer.TransferContent;
import com.shinoow.abyssalcraft.content.world.ModWorldgen;
import com.shinoow.abyssalcraft.content.world.portal.PortalBlocks;
import com.shinoow.abyssalcraft.content.world.portal.PortalItems;
import com.shinoow.abyssalcraft.content.world.structure.StructureContent;
import com.shinoow.abyssalcraft.core.recipe.ModRecipes;
import com.shinoow.abyssalcraft.core.registry.ModParticles;
import com.shinoow.abyssalcraft.core.registry.ModSounds;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.fluid.ModFluid;
import com.shinoow.abyssalcraft.platform.world.content.AddedLoot;
import com.shinoow.abyssalcraft.platform.world.content.DensityFunctionCompat;
import com.shinoow.abyssalcraft.platform.world.content.FeatureCompat;
import com.shinoow.abyssalcraft.platform.world.content.FilterCompat;
import com.shinoow.abyssalcraft.platform.world.content.RockCompat;
import com.shinoow.abyssalcraft.platform.world.content.SpreadCompat;

import java.util.List;

/** Every registrar of the mod, in the order in which they are attached. */
public final class ModRegistries {

    private ModRegistries() {}

    /** Every mod Registrar, in mount order. Extended one line at a time per Gate. */
    public static final List<ModRegistrar<?>> ALL = List.of(
        ModCreativeTabs.TABS,
        AddedLoot.MODIFIERS,
        Materializers.BLOCKS,
        Materializers.ITEMS,
        Materializers.BLOCK_ENTITIES,
        Materializers.MENUS,
        Machines.BLOCKS,
        Machines.ITEMS,
        Machines.BLOCK_ENTITIES,
        Machines.MENUS,
        Engravings.ITEMS,
        ModFluid.FLUIDS,
        ModFluid.BLOCKS,
        ModFluid.ITEMS,
        FoodItems.ITEMS,
        MiscItems.ITEMS,
        BaseBlocks.BLOCKS,
        BaseBlocks.ITEMS,
        MaterialItems.ITEMS,
        MachineContentItems.ITEMS,
        Crystals.BLOCKS,
        Crystals.ITEMS,
        CrystalBagItems.ITEMS,
        DecoBlocks.BLOCKS,
        DecoBlocks.ITEMS,
        TombstoneBlocks.BLOCKS,
        TombstoneBlocks.ITEMS,
        TombstoneBlocks.BLOCK_ENTITIES,
        DemonBlocks.BLOCKS,
        ToolItems.ITEMS,
        SoulReaperItems.ITEMS,
        OreBlocks.BLOCKS,
        OreBlocks.ITEMS,
        ArmorItems.ITEMS,
        CrystalBagItems.MENUS,
        Spells.MENUS,
        RitualItems.MENUS,
        ModRecipes.RECIPE_TYPES,
        ModRecipes.RECIPE_SERIALIZERS,
        ResearchTables.BLOCKS,
        ResearchTables.ITEMS,
        ResearchTables.BLOCK_ENTITIES,
        ResearchTables.MENUS,
        BrewingStands.BLOCKS,
        BrewingStands.ITEMS,
        BrewingStands.BLOCK_ENTITIES,
        BrewingStands.MENUS,
        StateTransformers.BLOCKS,
        StateTransformers.ITEMS,
        StateTransformers.BLOCK_ENTITIES,
        StateTransformers.MENUS,
        RendingPedestals.BLOCKS,
        RendingPedestals.ITEMS,
        RendingPedestals.BLOCK_ENTITIES,
        RendingPedestals.MENUS,
        CommonEntities.ENTITIES,
        CommonEntities.ITEMS,
        DemonEntities.ENTITIES,
        DemonEntities.ITEMS,
        AntiEntities.ENTITIES,
        AntiEntities.ITEMS,
        GhoulEntities.ENTITIES,
        GhoulEntities.ITEMS,
        GhoulHeadBlocks.BLOCKS,
        GhoulHeadBlocks.ITEMS,
        ShoggothEntities.ENTITIES,
        ShoggothEntities.ITEMS,
        ShoggothBlocks.BLOCKS,
        ShoggothBlocks.ITEMS,
        ShoggothBlocks.BLOCK_ENTITIES,
        StructureContent.BLOCKS,
        StructureContent.ITEMS,
        StructureContent.BLOCK_ENTITIES,
        ProjectileEntities.ENTITIES,
        MiscEntities.ENTITIES,
        BossEntities.ENTITIES,
        BossEntities.ITEMS,
        ACEffects.EFFECTS,
        ACEffects.POTIONS,
        ModWorldgen.STRUCTURE_TYPES,
        ModWorldgen.STRUCTURE_PIECES,
        SpreadCompat.PLACEMENTS,
        FilterCompat.MODIFIERS,
        DensityFunctionCompat.FUNCTIONS,
        RockCompat.RULES,
        FeatureCompat.FEATURES,
        ModSounds.SOUNDS,
        ModParticles.PARTICLES,
        BookItems.ITEMS,
        EnergyBlocks.BLOCKS,
        EnergyBlocks.ITEMS,
        EnergyBlocks.BLOCK_ENTITIES,
        EnergyBlocks.MENUS,
        EnergyItems.ITEMS,
        RitualBlocks.BLOCKS,
        RitualBlocks.ITEMS,
        RitualBlocks.BLOCK_ENTITIES,
        PortalBlocks.BLOCKS,
        PortalBlocks.ITEMS,
        PortalBlocks.BLOCK_ENTITIES,
        PortalItems.ITEMS,
        RitualItems.ITEMS,
        ScrollItems.ITEMS,
        TabletItems.ITEMS,
        TransferContent.BLOCKS,
        TransferContent.ITEMS,
        TransferContent.BLOCK_ENTITIES,
        TransferContent.MENUS
    );
}
