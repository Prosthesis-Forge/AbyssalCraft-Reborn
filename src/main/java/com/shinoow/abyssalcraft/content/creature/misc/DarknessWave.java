package com.shinoow.abyssalcraft.content.creature.misc;

import com.shinoow.abyssalcraft.platform.entity.ACSimpleEntity;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

/** A ball of torn darkness that grows from a place. Players through whom it passes see little for a while. */
public class DarknessWave extends ACSimpleEntity {

    /** How far it goes, in blocks, and for how many ticks. */
    private static final float RANGE = 30.0F;
    private static final int LASTING = 40;
    private static final int BLIND = 100;
    /** The light of blocks in which the darkness is over soon, and how much sooner. */
    private static final int BRIGHT = 10;
    private static final int RELIEF = 4;

    private final Set<Player> met = new HashSet<>();

    public DarknessWave(EntityType<?> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noPhysics = true;
    }

    public static void release(ServerLevel level, Vec3 place) {
        DarknessWave wave = MobSpawnCompat.create(MiscEntities.DARKNESS_WAVE.get(), level);
        wave.setPos(place);
        level.addFreshEntity(wave);
    }

    /** Darkens the eyes of somebody. Whoever stands near a light or holds one sees again soon. */
    public static void blind(LivingEntity victim, int ticks) {
        boolean lit = victim.level().getBrightness(LightLayer.BLOCK, victim.blockPosition()) >= BRIGHT || holdsLight(victim);
        victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, lit ? ticks / RELIEF : ticks));
    }

    private static boolean holdsLight(LivingEntity victim) {
        for (InteractionHand hand : InteractionHand.values()) {
            if (victim.getItemInHand(hand).getItem() instanceof BlockItem item
                && item.getBlock().defaultBlockState().getLightEmission() > 0) return true;
        }
        return false;
    }

    @Override
    public AABB drawnBox() {
        return getBoundingBox().inflate(RANGE);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        float radius = radius(0.0F);
        for (Player player : level().players()) {
            if (player.isAlive() && !player.isCreative() && !player.isSpectator() && player.distanceToSqr(this) <= radius * radius
                && met.add(player)) blind(player, BLIND);
        }
        if (tickCount >= LASTING) discard();
    }

    /** How far it has come, from 0 to 1. */
    public float spread(float partialTick) {
        return Math.min((tickCount + partialTick) / LASTING, 1.0F);
    }

    /** In blocks. */
    public float radius(float partialTick) {
        return spread(partialTick) * RANGE;
    }
}
