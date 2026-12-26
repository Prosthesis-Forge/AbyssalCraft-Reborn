package com.shinoow.abyssalcraft.content.creature.misc;

import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.platform.entity.ACSimpleEntity;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The fingers of a hand of shadow that come out of the ground, close, and sink again. It is only the sight of it. */
public class ShadowClaws extends ACSimpleEntity {

    /** In ticks: how long the claws take to come out, to close, to hold and to sink. */
    private static final float RISING = 4.0F;
    private static final float CLOSING = 4.0F;
    private static final float HOLDING = 20.0F;
    private static final float SINKING = 10.0F;

    public ShadowClaws(EntityType<?> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noPhysics = true;
    }

    public static void rise(ServerLevel level, Vec3 place) {
        ShadowClaws claws = MobSpawnCompat.create(MiscEntities.SHADOW_CLAWS.get(), level);
        claws.setPos(Reach.onGround(level, place));
        claws.setYRot(level.getRandom().nextFloat() * 360.0F);
        level.addFreshEntity(claws);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && tickCount >= RISING + CLOSING + HOLDING + SINKING) discard();
    }

    /** How far the claws are out of the ground, from 0 to 1. */
    public float risen(float partialTick) {
        float age = tickCount + partialTick;
        return Math.min(Mth.clamp(age / RISING, 0.0F, 1.0F),
            Mth.clamp((RISING + CLOSING + HOLDING + SINKING - age) / SINKING, 0.0F, 1.0F));
    }

    /** How far they are closed, from 0 to 1. */
    public float closed(float partialTick) {
        return Mth.clamp((tickCount + partialTick - RISING * 0.5F) / CLOSING, 0.0F, 1.0F);
    }
}
