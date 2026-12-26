package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.core.save.DataReader;
import com.shinoow.abyssalcraft.core.save.DataWriter;
import com.shinoow.abyssalcraft.platform.world.LevelCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.Arrays;

/**
 * How Asorah gets from place to place. Her ways are calculated, and no block stops her: she keeps above the ground by
 * herself, stays around the place where somebody has called her, and flies in smaller circles between walls and lower
 * under a roof.
 */
final class DragonFlightController {

    static final double WIDE = 22.0D;
    private static final double NARROW = 8.0D;
    /** How far from her home the middle of her circles may be, and how much farther she strikes. */
    private static final double LEASH = 26.0D;
    private static final double GRASP = 24.0D;

    private static final double CRUISING = 0.75D;
    private static final double CLIMBING = 0.45D;
    private static final float TURNING = 3.6F;
    /** Her legs and her tail hang so far down. */
    private static final double CLEARANCE = 3.5D;
    private static final double LOWEST = 2.2D;
    /** The room that she needs above her place. */
    private static final double HEADROOM = 5.0D;
    private static final double LOW_ROOF = 11.0D;

    /** The way of a foot in {@code move.walk} during the time that it stands on the ground. */
    private static final double WALKING = 0.11D;
    private static final float WALK_TURNING = 3.0F;
    private static final double STEP = 2.5D;
    /** Where her feet stand, from her middle. */
    private static final double FOOT_AHEAD = 3.0D;
    private static final double FOOT_ASIDE = 1.8D;

    private static final double GRAVITY = 0.08D;
    private static final double FASTEST_FALL = 1.3D;
    private static final int SEARCH = 40;
    private static final double NOTHING = Double.NEGATIVE_INFINITY;

    private final DragonBoss dragon;
    private Vec3 speed = Vec3.ZERO;
    /** Where somebody has called her. */
    @Nullable
    private Vec3 home;
    private double room = WIDE;
    private double roof = Double.MAX_VALUE;
    private boolean blocked;

    DragonFlightController(DragonBoss dragon) {
        this.dragon = dragon;
    }

    void save(DataWriter out) {
        if (home == null) return;
        out.putDouble("DragonTargetX", home.x);
        out.putDouble("DragonTargetY", home.y);
        out.putDouble("DragonTargetZ", home.z);
    }

    void load(DataReader in) {
        if (!in.has("DragonTargetX")) return;
        home = new Vec3(in.getDouble("DragonTargetX", dragon.getX()), in.getDouble("DragonTargetY", dragon.getY()),
            in.getDouble("DragonTargetZ", dragon.getZ()));
        // Before she had a home, she has saved a place somewhere far away here.
        if (home.distanceTo(dragon.position()) > LEASH + GRASP) home = null;
    }

    // ---------------------------------------------------------------- places

    Vec3 home() {
        if (home == null) {
            double ground = search(dragon.getX(), dragon.getZ());
            home = new Vec3(dragon.getX(), ground == NOTHING ? dragon.getY() : ground, dragon.getZ());
        }
        return home;
    }

    double fromHome() {
        return home().subtract(dragon.position()).horizontalDistance();
    }

    /** Whether somebody is so close to her home that she fights for it. */
    boolean guards(LivingEntity other) {
        return home().subtract(other.position()).horizontalDistance() < LEASH + GRASP;
    }

    /** The place, or the one nearest to it that is not too far from her home. */
    Vec3 leashed(Vec3 place) {
        Vec3 way = place.subtract(home()).multiply(1.0D, 0.0D, 1.0D);
        double distance = way.length();
        return distance <= LEASH ? place : place.subtract(way.scale(1.0D - LEASH / distance));
    }

    /** The height of the ground or the water under her at a place. Where there is none, it is a bit below her home. */
    double floor(double x, double z) {
        double ground = search(x, z);
        return ground == NOTHING ? home().y - 3.0D : ground;
    }

    private double floor(Vec3 place) {
        return floor(place.x, place.z);
    }

    /** The first firm thing under her at a place. */
    private double search(double x, double z) {
        Level level = dragon.level();
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(Mth.floor(x), Math.min(top, dragon.getBlockY() + 1),
            Mth.floor(z));
        if (isFirm(level, pos)) {
            // The place is within a hill or a pillar, so its top counts.
            for (int step = 0; step < SEARCH && isFirm(level, pos); step++) pos.move(Direction.UP);
            return pos.getY();
        }
        for (int step = 0; step < SEARCH && pos.getY() > LevelCompat.bottom(level); step++) {
            pos.move(Direction.DOWN);
            if (!isFirm(level, pos)) continue;
            VoxelShape shape = level.getBlockState(pos).getCollisionShape(level, pos);
            return pos.getY() + (shape.isEmpty() ? 1.0D : shape.max(Direction.Axis.Y));
        }
        return NOTHING;
    }

