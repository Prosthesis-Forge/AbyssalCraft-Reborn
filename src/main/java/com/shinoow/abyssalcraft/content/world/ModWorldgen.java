package com.shinoow.abyssalcraft.content.world;

import com.shinoow.abyssalcraft.content.world.density.ConfigurableAmplifiedOffset;
import com.shinoow.abyssalcraft.content.world.density.DarkRealmCavityMask;
import com.shinoow.abyssalcraft.content.world.density.OmotholHeart;
import com.shinoow.abyssalcraft.content.world.feature.AntimatterCraterFeature;
import com.shinoow.abyssalcraft.content.world.feature.BonesFeature;
import com.shinoow.abyssalcraft.content.world.feature.ChainsFeature;
import com.shinoow.abyssalcraft.content.world.feature.ConfigFilter;
import com.shinoow.abyssalcraft.content.world.feature.CoraliumOreFeature;
import com.shinoow.abyssalcraft.content.world.feature.OutcropFeature;
import com.shinoow.abyssalcraft.content.world.feature.PatchFeature;
import com.shinoow.abyssalcraft.content.world.feature.PitFeature;
import com.shinoow.abyssalcraft.content.world.feature.PoolFeature;
import com.shinoow.abyssalcraft.content.world.feature.RelicsFeature;
import com.shinoow.abyssalcraft.content.world.feature.RockArchFeature;
import com.shinoow.abyssalcraft.content.world.feature.SpireFeature;
import com.shinoow.abyssalcraft.content.world.feature.WindingTree;
import com.shinoow.abyssalcraft.content.world.structure.ACStructure;
import com.shinoow.abyssalcraft.content.world.structure.ConfiguredSpread;
import com.shinoow.abyssalcraft.content.world.structure.StreetPiece;
import com.shinoow.abyssalcraft.content.world.structure.TemplatePiece;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.world.content.DensityFunctionCompat;
import com.shinoow.abyssalcraft.platform.world.content.FeatureCompat;
import com.shinoow.abyssalcraft.platform.world.content.FilterCompat;
import com.shinoow.abyssalcraft.platform.world.content.SpreadCompat;
import com.shinoow.abyssalcraft.platform.world.content.StructureCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

import java.util.function.Supplier;

/** The world generation types that need code. Everything else is JSON. */
public final class ModWorldgen {

    private ModWorldgen() {}

    public static final SpreadCompat.Kind CONFIGURED_SPREAD = SpreadCompat.register("configured_spread", ConfiguredSpread.CODEC);
    public static final FilterCompat.Kind CONFIG_FILTER = FilterCompat.register("config", ConfigFilter.CODEC);

    static {
        DensityFunctionCompat.register("dark_realm_cavity_mask", 0.0D, 1.0D, DarkRealmCavityMask::at);
        DensityFunctionCompat.register("configurable_amplified_offset", -ConfigurableAmplifiedOffset.RANGE,
            ConfigurableAmplifiedOffset.RANGE, ConfigurableAmplifiedOffset::at);
        DensityFunctionCompat.register("omothol_heart", 0.0D, 1.0D, OmotholHeart::at);
        DensityFunctionCompat.registerShared();

        FeatureCompat.register("spire", SpireFeature.Settings.CODEC, SpireFeature::place);
        FeatureCompat.register("bones", BonesFeature.Settings.CODEC, BonesFeature::place);
        FeatureCompat.register("rock_arch", RockArchFeature.Settings.CODEC, RockArchFeature::place);
        FeatureCompat.register("pool", PoolFeature.Settings.CODEC, PoolFeature::place);
        FeatureCompat.register("pit", PitFeature.Settings.CODEC, PitFeature::place);
        FeatureCompat.register("patch", PatchFeature.Settings.CODEC, PatchFeature::place);
        FeatureCompat.register("relics", RelicsFeature.Settings.CODEC, RelicsFeature::place);
        FeatureCompat.register("winding_tree", WindingTree.Settings.CODEC, WindingTree::place);
        FeatureCompat.register("outcrop", OutcropFeature.Settings.CODEC, OutcropFeature::place);
        FeatureCompat.register("antimatter_crater", AntimatterCraterFeature::place);
        FeatureCompat.register("coralium_ore", CoraliumOreFeature.Settings.CODEC, CoraliumOreFeature::place);
        FeatureCompat.register("chains", ChainsFeature::place);
    }

    public static final ModRegistrar<StructureType<?>> STRUCTURE_TYPES =
        ModRegistrar.of(Registries.STRUCTURE_TYPE, ModInfo.MOD_ID);
    public static final Supplier<StructureType<ACStructure>> TEMPLATE_STRUCTURE =
        STRUCTURE_TYPES.register("template", () -> StructureCompat.structureType(ACStructure.CODEC));

    public static final ModRegistrar<StructurePieceType> STRUCTURE_PIECES =
        ModRegistrar.of(Registries.STRUCTURE_PIECE, ModInfo.MOD_ID);
    public static final Supplier<StructurePieceType> TEMPLATE_PIECE =
        STRUCTURE_PIECES.register("template", () -> TemplatePiece::new);
    public static final Supplier<StructurePieceType> STREET_PIECE =
        STRUCTURE_PIECES.register("street", () -> StreetPiece::new);
}
