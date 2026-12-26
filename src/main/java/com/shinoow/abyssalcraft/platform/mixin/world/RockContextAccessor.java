package com.shinoow.abyssalcraft.platform.mixin.world;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Opens what the surface rules know about the block that they look at. */
//? if >=26.4 {
/*@Mixin(net.minecraft.world.level.levelgen.material.MaterialRuleContext.class)
*///?} else {
@Mixin(targets = "net.minecraft.world.level.levelgen.SurfaceRules$Context")
//?}
public interface RockContextAccessor {

    /** How deep the soil is in this column. */
    @Accessor("surfaceDepth")
    int abyssalcraft$surfaceDepth();

    /** How many blocks of rock there are from this one up to the next open space. */
    @Accessor("stoneDepthAbove")
    int abyssalcraft$stoneDepthAbove();
}
