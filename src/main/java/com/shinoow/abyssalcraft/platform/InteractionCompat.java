package com.shinoow.abyssalcraft.platform;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;

/** The answers to a right click that Minecraft versions express differently. */
public final class InteractionCompat {

    private InteractionCompat() {}

    /** The click did something: the arm swings once. */
    public static InteractionResult success(Level level) {
        //? if >=26.1 {
        /*return InteractionResult.SUCCESS;
        *///?} else {
        return InteractionResult.sidedSuccess(level.isClientSide());
        //?}
    }
}
