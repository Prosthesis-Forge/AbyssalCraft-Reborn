package com.shinoow.abyssalcraft.content.creature.move;

import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The moves of a creature. It makes one at a time. The server decides and the clients follow: a single synced number
 * tells them which move has begun.
 */
public final class Moves {

    public enum Phase { NONE, WINDING_UP, ACTING, RECOVERING }

    /** The synced number is the place of the move in the list, from 1 on, and above it a count of all moves so far. */
    private static final int PLACES = 64;
    private static final int COUNTS = 1024;

    private final Mob creature;
    private final EntityDataAccessor<Integer> synced;
    private final List<Move> all = new ArrayList<>();
    @Nullable
    private Move current;
    /** How many ticks the current move has lasted. */
    private int time;
    private int count;
    private float damage;
    /** The synced number of the current move. */
    private int seen;
    private boolean posing;

    public Moves(Mob creature, EntityDataAccessor<Integer> synced) {
        this.creature = creature;
        this.synced = synced;
    }

    /** Adds a move to those that the creature knows, on both sides and always in the same order. */
    public Move add(String animation) {
        Move move = new Move(animation);
        all.add(move);
        if (all.size() >= PLACES) throw new IllegalStateException(creature + " knows too many moves");
        return move;
    }

    public List<Move> all() {
        return Collections.unmodifiableList(all);
    }

    @Nullable
    public Move current() {
        return current;
    }

    public boolean is(String animation) {
        return current != null && current.animation.equals(animation);
    }

    /** The ticks since the current move has begun. */
    public float time(float partialTick) {
        return current == null ? 0.0F : time + partialTick;
    }

    /** How far a move has come, from 0 to 1, or 0 if the creature does something else. */
    public float progress(String animation, float partialTick) {
        return is(animation) && !current.endless ? Mth.clamp(time(partialTick) / current.length(), 0.0F, 1.0F) : 0.0F;
    }

    public Phase phase() {
        if (current == null) return Phase.NONE;
        if (current.endless || time < current.windUp) return Phase.WINDING_UP;
        return time < current.windUp + current.active ? Phase.ACTING : Phase.RECOVERING;
    }

    /** Whether the current move keeps the creature from walking and looking where it wants. */
    boolean holdsStill() {
        return current != null && current.rooted;
    }

    /** What the model has to play, or null. */
    @Nullable
    public CreatureAnimations.Cue cue() {
        return current == null ? null : new CreatureAnimations.Cue(current.animation, current.endless, seen);
    }

    /** Begins a move, whatever the creature is doing. Only the server decides about that. */
    public void start(String animation) {
        for (Move move : all) {
            if (!move.animation.equals(animation)) continue;
            start(move);
            return;
        }
        throw new IllegalArgumentException(creature + " does not know " + animation);
    }

    public void start(Move move) {
        if (creature.level().isClientSide()) return;
        stop();
        current = move;
        time = 0;
        damage = 0.0F;
        count = (count + 1) % COUNTS;
        seen = all.indexOf(move) + 1 + count * PLACES;
        creature.getEntityData().set(synced, seen);
        if (move.rooted) creature.getNavigation().stop();
        move.started.run();
    }

    /** Ends the current move at once. */
    public void stop() {
        if (current == null) return;
        Move over = current;
        current = null;
        over.readyAt = creature.tickCount + over.cooldown;
        if (!creature.level().isClientSide()) creature.getEntityData().set(synced, 0);
        over.ended.run();
    }

    /** Runs at the beginning of every tick of the creature, on both sides. */
    public void tick() {
        if (creature.level().isClientSide()) {
            follow();
            return;
        }
        if (current == null) return;
        if (!creature.isAlive()) {
            stop();
            return;
        }
        Move move = current;
        int now = time++;
        if (move.endless || now < move.windUp) move.windingUp.run(now);
        else if (now < move.windUp + move.active) move.acting.run(now - move.windUp);
        else if (now >= move.length()) stop();
    }

    /** Does on a client what the server has begun. */
    private void follow() {
        time++;
        if (posing) return;
        int told = creature.getEntityData().get(synced);
        if (told == seen) return;
        seen = told;
        time = 0;
        int place = told % PLACES;
        current = place == 0 || place > all.size() ? null : all.get(place - 1);
    }

    /** Lets a creature that only stands in a picture begin a move on the client. */
    public void pose(@Nullable Move move) {
        posing = true;
        current = move;
        time = 0;
        seen++;
    }

    /** The creature has lost health. */
    public void hurt(float amount) {
        if (current == null || current.breakingPoint <= 0.0F || phase() != Phase.WINDING_UP) return;
        damage += amount;
        if (damage < current.breakingPoint) return;
        Move over = current;
        stop();
        over.broken.run();
    }

    /** One of the moves that the creature could make against the target now, or null. */
    @Nullable
    Move choose(LivingEntity target) {
        if (current != null) return null;
        double distance = Reach.gap(creature, target);
        int sum = 0;
        Move chosen = null;
        for (Move move : all) {
            if (move.weight <= 0 || creature.tickCount < move.readyAt || distance < move.nearest || distance > move.farthest
                || move.needsSight && !creature.getSensing().hasLineOfSight(target) || !move.condition.test(target)) continue;
            sum += move.weight;
            if (creature.getRandom().nextInt(sum) < move.weight) chosen = move;
        }
        return chosen;
    }
}
