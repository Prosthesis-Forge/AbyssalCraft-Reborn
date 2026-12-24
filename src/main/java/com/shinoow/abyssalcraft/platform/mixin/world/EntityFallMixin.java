package com.shinoow.abyssalcraft.platform.mixin.world;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.entity.Entity;

import com.shinoow.abyssalcraft.content.world.Omothol;

/** Falling out of Omothol does not end in the void. */
@Mixin(Entity.class)
public abstract class EntityFallMixin {

    @Inject(method = "checkBelowWorld", at = @At("HEAD"), cancellable = true)
    private void abyssalcraft$fallOutOfOmothol(CallbackInfo callback) {
        Entity entity = (Entity) (Object) this;
        if (entity.getY() < 0.0D && !entity.level().isClientSide() && Omothol.fall(entity)) callback.cancel();
    }
}
