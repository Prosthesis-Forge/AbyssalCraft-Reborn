package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.misc.MiscEntities;
import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.content.plague.EffectHooks;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.entity.ACSimpleEntity;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * The plague that creeps over the floor from Cha'garoth outwards, about one block deep. Whoever stands on something
 * higher is safe.
 */
public final class PlagueFog extends ACSimpleEntity {

    /** How deep it is. */
    public static final float DEPTH = 1.0F;
    /** How far it creeps in his pit, and on level ground, where nothing higher is near. */
    private static final float WIDE = 14.0F;
    private static final float NARROW = 9.5F;
    /** So much lower than he the floor of his pit is at least. */
    private static final double SUNKEN = 0.75D;
    /** The ground around him is looked at in so many directions, at these distances. */
    private static final int DIRECTIONS = 16;
    private static final double[] DISTANCES = {6.0D, 9.0D};

    private static final int GROWING = 90;
    private static final int STAYING = 330;
    private static final int EBBING = 60;
    private static final int PACE = 20;
    private static final float DAMAGE = 2.0F;
    /** It fills holes down to this depth. */
    private static final double HOLES = 4.0D;

    private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(PlagueFog.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> EBBS = SynchedEntityData.defineId(PlagueFog.class, EntityDataSerializers.BOOLEAN);

    private ChagarothBoss owner;
    private float spread;
    private float spreadBefore;
    private List<Omen.Tile> tiles;

    public PlagueFog(EntityType<?> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noPhysics = true;
    }

    static PlagueFog creep(ChagarothBoss owner) {
        PlagueFog fog = MobSpawnCompat.create(MiscEntities.PLAGUE_FOG.get(), owner.level());
        double floor = floorAround(owner);
        fog.owner = owner;
        fog.setPos(owner.getX(), floor, owner.getZ());
        fog.entityData.set(RADIUS, floor < owner.getY() - SUNKEN ? WIDE : NARROW);
        owner.level().addFreshEntity(fog);
        return fog;
    }

    /** The height of most of the ground around him. */
    private static double floorAround(ChagarothBoss owner) {
        List<Double> heights = new ArrayList<>();
        for (int direction = 0; direction < DIRECTIONS; direction++) {
            double angle = Math.PI * 2.0D * direction / DIRECTIONS;
            for (double distance : DISTANCES) {
                heights.add(Reach.onGround(owner.level(), owner.position().add(Math.cos(angle) * distance, 0.0D, Math.sin(angle) * distance)).y);
            }
        }
        heights.sort(null);
        return Math.min(heights.get(heights.size() / 2), owner.getY());
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        data.define(RADIUS, WIDE);
        data.define(EBBS, false);
    }

    @Override
    public void tick() {
        super.tick();
        spreadBefore = spread;
        spread = Mth.clamp(spread + (entityData.get(EBBS) ? -1.0F / EBBING : 1.0F / GROWING), 0.0F, 1.0F);
        if (level().isClientSide()) {
            if (ACConfig.particleEntity.get()) showSpores();
            return;
        }
        if (owner == null || !owner.isAlive() || tickCount >= GROWING + STAYING) entityData.set(EBBS, true);
        if (entityData.get(EBBS) && spread <= 0.0F) discard();
        else if (tickCount % PACE == 0 && owner != null) harm();
    }

    private void harm() {
        DamageSource plague = ACDamageTypes.source(owner, ACDamageTypes.DREAD);
        for (LivingEntity victim : level().getEntitiesOfClass(LivingEntity.class, drawnBox(), this::reaches)) {
            if (Reach.isFoe(owner, victim) && !EffectHooks.isDreadImmune(victim) && DamageCompat.hurt(victim, plague, DAMAGE)) {
                Infection.dread(victim);
            }
        }
    }

    /** Whether somebody stands in the fog. */
    private boolean reaches(LivingEntity victim) {
        double feet = victim.getY() - getY();
        return feet < DEPTH - 0.1D && feet > -HOLES
            && victim.position().subtract(position()).horizontalDistance() < radius() * spread;
    }

    private void showSpores() {
        for (int index = 0; index < 3; index++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double distance = Math.sqrt(random.nextDouble()) * radius() * spread;
            level().addParticle(ParticleTypes.CRIMSON_SPORE, getX() + Math.cos(angle) * distance,
                getY() + random.nextDouble() * DEPTH, getZ() + Math.sin(angle) * distance, 0.0D, 0.0D, 0.0D);
        }
    }

    /** How far it creeps at most, in blocks. */
    public float radius() {
        return entityData.get(RADIUS);
    }

    /** How far it has come, from 0 to 1. */
    public float spread(float partialTick) {
        return Mth.lerp(partialTick, spreadBefore, spread);
    }

    /** The blocks that it covers, with the height of the ground on each. */
    public List<Omen.Tile> tiles() {
        if (tiles != null) return tiles;
        tiles = new ArrayList<>();
        float radius = radius();
        for (int x = Mth.floor(getX() - radius); x < getX() + radius; x++) {
            for (int z = Mth.floor(getZ() - radius); z < getZ() + radius; z++) {
                float west = (float) (x - getX());
                float north = (float) (z - getZ());
                if (Mth.square(west + 0.5F) + Mth.square(north + 0.5F) > Mth.square(radius)) continue;
                double top = Reach.onGround(level(), new Vec3(x + 0.5D, getY(), z + 0.5D)).y - getY();
                if (top < DEPTH) tiles.add(new Omen.Tile(west, north, west + 1.0F, north + 1.0F, (float) top));
            }
        }
        return tiles;
    }

    @Override
    public AABB drawnBox() {
        return new AABB(position(), position()).inflate(radius(), HOLES, radius());
    }
}
