package com.shinoow.abyssalcraft.content.world;

import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.BlockStateConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.world.content.DensityFunctionCompat;
import com.shinoow.abyssalcraft.platform.world.content.StructureCompat;
import com.shinoow.abyssalcraft.content.world.density.DarkRealmCavityMask;
import com.shinoow.abyssalcraft.content.world.density.ConfigurableAmplifiedOffset;
import com.shinoow.abyssalcraft.content.world.feature.AbyssalWastelandPlantsFeature;
import com.shinoow.abyssalcraft.content.world.feature.DeadTreeFeature;
import com.shinoow.abyssalcraft.content.world.feature.CoraliumOreConfiguration;
import com.shinoow.abyssalcraft.content.world.feature.CoraliumSwampOreFeature;
import com.shinoow.abyssalcraft.content.world.feature.ChainsFeature;
import com.shinoow.abyssalcraft.content.world.feature.MiniPillarFeature;
import com.shinoow.abyssalcraft.content.world.feature.MonolithFeature;
import com.shinoow.abyssalcraft.content.world.feature.StalagmiteFeature;
import com.shinoow.abyssalcraft.content.world.structure.ACStructure;
import com.shinoow.abyssalcraft.content.world.structure.LegacyTemplatePiece;

/** The world generation types that need code. Everything else is JSON. */
public final class ModWorldgen {

    private ModWorldgen() {}

    /** {@code minecraft:feature} registrar in the AbyssalCraft namespace. */
    public static final ModRegistrar<Feature<?>> FEATURES =
        ModRegistrar.of(Registries.FEATURE, ModInfo.MOD_ID);

    /** Fixed-seed Dark Realm cavity density function (Codec on 1.20, MapCodec on 1.21). */
    public static final ModRegistrar<?> DENSITY_FUNCTION_TYPES =
        DensityFunctionCompat.register(Map.of(
            "dark_realm_cavity_mask", DarkRealmCavityMask.CODEC,
            "configurable_amplified_offset", ConfigurableAmplifiedOffset.CODEC));

    public static final Supplier<MiniPillarFeature> MINI_PILLAR =
        FEATURES.register("mini_pillar", () -> new MiniPillarFeature(NoneFeatureConfiguration.CODEC));

    // Each is block-state-configured so a single Feature class serves every variant via its configured_feature JSON
    // (e.g. STALAGMITE -> abyssal_stone / dreadstone / coralium_stone). Trees, lakes and carvers are data-driven
    // (vanilla Feature/Carver types in worldgen/{configured_feature,configured_carver}/**), so they need no code
    // here.

    /** Tapering stone spire ({@code WorldGenAbyssalStalagmite}/{@code WorldGenDreadlandsStalagmite}). */
    public static final Supplier<StalagmiteFeature> STALAGMITE =
        FEATURES.register("stalagmite", () -> new StalagmiteFeature(BlockStateConfiguration.CODEC));
    /** Shoggoth monolith slab ({@code WorldGenShoggothMonolith}). */
    public static final Supplier<MonolithFeature> MONOLITH =
        FEATURES.register("monolith", () -> new MonolithFeature(BlockStateConfiguration.CODEC));
    /** Bare dead tree / snag ({@code WorldGenDeadTree}, Abyssal Swamp). */
    public static final Supplier<DeadTreeFeature> DEAD_TREE =
        FEATURES.register("dead_tree", () -> new DeadTreeFeature(BlockStateConfiguration.CODEC));
    /** Coralium Infested Swamp's two legacy ore passes, executed once per generated chunk. */
    public static final Supplier<CoraliumSwampOreFeature> CORALIUM_SWAMP_ORES =
        FEATURES.register("coralium_swamp_ores", () -> new CoraliumSwampOreFeature(CoraliumOreConfiguration.CODEC));
    public static final Supplier<AbyssalWastelandPlantsFeature> ABYSSAL_WASTELAND_PLANTS =
        FEATURES.register("abyssal_wasteland_plants", () -> new AbyssalWastelandPlantsFeature(NoneFeatureConfiguration.CODEC));
    public static final Supplier<ChainsFeature> CHAINS =
        FEATURES.register("chains", () -> new ChainsFeature(NoneFeatureConfiguration.CODEC));

    // A single enum-collapsed ACStructure serves every code-built structure (graveyard / abyruin / dark_shrine) via
    // its `kind`.

    /** {@code minecraft:structure_type} registrar. */
    public static final ModRegistrar<StructureType<?>> STRUCTURE_TYPES =
        ModRegistrar.of(Registries.STRUCTURE_TYPE, ModInfo.MOD_ID);
    /** {@code minecraft:structure_piece} registrar. */
    public static final ModRegistrar<StructurePieceType> STRUCTURE_PIECES =
        ModRegistrar.of(Registries.STRUCTURE_PIECE, ModInfo.MOD_ID);

    /** The single AbyssalCraft programmatic structure type (variant carried by {@code kind}). */
    public static final Supplier<StructureType<ACStructure>> AC_STRUCTURE =
        STRUCTURE_TYPES.register("structure", () -> StructureCompat.structureType(ACStructure.CODEC));
    /** The block-placing piece type for {@link ACStructure}. */
    public static final Supplier<StructurePieceType> AC_PIECE =
        STRUCTURE_PIECES.register("piece", () -> (StructurePieceType) LegacyTemplatePiece::new);
}
