package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Moves;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.content.plague.ACDamageTypes;
import com.shinoow.abyssalcraft.content.plague.EffectHooks;
import com.shinoow.abyssalcraft.content.plague.Infection;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.entity.DamageCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import com.shinoow.abyssalcraft.platform.entity.EntityPartCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.UUID;

/**
 * How the ghost of a dragon flies: in circles above its prey, then in a straight line down to a place that it has marked,
 * and low and slowly for some seconds if it has hit nobody there.
 */
final class MinionFlight {

    /** The ticks from the end of the cry until it strikes. */
    static final int FALL = 13;

    /** The ticks that one beat of the wings takes in the flight animation. */
    private static final int WINGBEAT = 32;
    private static final double CIRCLE = 10.0D;
    private static final double HEIGHT = 8.0D;
    /** How high it circles while something hides its prey, such as the roof of a cave. */
    private static final double SEARCHING = 3.0D;
    private static final double CRUISING = 0.42D;
    private static final double HURRYING = 0.7D;
    private static final double TIRED = 0.1D;
    private static final double SINKING = 0.45D;
    /** How high its body stays above the ground when it flies low. */
    private static final double LOW = 0.8D;
    /** How far its head is from its middle. */
    private static final double NECK = 3.0D;
    private static final double WINGS = 2.2D;

    private static final double STRIKE_RADIUS = 2.2D;
    /** The tick of the cry at which it has chosen the place. From then on the mark shows it. */
    private static final int MARK = 16;
    private static final int COLOR = 0x5CE0C8;

    private static final int WANDER_TICKS = 300;
    private static final double WANDER_RANGE = 40.0D;
    private static final double SCENT = 150.0D;
    private static final double BOND = 32.0D;

    private final DragonMinion dragon;
    /** The course of the last 64 ticks. The entry of the current tick is at {@link #now}. */
    private final float[] yaws = new float[64];
    private final double[] heights = new double[64];
    private int now = -1;

    private final EntityPartCompat.Part<DragonMinion> head;
    private final EntityPartCompat.Part<DragonMinion> body;
    private final EntityPartCompat.Part<DragonMinion> rightWing;
    private final EntityPartCompat.Part<DragonMinion> leftWing;
    private final EntityPartCompat.Part<?>[] tail;
    private final EntityPartCompat.Part<?>[] parts;

    private Vec3 speed = Vec3.ZERO;
    /** What it circles about while it has no target. */
    private Vec3 post = Vec3.ZERO;
    private int circling;
    private Vec3 mark = Vec3.ZERO;
    @Nullable
    private Omen omen;
    private boolean missed;
    @Nullable
    private UUID healingPartner;

    MinionFlight(DragonMinion dragon) {
        this.dragon = dragon;
        head = new EntityPartCompat.Part<>(dragon, "head", 1.5F, 1.5F);
        body = new EntityPartCompat.Part<>(dragon, "body", 2.5F, 1.5F);
        rightWing = new EntityPartCompat.Part<>(dragon, "wing_1", 2.0F, 1.0F);
        leftWing = new EntityPartCompat.Part<>(dragon, "wing_2", 2.0F, 1.0F);
        tail = new EntityPartCompat.Part<?>[] {
            new EntityPartCompat.Part<>(dragon, "tail_1", 1.0F, 1.0F),
            new EntityPartCompat.Part<>(dragon, "tail_2", 1.0F, 1.0F),
            new EntityPartCompat.Part<>(dragon, "tail_3", 1.0F, 1.0F)
        };
        parts = new EntityPartCompat.Part<?>[] { head, body, tail[0], tail[1], tail[2], rightWing, leftWing };
        dragon.setNoGravity(true);
    }

    EntityPartCompat.Part<?>[] parts() {
        return parts;
    }

    boolean isHead(EntityPartCompat.Part<?> part) {
        return part == head;
    }

    void save(DataWriter out) {
        out.putDouble("DragonTargetX", post.x);
        out.putDouble("DragonTargetY", post.y);
        out.putDouble("DragonTargetZ", post.z);
        out.putUuid("HealingPartner", healingPartner);
    }

    void load(DataReader in) {
        post = new Vec3(in.getDouble("DragonTargetX", dragon.getX()), in.getDouble("DragonTargetY", dragon.getY()),
            in.getDouble("DragonTargetZ", dragon.getZ()));
        healingPartner = in.getUuid("HealingPartner");
    }

