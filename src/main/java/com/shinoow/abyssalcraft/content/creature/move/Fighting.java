package com.shinoow.abyssalcraft.content.creature.move;

import com.shinoow.abyssalcraft.platform.entity.ChaseGoal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;

import java.util.EnumSet;

/** The goals of a creature that fights with moves. They take the place of the melee goal of the game. */
public final class Fighting {

    private Fighting() {}

    /**
     * Lets a creature run after its target and choose its moves.
     *
     * @param speed how fast it runs, compared to its usual speed
     */
    public static <T extends PathfinderMob & Performer> void begin(T creature, GoalSelector goals, double speed) {
        stand(creature, goals);
        goals.addGoal(2, new ChaseGoal(creature, speed));
    }

    /** Lets a creature choose its moves that has its own way to get around. */
    public static <T extends Mob & Performer> void stand(T creature, GoalSelector goals) {
        goals.addGoal(1, new Stand<>(creature));
        goals.addGoal(1, new Choose<>(creature));
    }

    /** During a move the body faces where the creature strikes. Usually it only follows the head when that has turned far. */
    public static BodyRotationControl bodyControl(Mob creature) {
        return new BodyRotationControl(creature) {
            @Override
            public void clientTick() {
                if (creature instanceof Performer performer && performer.moves() != null && performer.moves().holdsStill()) {
                    creature.yBodyRot = Body.approach(creature.yBodyRot, creature.getYRot(), 25.0F);
                } else {
                    super.clientTick();
                }
            }
        };
    }

    /** Begins a move as soon as one is possible. */
    private static final class Choose<T extends Mob & Performer> extends Goal {

        private final T creature;
        private Move chosen;

        private Choose(T creature) {
            this.creature = creature;
        }

        @Override
        public boolean canUse() {
            LivingEntity target = creature.getTarget();
            chosen = target == null || !target.isAlive() ? null : creature.moves().choose(target);
            return chosen != null;
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void start() {
            creature.moves().start(chosen);
        }
    }

    /** Keeps the creature from doing anything else during a move, and turns it to its target. */
    private static final class Stand<T extends Mob & Performer> extends Goal {

        private final T creature;

        private Stand(T creature) {
            this.creature = creature;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            Move move = creature.moves().current();
            return move != null && move.rooted && !move.endless;
        }

        @Override
        public void start() {
            creature.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            Move move = creature.moves().current();
            LivingEntity target = creature.getTarget();
            if (move == null || target == null) return;
            switch (creature.moves().phase()) {
                case WINDING_UP -> Body.turn(creature, target, move.turnWindingUp);
                case ACTING -> Body.turn(creature, target, move.turnActing);
                default -> {}
            }
        }
    }
}
