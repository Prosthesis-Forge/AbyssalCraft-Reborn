package com.shinoow.abyssalcraft.content.creature.misc;

import com.shinoow.abyssalcraft.platform.entity.ACSimpleEntity;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/** The beam of light through which life runs from a ghost of a dragon to Asorah. Whoever has tied it cuts it. */
public class LifeLink extends ACSimpleEntity {

    private static final EntityDataAccessor<Integer> GIVER = SynchedEntityData.defineId(LifeLink.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TAKER = SynchedEntityData.defineId(LifeLink.class, EntityDataSerializers.INT);
    /** How far the hearts are above the places of the two. */
    private static final double GIVER_HEART = 0.9D;
    private static final double TAKER_HEART = 3.2D;

    private EntityDimensions size = EntityDimensions.scalable(1.0F, 1.0F);

    public LifeLink(EntityType<?> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noPhysics = true;
    }

    public static LifeLink tie(ServerLevel level, Entity giver, Entity taker) {
        LifeLink link = MobSpawnCompat.create(MiscEntities.LIFE_LINK.get(), level);
        link.entityData.set(GIVER, giver.getId());
        link.entityData.set(TAKER, taker.getId());
        link.stretch();
        level.addFreshEntity(link);
        return link;
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        data.define(GIVER, 0);
        data.define(TAKER, 0);
    }

    /** Leaves out what the game does for every entity, which would look at all blocks in this large box. */
    @Override
    public void tick() {
        if (start(1.0F) != null && end(1.0F) != null) stretch();
        else if (!level().isClientSide()) discard();
    }

    /** Lets the box enclose the beam, because the game draws an entity only while its box is in view. */
    private void stretch() {
        Vec3 start = start(1.0F);
        Vec3 end = end(1.0F);
        double width = Math.max(Math.abs(start.x - end.x), Math.abs(start.z - end.z));
        size = EntityDimensions.scalable((float) width + 1.0F, (float) Math.abs(start.y - end.y) + 1.0F);
        refreshDimensions();
        setPos((start.x + end.x) / 2.0D, Math.min(start.y, end.y) - 0.5D, (start.z + end.z) / 2.0D);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return size == null ? super.getDimensions(pose) : size;
    }

    /** The heart of the one who gives, or null if it is gone. */
    @Nullable
    public Vec3 start(float partialTick) {
        return heart(GIVER, GIVER_HEART, partialTick);
    }

    @Nullable
    public Vec3 end(float partialTick) {
        return heart(TAKER, TAKER_HEART, partialTick);
    }

    @Nullable
    private Vec3 heart(EntityDataAccessor<Integer> whose, double height, float partialTick) {
        Entity entity = level().getEntity(entityData.get(whose));
        return entity == null || entity.isRemoved() ? null : entity.getPosition(partialTick).add(0.0D, height, 0.0D);
    }
}
