package com.shinoow.abyssalcraft.core.world;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** What a player looks at. */
public final class Sight {

    private Sight() {}

    /** The creature the player looks at, or null. Blocks are in the way. Players who cannot be harmed are left out. */
    public static LivingEntity creature(Player player, double range) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F).scale(range);
        Vec3 end = player.level().clip(new ClipContext(eye, eye.add(look), ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE, player)).getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player, eye, end,
            player.getBoundingBox().expandTowards(look).inflate(1.0D),
            entity -> entity instanceof LivingEntity living && canTarget(player, living), range * range);
        return hit == null ? null : (LivingEntity) hit.getEntity();
    }

    private static boolean canTarget(Player player, LivingEntity target) {
        if (!target.isAlive() || target.isSpectator()) return false;
        return !(target instanceof Player other) || !other.isCreative() && player.canHarmPlayer(other);
    }
}
