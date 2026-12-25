package com.shinoow.abyssalcraft.content.creature.misc;

import com.shinoow.abyssalcraft.content.creature.boss.BossMob;
import com.shinoow.abyssalcraft.content.creature.boss.EliteMob;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.core.world.DimensionData;
import com.shinoow.abyssalcraft.core.world.DimensionDataRegistry;
import com.shinoow.abyssalcraft.core.world.DimensionTeleport;
import com.shinoow.abyssalcraft.core.world.DimensionTeleport.WayBack;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.entity.ACSimpleEntity;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import com.shinoow.abyssalcraft.platform.player.TeleportCompat;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;

/**
 * A portal to another dimension. An anchor keeps it open, a key opens it for a minute, and the single-use form of
 * the staff closes behind the first traveller.
 */
public class DimensionPortal extends ACSimpleEntity {

    public static final int LIFETIME = 20 * 60;

    private static final int CREATURE_INTERVAL = 10;
    /** The chance per interval that a creature comes through is the difficulty's number in this many. */
    private static final int CREATURE_CHANCE = 2000;
    private static final int CREATURE_RANGE = 16;
    private static final int MAX_CREATURES = 10;
    private static final double PLAYER_RANGE = 32.0D;

    private static final EntityDataAccessor<String> DESTINATION =
        SynchedEntityData.defineId(DimensionPortal.class, EntityDataSerializers.STRING);

    private final boolean singleUse;
    private DimensionData destination;
    private BlockPos anchor;
    private boolean unchained;
    private int remainingLifetime = LIFETIME;

    public DimensionPortal(EntityType<?> type, Level level, boolean singleUse) {
        super(type, level);
        this.singleUse = singleUse;
        setNoGravity(true);
    }

    /** Opens a portal on top of a block. Returns null if it cannot form. */
    public static DimensionPortal open(EntityType<DimensionPortal> type, ServerLevel level, BlockPos base,
                                       ResourceKey<Level> destination) {
        DimensionPortal portal = MobSpawnCompat.create(type, level);
        if (portal == null) return null;
        portal.setDestination(destination);
        portal.setPos(base.getX() + 0.5D, base.getY() + 1.0D, base.getZ() + 0.5D);
        return level.addFreshEntity(portal) ? portal : null;
    }

    /** Whether the portal closes behind the first traveller. */
    public boolean isSingleUse() {
        return singleUse;
    }

    private void setDestination(ResourceKey<Level> dimension) {
        entityData.set(DESTINATION, ACRef.of(dimension).toString());
    }

    /** Where the portal leads, or null while the client does not know it yet. */
    public DimensionData getDestination() {
        return destination;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DESTINATION.equals(key)) {
            DimensionDataRegistry registry = DimensionDataRegistry.instance();
            destination = registry.parse(entityData.get(DESTINATION)).flatMap(registry::get).orElse(null);
        }
    }

    /** Binds the portal to the anchor below it, which decides when it closes. */
    public void setAnchor(BlockPos pos, boolean unchained) {
        anchor = pos.immutable();
        this.unchained = unchained;
    }

    public boolean isAnchoredAt(BlockPos pos) {
        return pos.equals(anchor);
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        data.define(DESTINATION, "");
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel level)) return;
        if (destination == null || anchor == null && --remainingLifetime <= 0) {
            discard();
            return;
        }
        if (tickCount % CREATURE_INTERVAL == 0 && random.nextInt(CREATURE_CHANCE) < level.getDifficulty().getId()) {
            releaseCreature(level);
        }
        for (Entity traveller : level.getEntities(this, getBoundingBox(), DimensionPortal::canTravel)) {
            if (traveller.isOnPortalCooldown()) {
                // It must leave the portal before it can go back.
                traveller.setPortalCooldown(cooldown(traveller));
            } else if (send(traveller) && singleUse) {
                discard();
                return;
            }
        }
    }

    private static boolean canTravel(Entity entity) {
        return !(entity instanceof DimensionPortal) && !(entity instanceof BossMob) && !(entity instanceof EliteMob)
            && !entity.isPassenger() && !entity.isVehicle() && TeleportCompat.canTravel(entity);
    }

    private static int cooldown(Entity traveller) {
        return traveller instanceof ServerPlayer ? ACConfig.portalCooldown.get() : traveller.getDimensionChangingDelay();
    }

    private boolean send(Entity traveller) {
        WayBack wayBack = singleUse ? WayBack.NONE : unchained ? WayBack.UNCHAINED_ANCHOR : WayBack.ANCHOR;
        int cooldown = cooldown(traveller);
        Entity arrived = DimensionTeleport.throughPortal(traveller, destination.dimension(), wayBack);
        if (arrived == null) return false;
        arrived.setPortalCooldown(cooldown);
        return true;
    }

    /** Lets a creature of the other side through. */
    private void releaseCreature(ServerLevel level) {
        if (destination.portalMob().isEmpty() || !LevelCompat.canMobsSpawn(level)
            || ACConfig.portalSpawnsNearPlayer.get() && !level.hasNearbyAlivePlayer(getX(), getY(), getZ(), PLAYER_RANGE)) {
            return;
        }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(destination.portalMob().get()).orElse(null);
        if (type == null || level.getEntities(type, getBoundingBox().inflate(CREATURE_RANGE), Entity::isAlive).size()
            >= MAX_CREATURES) return;
        Entity creature = MobSpawnCompat.create(type, level);
        if (creature == null) return;
        creature.absMoveTo(getX(), getY(), getZ(), random.nextFloat() * 360.0F, 0.0F);
        if (creature instanceof Mob mob) MobSpawnCompat.finalizeSpawn(level, mob, MobSpawnType.TRIGGERED);
        if (level.addFreshEntity(creature)) creature.setPortalCooldown();
    }

    @Override
    protected void saveData(DataWriter out) {
        out.putString("Destination", entityData.get(DESTINATION));
        out.putBoolean("Unchained", unchained);
        out.putPos("Anchor", anchor);
        out.putInt("RemainingLifetime", remainingLifetime);
    }

    @Override
    protected void loadData(DataReader in) {
        entityData.set(DESTINATION, in.getString("Destination"));
        unchained = in.getBoolean("Unchained");
        anchor = in.getPos("Anchor");
        remainingLifetime = in.getInt("RemainingLifetime", LIFETIME);
    }
}
