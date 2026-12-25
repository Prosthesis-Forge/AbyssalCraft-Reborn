package com.shinoow.abyssalcraft.platform.mixin.entity;

import com.shinoow.abyssalcraft.platform.entity.StrikingMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

//? if >=26.1 {
/*import net.minecraft.server.level.ServerLevel;
*///?}

/** Calls the hooks of {@link StrikingMob}. */
@Mixin(Mob.class)
abstract class MobBlowMixin {

    @Inject(method = "doHurtTarget", at = @At("HEAD"))
    private void abyssalcraft$beforeBlow(/*? if >=26.1 {*//*ServerLevel level, *//*?}*/Entity target, CallbackInfoReturnable<Boolean> info) {
        if (this instanceof StrikingMob striking) striking.beforeBlow(target);
    }

    @Inject(method = "doHurtTarget", at = @At("RETURN"))
    private void abyssalcraft$afterBlow(/*? if >=26.1 {*//*ServerLevel level, *//*?}*/Entity target, CallbackInfoReturnable<Boolean> info) {
        if (info.getReturnValue() && this instanceof StrikingMob striking) striking.afterBlow(target);
    }
}
