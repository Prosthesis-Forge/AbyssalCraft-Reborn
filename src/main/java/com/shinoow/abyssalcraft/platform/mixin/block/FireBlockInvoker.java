package com.shinoow.abyssalcraft.platform.mixin.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FireBlock;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Opens the table of flammable blocks, which Forge keeps closed on 1.20.1. */
@Mixin(FireBlock.class)
public interface FireBlockInvoker {

    @Invoker("setFlammable")
    void abyssalcraft$setFlammable(Block block, int igniteOdds, int burnOdds);
}