    // ---------------------------------------------------------------- the course

    private void record() {
        if (now < 0) {
            Arrays.fill(yaws, dragon.getYRot());
            Arrays.fill(heights, dragon.getY());
        }
        now = now + 1 & 63;
        yaws[now] = dragon.getYRot();
        heights[now] = dragon.getY();
    }

    /** Where it faced some ticks before the last one. A partial tick of 1 leads to the tick after that. */
    float pastYaw(int ticks, float partialTick) {
        return now < 0 ? dragon.getYRot() : Mth.rotLerp(partialTick, yaws[now - ticks - 1 & 63], yaws[now - ticks & 63]);
    }

    double pastY(int ticks, float partialTick) {
        return now < 0 ? dragon.getY() : Mth.lerp(partialTick, heights[now - ticks - 1 & 63], heights[now - ticks & 63]);
    }

    void tick() {
        record();
        if (dragon.isAlive()) {
            if (dragon.level().isClientSide()) {
                if (dragon.tickCount % WINGBEAT == 0) flap();
            } else {
                steer();
                if (dragon.tickCount % 10 == 0) heal();
                if (dragon.tickCount % 2 == 0 && dragon.hurtTime == 0) touch();
            }
        }
        moveParts();
    }

    private void flap() {
        dragon.level().playLocalSound(dragon.getX(), dragon.getY(), dragon.getZ(), SoundEvents.ENDER_DRAGON_FLAP,
            dragon.getSoundSource(), 3.0F, 1.1F + dragon.getRandom().nextFloat() * 0.3F, false);
    }

    private void steer() {
        LivingEntity target = dragon.getTarget();
        if (dragon.isDiving()) {
            // The fall itself is a part of the move.
            if (dragon.moves().phase() != Moves.Phase.ACTING) hover(mark, 8.0F);
        } else if (dragon.isTired()) {
            flyLow(target);
        } else if (dragon.moves().current() != null) {
            hover(target == null ? null : target.position(), 10.0F);
        } else {
            circling++;
            circle(target);
        }
        dragon.setDeltaMovement(speed);
    }

    /** Stays where it is and looks at a place. */
    private void hover(@Nullable Vec3 place, float agility) {
        speed = speed.scale(0.85D);
        if (place != null && place != Vec3.ZERO) face(place.subtract(dragon.position()), agility);
    }

    private void circle(@Nullable LivingEntity target) {
        if (target == null) wander();
        Vec3 middle = target == null ? post : target.position();
        double angle = Math.atan2(dragon.getZ() - middle.z, dragon.getX() - middle.x) + 0.6D;
        double x = middle.x + Math.cos(angle) * CIRCLE;
        double z = middle.z + Math.sin(angle) * CIRCLE;
        double ground = dragon.level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
        // Without prey it stays above the ground. Prey in a cave is followed there, as nothing is solid for a ghost.
        double y = target == null ? Math.max(middle.y, ground) + HEIGHT
            : middle.y + (dragon.getSensing().hasLineOfSight(target) ? HEIGHT : SEARCHING);
        Vec3 goal = new Vec3(x, y, z);
        // Whoever runs from it does not get away so easily.
        flyTo(goal, Mth.clamp(goal.distanceTo(dragon.position()) * 0.05D, CRUISING, HURRYING), 0.1D);
        face(speed, 6.0F);
    }

    private void flyLow(@Nullable LivingEntity target) {
        Vec3 ahead = target == null ? Body.facing(dragon)
            : target.position().subtract(dragon.position()).multiply(1.0D, 0.0D, 1.0D);
        double way = target == null ? 1.0D : Mth.clamp(ahead.length() - NECK - 1.5D, -0.5D, 1.0D);
        Vec3 goal = dragon.position().add(ahead.normalize().scale(way * 4.0D));
        Vec3 below = dragon.position().add(0.0D, -1.0D, 0.0D);
        Vec3 ground = Reach.onGround(dragon.level(), below);
        // Where there is no ground nearby it sinks fast: somebody has shot it down from high above.
        double sinking = Mth.clamp((ground == below ? -4.0D : ground.y + LOW - dragon.getY()) * 0.15D, -SINKING, TIRED);
        double vertical = Mth.lerp(0.25D, speed.y, sinking);
        flyTo(new Vec3(goal.x, dragon.getY(), goal.z), TIRED, 0.12D);
        speed = new Vec3(speed.x, vertical, speed.z);
        face(ahead, 4.0F);
    }

