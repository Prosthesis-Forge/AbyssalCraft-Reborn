package com.shinoow.abyssalcraft.content.fluid;

import net.minecraft.world.level.material.MapColor;

import com.shinoow.abyssalcraft.platform.fluid.ModFluid;

/** The two fluids of the mod. */
public final class ModFluids {

    public static final ModFluid CORALIUM = new ModFluid("liquid_coralium", MapColor.COLOR_LIGHT_BLUE, 15, LiquidCoraliumBlock::new);
    public static final ModFluid ANTIMATTER = new ModFluid("liquid_antimatter", MapColor.LAPIS, 8, LiquidAntimatterBlock::new);

    private ModFluids() {}

    /** Makes sure both fluids exist before the registries are filled. */
    public static void bootstrap() {}
}
