package com.shinoow.abyssalcraft.content.creature.move;

import net.minecraft.world.entity.LivingEntity;

import java.util.function.Predicate;

/**
 * Something that a creature does with its whole body: it winds up, acts and recovers. All times are in ticks. Whoever
 * faces it can see the move coming, get out of its way, and strike back while the creature recovers.
 *
 * <p>The name of a move is that of its animation, which should reach the hit at the end of the winding up.
 */
public final class Move {

    /** What a move does in a tick of one of its phases, counted from 0. */
    @FunctionalInterface
    public interface Step {
        void run(int tick);
    }

    private static final Step NOTHING = tick -> {};

    final String animation;
    int windUp = 8;
    int active = 1;
    int recovery = 8;
    boolean endless;
    int cooldown;
    double nearest;
    double farthest = 1.5D;
    int weight = 10;
    boolean rooted = true;
    boolean needsSight = true;
    boolean harmless;
    float turnWindingUp = 20.0F;
    float turnActing;
    float breakingPoint;
    Predicate<LivingEntity> condition = target -> true;
    Runnable started = () -> {};
    Step windingUp = NOTHING;
    Step acting = NOTHING;
    Runnable ended = () -> {};
    Runnable broken = () -> {};
    /** The age of the creature at which it can make the move again. */
    int readyAt;

    Move(String animation) {
        this.animation = animation;
    }

    public String animation() {
        return animation;
    }

    /** How long the three phases last. */
    public Move lasts(int windUp, int active, int recovery) {
        this.windUp = windUp;
        this.active = active;
        this.recovery = recovery;
        return this;
    }

    /** The move is a state, such as sleeping. It loops its animation until something else begins. */
    public Move lastsUntilStopped() {
        endless = true;
        return onCommand();
    }

    /** How long the creature waits after the move before it does the same again. */
    public Move cooldown(int ticks) {
        cooldown = ticks;
        return this;
    }

    /** How far the target may be away. The distance is that between the two bodies, not between their middles. */
    public Move reach(double farthest) {
        return reach(0.0D, farthest);
    }

    public Move reach(double nearest, double farthest) {
        this.nearest = nearest;
        this.farthest = farthest;
        return this;
    }

    /** Something else that has to be true of the target or the creature. */
    public Move when(Predicate<LivingEntity> condition) {
        this.condition = condition;
        return this;
    }

    /** How likely the creature chooses this move, if it could make several. The usual weight is 10. */
    public Move weight(int weight) {
        this.weight = weight;
        return this;
    }

    /** The creature never chooses the move by itself. Its code starts it with {@link Moves#start}. */
    public Move onCommand() {
        return weight(0);
    }

    /** The creature goes on walking while it makes the move. Otherwise it stands still, or flies as the move throws it. */
    public Move whileWalking() {
        rooted = false;
        return this;
    }

    /** The target may be behind a wall. */
    public Move throughWalls() {
        needsSight = false;
        return this;
    }

    /**
     * How many degrees the creature turns towards its target in a tick. A creature that hardly turns while it acts can be
     * sidestepped.
     */
    public Move turning(float windingUp, float acting) {
        turnWindingUp = windingUp;
        turnActing = acting;
        return this;
    }

    /** So much damage during the winding up breaks the move off. */
    public Move breaksAt(float damage, Runnable broken) {
        breakingPoint = damage;
        this.broken = broken;
        return this;
    }

    /** Marks a move that is not meant to hurt its target, for the tests. */
    public Move harmless() {
        harmless = true;
        return this;
    }

    public Move onStart(Runnable started) {
        this.started = started;
        return this;
    }

    /** Runs in every tick of the winding up. */
    public Move windingUp(Step step) {
        windingUp = step;
        return this;
    }

    /** Runs in every tick in which the creature acts. */
    public Move acting(Step step) {
        acting = step;
        return this;
    }

    /** Runs once, when the winding up is over. */
    public Move hits(Runnable hit) {
        return acting(tick -> {
            if (tick == 0) hit.run();
        });
    }

    /** Runs when the move is over, however it ended. */
    public Move onEnd(Runnable ended) {
        this.ended = ended;
        return this;
    }

    public int length() {
        return windUp + active + recovery;
    }

    public int windUp() {
        return windUp;
    }

    public int active() {
        return active;
    }

    /** The middle of the distances that the move is made for. */
    public double usualDistance() {
        return (nearest + farthest) / 2.0D;
    }

    public boolean isEndless() {
        return endless;
    }

    /** Whether a target in the usual distance stays unhurt. */
    public boolean isHarmless() {
        return harmless || weight == 0;
    }
}
