package com.shinoow.abyssalcraft.content.creature.demon;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;

/** Comes in flocks that circle their prey, and one after the other flies at its face with the claws first. */
public final class DemonChicken extends DemonAnimal {

    private static final String LEAP = "attack.leap";
    private static final String FEATHERS = "minecraft:white_wool";
    /** How far the birds of a flock are apart at most. */
    private static final double FLOCK = 12.0D;
    /** How long the others wait after one has leapt. */
    private static final int TURN = 16;

    private boolean struck;
    private int nextLeap;

    public DemonChicken(EntityType<? extends Monster> type, Level level) {
        super(type, level, AnimalKind.CHICKEN, 60);
        moves().add("attack.peck").lasts(8, 2, 8).reach(0.8D).turning(30.0F, 0.0F)
            .hits(() -> {
                Blows.sound(this, "entity.chicken.hurt", 0.7F, 0.6F);
                Blows.strikeTarget(this, 1.3D, 0.8F);
            });
        moves().add(LEAP).lasts(10, 14, 14).cooldown(50).reach(1.5D, 5.0D).turning(30.0F, 0.0F).weight(20)
            .when(target -> onGround() && tickCount >= nextLeap)
            .onStart(this::crouch).acting(this::fly);
    }

    @Override
    protected void registerAttack() {
        super.registerAttack();
        goalSelector.addGoal(1, new Circle());
        goalSelector.addGoal(5, new StayTogether());
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        // Before the goal of the same kind that every creature has, which does not call the others.
        targetSelector.addGoal(0, new HurtByTargetGoal(this).setAlertOthers());
    }

    private List<DemonChicken> flock() {
        return level().getEntitiesOfClass(DemonChicken.class, getBoundingBox().inflate(FLOCK, 4.0D, FLOCK),
            bird -> bird != this && bird.isAlive());
    }

    private void crouch() {
        struck = false;
        Blows.sound(this, "entity.chicken.hurt", 1.2F, 0.4F);
        for (DemonChicken bird : flock()) {
            if (bird.getTarget() == getTarget()) bird.nextLeap = bird.tickCount + TURN + bird.getRandom().nextInt(8);
        }
    }

    private void fly(int tick) {
        LivingEntity target = getTarget();
        if (tick == 0 && target != null) Body.leap(this, target, 0.42D, 0.6D);
        if (tick % 4 == 0) Blows.sound(this, "entity.parrot.fly", 0.8F, 0.7F);
        if (struck || tick < 2) return;
        for (LivingEntity victim : Reach.ahead(this, 0.6D, 160.0D)) {
            struck = true;
            if (Blows.strike(this, victim, 1.0F)) {
                Blows.shards(this, FEATHERS, victim.getEyePosition(), 8, 0.2D);
                Blows.sound(this, "entity.player.attack.sweep", 0.6F, 1.4F);
            }
            // It pushes itself off from the face.
            Vec3 back = position().subtract(victim.position()).multiply(1.0D, 0.0D, 1.0D).normalize().scale(0.25D);
            EntityCompat.push(this, back.x, 0.3D, back.z);
            return;
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        Vec3 speed = getDeltaMovement();
        if (!onGround() && speed.y < 0.0D) setDeltaMovement(speed.multiply(1.0D, 0.8D, 1.0D));
    }

    /** It pecks at the ground until something cracks, and then its head turns once all the way round. */
    @Override
    protected void showHabit(int tick) {
        if (tick == 6 || tick == 13 || tick == 18) Blows.sound(this, "block.bamboo.hit", 0.4F, 1.4F);
        if (tick == 27 || tick == 35 || tick == 47 || tick == 52) Blows.sound(this, "block.bone_block.break", 0.4F, 1.5F);
    }

    /** Runs around its prey while it waits for its turn. */
    private final class Circle extends Goal {

        private static final double DISTANCE = 3.5D;
        private boolean clockwise;

        private Circle() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = getTarget();
            return moves().current() == null && target != null && target.isAlive() && tickCount < nextLeap
                && distanceToSqr(target) < 49.0D && hasLineOfSight(target);
        }

        @Override
        public void start() {
            clockwise = getRandom().nextBoolean();
        }

        @Override
        public void tick() {
            LivingEntity target = getTarget();
            if (target == null) return;
            getLookControl().setLookAt(target, 60.0F, 40.0F);
            if (!getNavigation().isDone() && getRandom().nextInt(8) != 0) return;
            Vec3 out = position().subtract(target.position()).multiply(1.0D, 0.0D, 1.0D).normalize().scale(DISTANCE);
            Vec3 next = target.position().add(out.yRot(clockwise ? 0.8F : -0.8F));
            if (!getNavigation().moveTo(next.x, next.y, next.z, 1.2D)) clockwise = !clockwise;
        }

        @Override
        public void stop() {
            getNavigation().stop();
        }
    }

    /** Walks to the middle of the flock when it has strayed. */
    private final class StayTogether extends Goal {

        private StayTogether() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (getTarget() != null || moves().current() != null || getRandom().nextInt(reducedTickDelay(60)) != 0) return false;
            Vec3 middle = Vec3.ZERO;
            List<DemonChicken> flock = flock();
            for (DemonChicken bird : flock) middle = middle.add(bird.position().scale(1.0D / flock.size()));
            return !flock.isEmpty() && distanceToSqr(middle) > 16.0D
                && getNavigation().moveTo(middle.x, middle.y, middle.z, 1.0D);
        }

        @Override
        public boolean canContinueToUse() {
            return getTarget() == null && moves().current() == null && !getNavigation().isDone();
        }
    }
}
