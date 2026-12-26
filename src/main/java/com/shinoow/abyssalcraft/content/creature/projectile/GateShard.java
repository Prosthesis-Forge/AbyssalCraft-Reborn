package com.shinoow.abyssalcraft.content.creature.projectile;

import com.shinoow.abyssalcraft.content.creature.behavior.CreatureKinds;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.platform.entity.ACThrowableProjectile;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * A shard that J'zahar shoots through a small gate. It waits in the gate until that is open, and turns a little towards
 * its target while it flies. Whoever strikes at it in the right moment sends it back.
 */
public class GateShard extends ACThrowableProjectile {

    /** The ticks in which the gate opens, and those after which the shard falls apart. */
    public static final int OPENING = 12;
    private static final int LIFE = 90;
    private static final double SPEED = 0.85D;
    private static final double SPEED_BACK = 1.5D;
    /** How much harder it hits when somebody has sent it back. */
    private static final float RETURNED = 1.5F;
    /** How much of its direction it changes in a tick, and for how long. */
    private static final double TURN = 0.05D;
    private static final int TURNING = 36;
    /** From how far away one can strike it, and how well one has to look at it: the cosine of the angle. */
    private static final double ARM = 3.8D;
    private static final double AIM = 0.75D;

    @Nullable
    private LivingEntity target;
    private Vec3 way = Vec3.ZERO;
    private float damage;
    private boolean returned;
    @Nullable
    private Vec3 gate;

    public GateShard(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    /** Opens a gate at a place. The shard comes out of it after {@link #OPENING} ticks. */
    public static GateShard open(Mob owner, Vec3 place, LivingEntity target, float damage) {
        GateShard shard = MobSpawnCompat.create(ProjectileEntities.GATE_SHARD.get(), owner.level());
        shard.setOwner(owner);
        shard.target = target;
        shard.way = Body.facing(owner);
        shard.damage = damage;
        shard.setPos(place);
        owner.level().addFreshEntity(shard);
        Blows.sound(shard, "block.respawn_anchor.charge", 1.0F, 1.6F);
        return shard;
    }

    @Override
    public void tick() {
        if (gate == null) gate = position();
        if (!level().isClientSide()) {
            if (tickCount > LIFE || !returned && getOwner() == null) {
                shatter();
                discard();
                return;
            }
            fly();
        }
        super.tick();
    }

    private void fly() {
        if (tickCount < OPENING) return;
        if (tickCount == OPENING) {
            if (target != null) way = toTarget();
            Blows.sound(this, "entity.shulker.shoot", 1.5F, 0.6F);
        } else if (returned || strikeBack()) {
            setDeltaMovement(way.scale(SPEED_BACK));
            return;
        } else if (tickCount < OPENING + TURNING && target != null && target.isAlive()) {
            way = way.add(toTarget().scale(TURN)).normalize();
        }
        setDeltaMovement(way.scale(SPEED));
    }

    private Vec3 toTarget() {
        return target.position().add(0.0D, target.getBbHeight() * 0.6D, 0.0D).subtract(position()).normalize();
    }

    /** Whether a player strikes it in this moment. Then it belongs to them, and flies where they look. */
    private boolean strikeBack() {
        for (Player player : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(ARM))) {
            if (player.isSpectator() || !EntityCompat.isSwinging(player)
                || EntityCompat.swingProgress(player, 1.0F) > 0.6F) continue;
            Vec3 toShard = position().subtract(player.getEyePosition());
            if (toShard.length() > ARM || toShard.normalize().dot(player.getLookAngle()) < AIM) continue;
            way = player.getLookAngle();
            returned = true;
            setOwner(player);
            Blows.sound(this, "block.amethyst_cluster.break", 1.5F, 0.8F);
            Blows.sound(this, "entity.player.attack.strong", 1.0F, 1.2F);
            Blows.cloud(this, ParticleTypes.CRIT, position(), 10, 0.2D, 0.3D);
            return true;
        }
        return false;
    }

    /** Where the gate is, or null before the first tick. */
    @Nullable
    public Vec3 gate() {
        return gate;
    }

    /** While the gate opens there is nothing yet that could hit anybody. */
    @Override
    protected boolean spares(Entity other) {
        return tickCount <= OPENING || other == getOwner()
            || !returned && other instanceof LivingEntity living && CreatureKinds.isEldritch(living);
    }

    @Override
    protected void onHit(HitResult result) {
        if (tickCount <= OPENING) return;
        super.onHit(result);
        if (!level().isClientSide()) shatter();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (level().isClientSide()) return;
        result.getEntity().hurt(damageSources().thrown(this, getOwner()), returned ? damage * RETURNED : damage);
    }

    private void shatter() {
        Blows.sound(this, "block.amethyst_block.break", 1.2F, 0.6F);
        Blows.shards(this, "minecraft:amethyst_block", position(), 12, 0.15D);
    }
}
