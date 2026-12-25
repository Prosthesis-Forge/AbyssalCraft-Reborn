package com.shinoow.abyssalcraft.platform.block;

import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.ModRegistrar;
import com.shinoow.abyssalcraft.platform.mixin.block.FireBlockInvoker;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;

//? if >=26.1 {
/*import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
*///?}

//? if >=26.4 {
/*import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.levelgen.feature.Feature;
*///?} else {
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
//?}

//? if >=1.21 {
/*import com.shinoow.abyssalcraft.core.ModInfo;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import java.util.Optional;
*///?} else {
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.GlassBlock;
import net.minecraft.world.level.block.SandBlock;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
//?}

/** Makes vanilla blocks, whose constructors differ between versions, and sets how they burn. */
public final class BlockFactory {

    private BlockFactory() {}

    /** The properties of the block that is being registered. */
    public static BlockBehaviour.Properties properties() {
        //? if >=26.1 {
        /*return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ModRegistrar.current()));
        *///?} else {
        return BlockBehaviour.Properties.of();
        //?}
    }

    /** Button. {@code arrowsCanPress} applies on 1.20.1 only (1.21 derives it from the set type). */
    public static ButtonBlock button(BlockBehaviour.Properties props, BlockSetType set, int ticksToStayPressed, boolean arrowsCanPress) {
        //? if >=1.21 {
        /*return new ButtonBlock(set, ticksToStayPressed, props);
        *///?} else {
        return new ButtonBlock(props, set, ticksToStayPressed, arrowsCanPress);
        //?}
    }

    /** Pressure plate (EVERYTHING sensitivity on 1.20.1; 1.21 has no sensitivity arg). */
    public static PressurePlateBlock pressurePlate(BlockBehaviour.Properties props, BlockSetType set) {
        //? if >=1.21 {
        /*return new PressurePlateBlock(set, props);
        *///?} else {
        return new PressurePlateBlock(PressurePlateBlock.Sensitivity.EVERYTHING, props, set);
        //?}
    }

    /** Door. */
    public static DoorBlock door(BlockBehaviour.Properties props, BlockSetType set) {
        //? if >=1.21 {
        /*return new DoorBlock(set, props);
        *///?} else {
        return new DoorBlock(props, set);
        //?}
    }

    /** Fence gate. */
    public static FenceGateBlock fenceGate(BlockBehaviour.Properties props, WoodType wood) {
        //? if >=1.21 {
        /*return new FenceGateBlock(wood, props);
        *///?} else {
        return new FenceGateBlock(props, wood);
        //?}
    }

    /** Sand that falls, with the dust of the given colour. */
    public static Block sand(BlockBehaviour.Properties props, int dust) {
        //? if >=1.21 {
        /*return new ColoredFallingBlock(new ColorRGBA(0xFF000000 | dust), props);
        *///?} else {
        return new SandBlock(dust, props);
        //?}
    }

    /** Glass, which hides the faces towards its own kind and lets nothing spawn or suffocate. */
    public static Block glass(BlockBehaviour.Properties props) {
        props.noOcclusion().isValidSpawn((state, level, pos, type) -> false).isRedstoneConductor((state, level, pos) -> false)
            .isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos/*? if >=26.4 {*//*, eyes*//*?}*/) -> false);
        //? if >=1.21 {
        /*return new TransparentBlock(props) {};
        *///?} else {
        return new GlassBlock(props);
        //?}
    }

    /** Leaves whose texture has its colour already. From 26.1 on some fall down, in the colour of the block. */
    public static LeavesBlock leaves(BlockBehaviour.Properties props, MapColor color) {
        //? if >=26.1 {
        /*return new UntintedParticleLeavesBlock(0.01F, ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0xFF000000 | color.col)/^? if >=26.4 {^//^, Optional.empty()^//^?}^/, props);
        *///?} else {
        return new LeavesBlock(props);
        //?}
    }

    /** Experience-dropping block; constructor arguments swapped in 1.21. */
    public static DropExperienceBlock experienceBlock(BlockBehaviour.Properties props, IntProvider xpRange) {
        //? if >=1.21 {
        /*return new DropExperienceBlock(xpRange, props);
        *///?} else {
        return new DropExperienceBlock(props, xpRange);
        //?}
    }

    /** A sapling that grows into the tree with this name in the data of the mod. */
    public static SaplingBlock sapling(BlockBehaviour.Properties props, String tree) {
        //? if >=26.4 {
        /*ResourceKey<Feature> feature = ResourceKey.create(Registries.FEATURE, ACRef.id(tree));
        return new SaplingBlock(new TreeGrower(WeightedList.of(feature), WeightedList.of(), WeightedList.of(), feature), props);
        *///?} else {
        ResourceKey<ConfiguredFeature<?, ?>> feature = ResourceKey.create(Registries.CONFIGURED_FEATURE, ACRef.id(tree));
        //? if >=1.21 {
        /*return new SaplingBlock(new TreeGrower(ModInfo.MOD_ID + ":" + tree, Optional.empty(), Optional.of(feature), Optional.empty()), props);
        *///?} else {
        return new SaplingBlock(new AbstractTreeGrower() {
            @Override
            protected ResourceKey<ConfiguredFeature<?, ?>> getConfiguredFeature(RandomSource random, boolean hasFlowers) {
                return feature;
            }
        }, props);
        //?}
        //?}
    }

    /** Lets fire spread to a block, and says how likely it catches and how fast it burns away. */
    public static void setFlammable(Block block, int igniteOdds, int burnOdds) {
        ((FireBlockInvoker) Blocks.FIRE).abyssalcraft$setFlammable(block, igniteOdds, burnOdds);
    }
}