    private void flyTo(Vec3 goal, double fastest, double thrust) {
        Vec3 way = goal.subtract(dragon.position());
        speed = speed.lerp(way.length() > 1.0D ? way.normalize().scale(fastest) : way.scale(fastest), thrust);
    }

    private void face(Vec3 way, float agility) {
        if (way.horizontalDistanceSqr() < 1.0E-4D) return;
        float wanted = (float) (Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG) - 90.0F;
        float yaw = dragon.getYRot() + Mth.clamp(Mth.wrapDegrees(wanted - dragon.getYRot()), -agility, agility);
        dragon.setYRot(yaw);
        dragon.setYHeadRot(yaw);
        dragon.yBodyRot = yaw;
    }

    /** Looks for another place to circle about from time to time: near Asorah, near a player, or anywhere. */
    private void wander() {
        if (post != Vec3.ZERO && dragon.tickCount % WANDER_TICKS != 0) return;
        DragonBoss asorah = partner();
        Player player = dragon.getRandom().nextBoolean() ? dragon.level().getNearestPlayer(dragon, SCENT) : null;
        if (asorah != null) post = asorah.position();
        else if (player != null && !player.isCreative() && !player.isSpectator()) post = player.position();
        else post = dragon.position().add((dragon.getRandom().nextDouble() - 0.5D) * 2.0D * WANDER_RANGE, -HEIGHT,
                (dragon.getRandom().nextDouble() - 0.5D) * 2.0D * WANDER_RANGE);
    }

    /** Whether it has been above its prey for long enough to fall upon it. */
    boolean mayDive() {
        return circling > 50;
    }

    /** After a dive it climbs first, and does not stay on the ground to bite. */
    boolean mayBite() {
        return circling > 30;
    }

    // ---------------------------------------------------------------- the dive

    /** Cries in the air, turns to its prey and marks the place where it will strike. */
    void cry(int tick) {
        LivingEntity target = dragon.getTarget();
        if (tick == 0) {
            mark = Reach.before(dragon, CIRCLE);
            missed = false;
        }
        if (tick == 2) Blows.sound(dragon, "entity.ender_dragon.growl", 2.5F, 1.5F);
        if (target != null && target.isAlive() && tick <= MARK) mark = Reach.onGround(dragon.level(), target.position());
        if (tick == MARK) {
            omen = Omen.mark((ServerLevel) dragon.level(), mark, STRIKE_RADIUS, DragonMinion.CRY - MARK + FALL, COLOR);
        }
    }

    void fall(int tick) {
        if (tick == 0) Blows.sound(dragon, "entity.phantom.swoop", 3.0F, 0.5F);
        if (tick < FALL) {
            // A straight line that ends with the claws on the mark.
            Vec3 end = mark.subtract(Body.facing(dragon)).add(0.0D, 0.5D, 0.0D);
            speed = end.subtract(dragon.position()).scale(1.0D / (FALL - tick));
        } else {
            if (tick == FALL) strike();
            Vec3 glide = Body.facing(dragon).scale(0.35D);
            speed = speed.lerp(new Vec3(glide.x, 0.04D, glide.z), 0.35D);
        }
        dragon.setDeltaMovement(speed);
    }

    private void strike() {
        Blows.sound(dragon, "entity.generic.explode", 0.8F, 1.2F);
        Blows.crack(dragon, mark, STRIKE_RADIUS);
        missed = true;
        for (LivingEntity victim : Reach.near(dragon, mark, STRIKE_RADIUS)) {
            if (isDragon(victim) || !Blows.strike(dragon, victim, 1.0F)) continue;
            missed = false;
            infect(victim);
            Body.knock(victim, dragon.position(), 0.8D, 0.4D);
        }
    }

    /** The dive is over, or somebody has broken it. Returns whether it hit nobody. */
    boolean land() {
        if (omen != null) omen.discard();
        omen = null;
        circling = 0;
        return missed;
    }

    /** Bites whoever is before its head. */
    void bite() {
        Blows.sound(dragon, "entity.phantom.bite", 1.5F, 0.6F);
        Vec3 jaws = dragon.position().add(Body.facing(dragon).scale(NECK + 1.2D));
        for (LivingEntity victim : Reach.near(dragon, jaws, 1.4D)) {
            if (!isDragon(victim) && Blows.strike(dragon, victim, 0.5F)) infect(victim);
        }
    }

