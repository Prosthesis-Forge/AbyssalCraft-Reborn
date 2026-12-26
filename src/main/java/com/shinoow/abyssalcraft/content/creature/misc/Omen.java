package com.shinoow.abyssalcraft.content.creature.misc;

import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.platform.entity.ACSimpleEntity;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** A sign on the ground that something is about to strike there. The area fills up until that moment. */
public class Omen extends ACSimpleEntity {

    private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(Omen.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> TICKS = SynchedEntityData.defineId(Omen.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(Omen.class, EntityDataSerializers.INT);

    /** A part of the area on top of one block, from the middle of the area on. */
    public record Tile(float west, float north, float east, float south, float height) {}

    private List<Tile> tiles;

    public Omen(EntityType<?> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noPhysics = true;
    }

    /**
     * Marks an area. Whoever does so has to discard the omen if the blow does not come.
     *
     * @param ticks when the blow comes
     * @param color of the sign, without opacity
     */
    public static Omen mark(ServerLevel level, Vec3 place, double radius, int ticks, int color) {
        Omen omen = MobSpawnCompat.create(MiscEntities.OMEN.get(), level);
        omen.entityData.set(RADIUS, (float) radius);
        omen.entityData.set(TICKS, ticks);
        omen.entityData.set(COLOR, color);
        omen.setPos(Reach.onGround(level, place));
        level.addFreshEntity(omen);
        return omen;
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        data.define(RADIUS, 1.0F);
        data.define(TICKS, 20);
        data.define(COLOR, 0xFFFFFF);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (!RADIUS.equals(key)) return;
        tiles = null;
        refreshDimensions();
    }

    /** The game draws an entity only while its box is in view. */
    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable(radius() * 2.0F, 0.5F);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && tickCount >= entityData.get(TICKS)) discard();
    }

    public float radius() {
        return entityData.get(RADIUS);
    }

    public int color() {
        return entityData.get(COLOR);
    }

    /** How near the blow is, from 0 to 1. */
    public float filled(float partialTick) {
        return Mth.clamp((tickCount + partialTick) / entityData.get(TICKS), 0.0F, 1.0F);
    }

    /** The tops of the blocks that the area covers. */
    public List<Tile> tiles() {
        if (tiles == null) tiles = tiles(level(), position(), radius());
        return tiles;
    }

    /** The tops of the blocks that an area around a place covers. */
    static List<Tile> tiles(Level level, Vec3 middle, float radius) {
        List<Tile> tiles = new ArrayList<>();
        for (int x = Mth.floor(middle.x - radius); x < middle.x + radius; x++) {
            for (int z = Mth.floor(middle.z - radius); z < middle.z + radius; z++) {
                float west = (float) Math.max(x - middle.x, -radius);
                float north = (float) Math.max(z - middle.z, -radius);
                float east = (float) Math.min(x + 1 - middle.x, radius);
                float south = (float) Math.min(z + 1 - middle.z, radius);
                double top = Reach.onGround(level, new Vec3(x + 0.5D, middle.y, z + 0.5D)).y;
                tiles.add(new Tile(west, north, east, south, (float) (top - middle.y)));
            }
        }
        return tiles;
    }
}
