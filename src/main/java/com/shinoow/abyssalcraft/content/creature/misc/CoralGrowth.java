package com.shinoow.abyssalcraft.content.creature.misc;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.platform.entity.ACSimpleEntity;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Coral that Asorah lets grow on the ground: crystals that burst out of it when their sign is full, or a pool of her light
 * that burns everybody who stands in it.
 */
public class CoralGrowth extends ACSimpleEntity {

    /** The colour of coralium in the signs on the ground. */
    public static final int COLOR = 0x5CE0C8;
    public static final float RADIUS = 2.4F;
    private static final float CRYSTAL_RADIUS = 1.7F;
    /** The tick in which the crystals burst, or -1 for a pool. */
    private static final EntityDataAccessor<Integer> BURST =
        SynchedEntityData.defineId(CoralGrowth.class, EntityDataSerializers.INT);
    private static final int POOL = -1;

    private static final int POOL_TICKS = 110;
    private static final int BURN_PACE = 10;
    private static final float BURN = 2.0F;
    private static final float BLOW = 0.9F;
    /** How long the crystals stand, and how many ticks they and the pool take to come and to go. */
    private static final int STANDING = 26;
    private static final float RISING = 3.0F;
    private static final float SPREADING = 8.0F;
    private static final float SINKING = 10.0F;

    @Nullable
    private Mob owner;
    private List<Omen.Tile> tiles;

    public CoralGrowth(EntityType<?> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noPhysics = true;
    }

    /** Lets crystals burst out of the ground after some ticks, with a sign until then. */
    public static void burst(Mob owner, Vec3 place, int ticks) {
        grow(owner, place, ticks);
        Omen.mark((ServerLevel) owner.level(), place, CRYSTAL_RADIUS, ticks, COLOR);
    }

    /** Pours a pool of light on the ground. */
    public static void pour(Mob owner, Vec3 place) {
        grow(owner, place, POOL);
    }

    private static void grow(Mob owner, Vec3 place, int burst) {
        CoralGrowth growth = MobSpawnCompat.create(MiscEntities.CORAL_GROWTH.get(), owner.level());
        growth.owner = owner;
        growth.entityData.set(BURST, burst);
        growth.setPos(Reach.onGround(owner.level(), place));
        growth.setYRot(owner.getRandom().nextFloat() * 360.0F);
        owner.level().addFreshEntity(growth);
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        data.define(BURST, POOL);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        if (tickCount >= end() || owner == null || owner.isRemoved()) discard();
        else if (isPool()) burn();
        else if (tickCount == entityData.get(BURST)) burst();
    }

    private void burn() {
        if (tickCount % BURN_PACE != 0 || tickCount > end() - SINKING) return;
        for (LivingEntity victim : Reach.near(owner, position(), RADIUS)) {
            DamageCompat.hurt(victim, ACDamageTypes.source(owner, ACDamageTypes.CORALIUM), BURN);
            Infection.byCarrierOfCoralium(victim);
        }
    }

    private void burst() {
        Blows.sound(this, "block.amethyst_cluster.break", 2.5F, 0.5F);
        Blows.sound(this, "entity.evoker_fangs.attack", 1.5F, 0.6F);
        Blows.crumbs(this, position(), 14);
        for (LivingEntity victim : Reach.near(owner, position(), CRYSTAL_RADIUS)) {
            if (Blows.strike(owner, victim, BLOW)) Body.knock(victim, position(), 0.3D, 0.7D);
        }
    }

    public boolean isPool() {
        return entityData.get(BURST) == POOL;
    }

    private int end() {
        return isPool() ? POOL_TICKS : entityData.get(BURST) + STANDING;
    }

    /** How far a part of the coral is out of the ground, from 0 to 1. The parts come one after the other. */
    public float risen(int part, float partialTick) {
        float age = tickCount + partialTick;
        float since = age - (isPool() ? 0.0F : entityData.get(BURST)) - part * 0.6F;
        return Mth.clamp(Math.min(since / (isPool() ? SPREADING : RISING), (end() - age) / SINKING), 0.0F, 1.0F);
    }

    /** The tops of the blocks that a pool covers. */
    public List<Omen.Tile> tiles() {
        if (tiles == null) tiles = Omen.tiles(level(), position(), RADIUS);
        return tiles;
    }
}
