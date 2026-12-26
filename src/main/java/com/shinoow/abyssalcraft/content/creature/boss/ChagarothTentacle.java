package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.misc.MiscEntities;
import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.platform.entity.ACSimpleEntity;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import com.shinoow.abyssalcraft.platform.entity.SyncedData;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A tentacle of Cha'garoth that strikes a marked place on the ground and stays there for a moment. Whoever hits it then
 * hurts him. The entity itself is where the tentacle lies; its root is somewhere else.
 */
public final class ChagarothTentacle extends ACSimpleEntity {

    /** What a tentacle grows out of. */
    public enum Root {
        /** Out of his own wall, where the model has a tentacle that hides for so long. */
        FLANK,
        /** Out of the ground. */
        GROUND,
        /** Out of the wall of his pit. This one lies long. */
        ROCK
    }

    /** How long it lies on the ground, and how long it takes to be gone. */
    public static final int LYING = 30;
    public static final int LEAVING = 14;

    private static final EntityDataAccessor<Float> ROOT_X = SynchedEntityData.defineId(ChagarothTentacle.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ROOT_Y = SynchedEntityData.defineId(ChagarothTentacle.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ROOT_Z = SynchedEntityData.defineId(ChagarothTentacle.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> ROOT = SynchedEntityData.defineId(ChagarothTentacle.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TICKS = SynchedEntityData.defineId(ChagarothTentacle.class, EntityDataSerializers.INT);

    /** How far its picture can reach beyond the line between its root and its end. */
    private static final double BULGE = 4.0D;
    private static final double KNOCK = 0.35D;

    private ChagarothBoss owner;
    private float share;
    private double radius;
    private final List<Omen> marks = new ArrayList<>();

    public ChagarothTentacle(EntityType<?> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noPhysics = true;
    }

    /**
     * Lets a tentacle strike.
     *
     * @param places the middles of the areas that it strikes, all on the ground
     * @param radius of each of these areas
     * @param ticks  when it strikes
     * @param share  how much of the attack damage of its owner it deals
     */
    static ChagarothTentacle strike(ChagarothBoss owner, Root kind, Vec3 root, List<Vec3> places, double radius, int ticks, float share) {
        ServerLevel level = (ServerLevel) owner.level();
        ChagarothTentacle tentacle = MobSpawnCompat.create(MiscEntities.CHAGAROTH_TENTACLE.get(), level);
        Vec3 middle = Vec3.ZERO;
        for (Vec3 place : places) {
            middle = middle.add(place.scale(1.0D / places.size()));
            tentacle.marks.add(Omen.mark(level, place, radius, ticks, DreadMinion.SIGN));
        }
        tentacle.owner = owner;
        tentacle.share = share;
        tentacle.radius = radius;
        tentacle.setPos(middle);
        tentacle.entityData.set(ROOT_X, (float) (root.x - middle.x));
        tentacle.entityData.set(ROOT_Y, (float) (root.y - middle.y));
        tentacle.entityData.set(ROOT_Z, (float) (root.z - middle.z));
        tentacle.entityData.set(ROOT, kind.ordinal());
        tentacle.entityData.set(TICKS, ticks);
        level.addFreshEntity(tentacle);
        return tentacle;
    }

    @Override
    protected void defineSyncedData(SyncedData data) {
        data.define(ROOT_X, 0.0F);
        data.define(ROOT_Y, 0.0F);
        data.define(ROOT_Z, 0.0F);
        data.define(ROOT, 0);
        data.define(TICKS, 20);
    }

    public Root root() {
        return Root.values()[entityData.get(ROOT)];
    }

    /** The way from the place that it strikes to its root. */
    public Vec3 wayToRoot() {
        return new Vec3(entityData.get(ROOT_X), entityData.get(ROOT_Y), entityData.get(ROOT_Z));
    }

    /** The age at which it strikes. */
    public int strikesAt() {
        return entityData.get(TICKS);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        if (owner == null || !owner.isAlive()) {
            withdraw();
            return;
        }
        Vec3 root = position().add(wayToRoot());
        if (root() != Root.FLANK && tickCount < strikesAt() && tickCount % 4 == 1) Blows.crumbs(this, root, 8);
        if (tickCount == 1) Blows.sound(this, "entity.warden.tendril_clicks", 1.6F, 0.6F);
        if (tickCount == strikesAt()) strike();
        if (tickCount >= strikesAt() + LYING + LEAVING) discard();
    }

    private void strike() {
        Blows.sound(this, "entity.slime.attack", 1.4F, 0.5F);
        Blows.sound(this, "entity.generic.explode", 0.5F, 1.4F);
        Set<LivingEntity> hit = new HashSet<>();
        for (Omen mark : marks) {
            Blows.crack(this, mark.position(), radius);
            for (LivingEntity victim : Reach.near(owner, mark.position(), radius)) {
                if (hit.add(victim) && Blows.strike(owner, victim, share)) Body.knock(victim, mark.position(), KNOCK, KNOCK);
            }
        }
    }

    /** Vanishes at once, with the signs of a blow that does not come. */
    void withdraw() {
        marks.forEach(Omen::discard);
        discard();
    }

    @Override
    public boolean isPickable() {
        return tickCount >= strikesAt() && tickCount < strikesAt() + LYING;
    }

    @Override
    protected boolean takeHit(DamageSource source, float amount) {
        if (!isPickable() || owner == null || !DamageCompat.hurt(owner, source, amount)) return false;
        Blows.sound(this, "entity.slime.hurt", 1.0F, 0.6F);
        Blows.shards(this, "minecraft:nether_wart_block", position().add(0.0D, 0.6D, 0.0D), 10, 0.5D);
        return true;
    }

    @Override
    public AABB drawnBox() {
        return new AABB(position(), position().add(wayToRoot())).inflate(BULGE);
    }
}