    // ---------------------------------------------------------------- its body

    /** Whoever its head touches falls ill. */
    private void touch() {
        boolean hardcore = ACConfig.hardcoreMode.get();
        if (hardcore) {
            push(rightWing.getBoundingBox());
            push(leftWing.getBoundingBox());
        }
        for (LivingEntity victim : others(head.getBoundingBox().inflate(0.25D))) {
            if (EffectHooks.isCoraliumImmune(victim)) continue;
            infect(victim);
            if (hardcore && victim instanceof Player) {
                DamageCompat.hurt(victim, ACDamageTypes.source(dragon, ACDamageTypes.CORALIUM), 1.0F);
            }
        }
    }

    private void infect(LivingEntity victim) {
        if (!EffectHooks.isCoraliumImmune(victim)) Infection.coralium(victim, 200);
    }

    private void push(AABB wing) {
        for (LivingEntity victim : others(wing.inflate(1.0D, 0.5D, 1.0D).move(0.0D, -0.5D, 0.0D))) {
            Vec3 way = victim.position().subtract(body.position());
            double distance = Math.max(0.1D, way.horizontalDistanceSqr());
            EntityCompat.push(victim, way.x / distance * 4.0D, 0.2D, way.z / distance * 4.0D);
        }
    }

    private Iterable<LivingEntity> others(AABB area) {
        return dragon.level().getEntitiesOfClass(LivingEntity.class, area, other -> other != dragon && !isDragon(other));
    }

    private static boolean isDragon(LivingEntity other) {
        return other instanceof DragonBoss || other instanceof DragonMinion;
    }

    private void moveParts() {
        double height = pastY(5, 0.0F);
        // The slope of the body, as the look has it.
        double slope = Mth.clamp((height - pastY(10, 0.0F)) * 10.0D, -45.0D, 45.0D) * Mth.DEG_TO_RAD;
        double level = Math.cos(slope);
        double rise = Math.sin(slope);
        Vec3 ahead = Body.facing(dragon);
        Vec3 aside = new Vec3(-ahead.z, 0.0D, ahead.x);
        place(body, ahead.scale(0.1D), 0.2D);
        place(rightWing, aside.scale(WINGS), 0.8D);
        place(leftWing, aside.scale(-WINGS), 0.8D);
        place(head, ahead.scale(NECK * level), NECK * rise + (dragon.isTired() ? -0.3D : 0.5D));
        for (int index = 0; index < tail.length; index++) {
            double length = 0.1D + (index + 1) * 1.5D;
            double yaw = pastYaw(12 + index * 2, 0.0F) * Mth.DEG_TO_RAD;
            place(tail[index], new Vec3(Math.sin(yaw), 0.0D, -Math.cos(yaw)).scale(length * level), 0.7D - length * rise);
        }
    }

    private void place(EntityPartCompat.Part<?> part, Vec3 offset, double height) {
        part.setPos(dragon.getX() + offset.x, dragon.getY() + height, dragon.getZ() + offset.z);
        part.setYRot(dragon.getYRot());
        part.setXRot(dragon.getXRot());
    }

    // ---------------------------------------------------------------- Asorah

    @Nullable
    private DragonBoss partner() {
        return healingPartner != null && dragon.level() instanceof ServerLevel server
            && server.getEntity(healingPartner) instanceof DragonBoss asorah && asorah.isAlive() ? asorah : null;
    }

    /** Gives its life to Asorah while she is hurt, and does not outlive her. */
    private void heal() {
        DragonBoss asorah = partner();
        if (asorah == null) asorah = nearestBoss();
        if (asorah == null) {
            if (healingPartner != null) dragon.setHealth(0.0F);
            healingPartner = null;
            return;
        }
        healingPartner = asorah.getUUID();
        if (asorah.isTiedTo(dragon) && asorah.getHealth() < asorah.getMaxHealth()) dragon.setHealth(dragon.getHealth() - 1.0F);
    }

    @Nullable
    private DragonBoss nearestBoss() {
        DragonBoss nearest = null;
        for (DragonBoss boss : dragon.level().getEntitiesOfClass(DragonBoss.class, dragon.getBoundingBox().inflate(BOND),
                LivingEntity::isAlive)) {
            if (nearest == null || boss.distanceToSqr(dragon) < nearest.distanceToSqr(dragon)) nearest = boss;
        }
        return nearest;
    }
}
