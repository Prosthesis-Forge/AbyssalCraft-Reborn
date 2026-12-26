package com.shinoow.abyssalcraft.content.creature.ghoul;

import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;

/** The ghouls of a pack run around their prey to its sides and its back, before they close in. One of them comes from the front. */
final class SurroundGoal extends Goal {

    private static final double PACK = 16.0D;
    private static final double NEAREST = 3.5D;
    private static final double FARTHEST = 14.0D;
    private static final double RING = 4.5D;
    private static final double SPEED = 1.45D;
    private static final int LONGEST = 80;
    private static final int PAUSE = 160;
    /** The places around the prey, in degrees from where it looks. */
    private static final float[] SIDES = {180.0F, 100.0F, -100.0F, 140.0F, -140.0F, 60.0F, -60.0F};

    private final Ghoul ghoul;
    private LivingEntity prey;
    private float side;
    private int ticks;
    private int readyAt;
    private boolean running;

    SurroundGoal(Ghoul ghoul) {
        this.ghoul = ghoul;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    boolean isRunning() {
        return running;
    }

    @Override
    public boolean canUse() {
        prey = ghoul.getTarget();
        if ((ghoul.tickCount + ghoul.getId()) % 10 > 1 || ghoul.tickCount < readyAt || prey == null || ghoul.moves().current() != null) return false;
        double distance = Reach.gap(ghoul, prey);
        if (distance < NEAREST || distance > FARTHEST) return false;
        List<Ghoul> pack = ghoul.level().getEntitiesOfClass(Ghoul.class, ghoul.getBoundingBox().inflate(PACK), other -> other.isAlive() && other.getTarget() == prey);
        pack.sort(Comparator.comparingInt(Entity::getId));
        int place = pack.indexOf(ghoul);
        if (place < 0 || place == pack.size() - 1) return false;
        side = SIDES[place % SIDES.length];
        return true;
    }

    @Override
    public void start() {
        running = true;
        ticks = 0;
        run();
    }

    @Override
    public boolean canContinueToUse() {
        return ticks < LONGEST && prey.isAlive() && ghoul.getTarget() == prey && ghoul.moves().current() == null && ghoul.hurtTime == 0
            && place().distanceToSqr(ghoul.position()) > 2.0D;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        ghoul.getLookControl().setLookAt(prey, 30.0F, 30.0F);
        if (++ticks % 10 == 0) run();
    }

    private void run() {
        Vec3 place = place();
        ghoul.getNavigation().moveTo(place.x, place.y, place.z, SPEED);
    }

    private Vec3 place() {
        Vec3 way = Body.facing(prey).yRot(-side * (float) (Math.PI / 180.0D)).scale(RING);
        return Reach.onGround(ghoul.level(), prey.position().add(way));
    }

    @Override
    public void stop() {
        running = false;
        readyAt = ghoul.tickCount + PAUSE;
        ghoul.getNavigation().stop();
    }
}