    private static boolean isFirm(Level level, BlockPos pos) {
        return !level.getFluidState(pos).isEmpty() || !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    /** Whether she can come down at a place: it is level and dry, and there is neither a roof nor a wall in the way. */
    boolean isOpen(Vec3 place) {
        if (Math.abs(floor(place) - place.y) > STEP) return false;
        if (!dragon.level().getFluidState(BlockPos.containing(place).above()).isEmpty()) return false;
        Vec3 chest = place.add(0.0D, STEP, 0.0D);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            Vec3 way = new Vec3(side.getStepX(), 0.0D, side.getStepZ()).scale(4.0D);
            if (Math.abs(Reach.onGround(dragon.level(), place.add(way)).y - place.y) > STEP
                || clip(chest, chest.add(way)).getType() != HitResult.Type.MISS) return false;
        }
        return true;
    }

    /** Looks from time to time how much room there is around the middle of her circles. */
    void survey(Vec3 middle) {
        if (dragon.tickCount % 40 != 0) return;
        roof = NOTHING;
        // A tree is no roof, so the highest of several places counts.
        for (int index = 0; index < 5; index++) {
            Vec3 place = index == 4 ? middle : middle.add(aside(index * 90.0D, 10.0D));
            Vec3 from = new Vec3(place.x, floor(place) + 2.0D, place.z);
            BlockHitResult above = clip(from, from.add(0.0D, SEARCH, 0.0D));
            roof = Math.max(roof, above.getType() == HitResult.Type.MISS ? Double.MAX_VALUE : above.getLocation().y);
        }
        Vec3 eye = new Vec3(middle.x, Math.min(Math.max(middle.y, floor(middle)) + 8.0D, roof - 3.0D), middle.z);
        double[] ways = new double[8];
        for (int index = 0; index < ways.length; index++) {
            BlockHitResult wall = clip(eye, eye.add(aside(index * 45.0D, WIDE + HEADROOM)));
            ways[index] = wall.getLocation().distanceTo(eye);
        }
        Arrays.sort(ways);
        // One or two pillars are not a wall yet.
        room = Mth.clamp(ways[2] - HEADROOM, NARROW, WIDE);
    }

    boolean isBehind(LivingEntity target) {
        return Reach.isBehind(dragon, target.position(), 100.0D);
    }

    boolean isUnderLowRoof() {
        return roof < dragon.getY() + LOW_ROOF && dragon.isGrounded();
    }

    private static Vec3 aside(double degrees, double distance) {
        return Vec3.directionFromRotation(0.0F, (float) degrees).scale(distance);
    }

    private BlockHitResult clip(Vec3 from, Vec3 to) {
        return dragon.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, dragon));
    }

    // ---------------------------------------------------------------- in the air

    /** Takes her along with the speed that one of the other methods has calculated. */
    void go() {
        dragon.setDeltaMovement(speed);
    }

    /** Flies around a place. Between walls the circle is smaller, and she is slower. */
    void circle(Vec3 middle, double radius, double height) {
        radius = Math.min(radius, room);
        Vec3 from = dragon.position().subtract(middle);
        Vec3 ahead = Body.facing(dragon);
        // She goes around as she flies already.
        double side = from.x * ahead.z - from.z * ahead.x < 0.0D ? -1.0D : 1.0D;
        double angle = Math.atan2(from.z, from.x) + side * 0.7D;
        Vec3 goal = new Vec3(middle.x + Math.cos(angle) * radius, middle.y, middle.z + Math.sin(angle) * radius);
        face(goal, TURNING);
        ahead = Body.facing(dragon);
        double ground = Math.max(floor(dragon.position()), Math.max(floor(dragon.position().add(ahead.scale(7.0D))),
            floor(dragon.position().add(ahead.scale(14.0D)))));
        rush(ahead.scale(Math.min(CRUISING, radius * 0.05D)),
            Math.max(Math.min(Math.max(middle.y, ground) + height, roof - HEADROOM), ground + CLEARANCE), 0.12D);
    }

    /** Flies home and comes down there. Returns whether she stands on the ground. */
    boolean alight() {
        Vec3 way = home().subtract(dragon.position()).multiply(1.0D, 0.0D, 1.0D);
        double distance = way.length();
        double ground = floor(dragon.position());
        if (distance < 1.5D && dragon.getY() < ground + 0.6D) return true;
        if (distance > 3.0D) face(home, TURNING);
        rush(distance < 0.2D ? Vec3.ZERO : way.normalize().scale(Math.min(distance * 0.05D, CRUISING)),
            ground + (distance > 3.0D ? Math.min(distance, 10.0D) : 0.0D), 0.15D);
        return false;
    }

    /** Stays where she is, so high above the ground, and looks at a place. */
    void hover(double height, @Nullable Vec3 look, float agility) {
        if (look != null) face(look, agility);
        rush(Vec3.ZERO, Math.min(floor(dragon.position()) + height, Math.max(roof - HEADROOM, floor(dragon.position()))), 0.15D);
    }

    private void rush(Vec3 way, double height, double thrust) {
        double climb = Mth.clamp((height - dragon.getY()) * 0.08D, -CLIMBING, CLIMBING);
        speed = speed.lerp(new Vec3(way.x, climb, way.z), thrust);
    }

    /**
     * Flies so that she is at a place after exactly so many ticks and has a certain speed there. Called again in every tick,
     * it leads along one smooth curve, even if the place moves.
     */
    void approach(Vec3 goal, Vec3 arriving, int ticks) {
        double s = 1.0D / Math.max(ticks, 1);
        double left = (s - 1.0D) * (s - 1.0D);
        Vec3 next = dragon.position().scale(left * (1.0D + 2.0D * s)).add(speed.scale(left * s * ticks))
            .add(goal.scale(s * s * (3.0D - 2.0D * s))).add(arriving.scale(s * s * (s - 1.0D) * ticks));
        follow(next);
    }

    /** Is at a place in the next tick, or above it if the ground is higher. */
    void follow(Vec3 next) {
        double lowest = floor(next) + LOWEST;
        // Even out of a deep pit she climbs no faster than this.
        double y = next.y >= lowest ? next.y : Math.min(lowest, Math.max(next.y, dragon.getY() + 1.0D));
        speed = new Vec3(next.x, y, next.z).subtract(dragon.position());
    }

    /** Is at a place in the next tick, even on the ground. */
    void touchDown(Vec3 next) {
        speed = next.subtract(dragon.position());
    }

    void face(Vec3 place, float agility) {
        Vec3 way = place.subtract(dragon.position());
        if (way.horizontalDistanceSqr() < 0.25D) return;
        float wanted = (float) (Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG) - 90.0F;
        float yaw = dragon.getYRot() + Mth.clamp(Mth.wrapDegrees(wanted - dragon.getYRot()), -agility, agility);
        dragon.setYRot(yaw);
        dragon.setYHeadRot(yaw);
        dragon.yBodyRot = yaw;
    }

    // ---------------------------------------------------------------- on the ground

    /** Falls as a stone does. Returns whether she lies on the ground. */
    boolean fall() {
        double ground = floor(dragon.position());
        speed = new Vec3(speed.x * 0.95D, Math.max(Math.max(speed.y - GRAVITY, -FASTEST_FALL), ground - dragon.getY()),
            speed.z * 0.95D);
        return dragon.getY() <= ground + 0.05D;
    }

    /** Stands on her feet, whatever the ground is like, and walks to a place if there is a way. */
    void walk(@Nullable Vec3 goal) {
        Vec3 way = Vec3.ZERO;
        if (goal != null) {
            face(goal, WALK_TURNING);
            if (dragon.tickCount % 8 == 0) blocked = isBlocked();
            Vec3 ahead = Body.facing(dragon);
            Vec3 there = goal.subtract(dragon.position()).multiply(1.0D, 0.0D, 1.0D);
            if (!blocked && there.length() > 1.0D && there.normalize().dot(ahead) > 0.6D) way = ahead.scale(WALKING);
        }
        double up = footing() - dragon.getY();
        speed = new Vec3(way.x, up > 0.0D ? Math.min(up * 0.3D, 0.5D) : Math.max(speed.y - GRAVITY, up),
            way.z);
    }

    /** The height that most of her feet find. */
    private double footing() {
        Vec3 ahead = Body.facing(dragon).scale(FOOT_AHEAD);
        Vec3 aside = new Vec3(-ahead.z, 0.0D, ahead.x).scale(FOOT_ASIDE / FOOT_AHEAD);
        double[] heights = {floor(dragon.position()), floor(dragon.position().add(ahead).add(aside)),
            floor(dragon.position().add(ahead).subtract(aside)), floor(dragon.position().subtract(ahead).add(aside)),
            floor(dragon.position().subtract(ahead).subtract(aside))};
        for (int index = 0; index < heights.length; index++) heights[index] = Math.min(heights[index], dragon.getY() + STEP);
        Arrays.sort(heights);
        return (heights[4] + heights[3] + heights[2]) / 3.0D;
    }

    private boolean isBlocked() {
        Vec3 ahead = Body.facing(dragon);
        Vec3 chest = dragon.position().add(0.0D, STEP + 0.5D, 0.0D);
        return clip(chest, chest.add(ahead.scale(7.0D))).getType() != HitResult.Type.MISS
            || Math.abs(floor(dragon.position().add(ahead.scale(5.0D))) - dragon.getY()) > STEP;
    }
}
