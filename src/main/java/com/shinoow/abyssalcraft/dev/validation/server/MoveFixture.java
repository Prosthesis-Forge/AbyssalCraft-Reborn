package com.shinoow.abyssalcraft.dev.validation.server;

import com.shinoow.abyssalcraft.content.creature.move.Move;
import com.shinoow.abyssalcraft.content.creature.move.Moves;
import com.shinoow.abyssalcraft.content.creature.move.Performer;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.core.ModInfo;
import com.shinoow.abyssalcraft.platform.entity.CreatureAnimations;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

/** Lets every creature make each of its moves against somebody who stands still: it has to end in time and to hurt. */
public final class MoveFixture extends StageFixture {

    /** How long shots and marks on the ground may still strike after a move is over. */
    private static final int AFTERMATH = 60;
    private static final double FARTHEST = 10.0D;

    private final List<String> failures = new ArrayList<>();
    private int moves;

    private MoveFixture(ServerLevel level) {
        super(level);
    }

    public static void run(ServerLevel level) {
        MoveFixture fixture = new MoveFixture(level);
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            if (!EntityType.getKey(type).getNamespace().equals(ModInfo.MOD_ID)
                || !(MobSpawnCompat.create(type, level) instanceof Performer performer)) continue;
            for (int index = 0; index < performer.moves().all().size(); index++) {
                int move = index;
                fixture.clean(() -> fixture.move(type, move));
            }
        }
        if (!fixture.failures.isEmpty()) throw new IllegalStateException("RR_MOVE_FAIL " + String.join("; ", fixture.failures));
        System.out.println("RR_MOVES_OK " + fixture.moves);
    }

    @SuppressWarnings("unchecked")
    private void move(EntityType<?> type, int index) {
        Mob creature = add((EntityType<? extends Mob>) type, pos.west(6));
        Mob victim = add(EntityType.IRON_GOLEM, pos);
        victim.setNoAi(true);
        Move move = ((Performer) creature).moves().all().get(index);
        double away = Math.min(move.usualDistance(), FARTHEST);
        victim.setPos(creature.getX() + away + (creature.getBbWidth() + victim.getBbWidth()) / 2.0D, victim.getY(), creature.getZ());
        face(creature, -90.0F);
        creature.setTarget(victim);
        String name = EntityType.getKey(type).getPath() + " " + move.animation();
        try {
            perform(creature, victim, move, name);
        } catch (RuntimeException failure) {
            failures.add(name + " fails with " + failure);
        }
        moves++;
    }

    private void perform(Mob creature, Mob victim, Move move, String name) {
        Moves moves = ((Performer) creature).moves();
        moves.start(move);
        if (move.isEndless()) {
            tick(creature, 40);
            return;
        }
        int ticks = 0;
        // It may choose the same move again at once, which has another cue.
        CreatureAnimations.Cue cue = moves.cue();
        while (cue.equals(moves.cue()) && !creature.isRemoved()) {
            if (++ticks > move.length() + 2) {
                failures.add(name + " does not end");
                return;
            }
            tick(creature, 1);
            tickOthers(creature);
        }
        for (int tick = 0; tick < AFTERMATH && !isHurt(victim); tick++) tickOthers(creature);
        if (!move.isHarmless() && !isHurt(victim)) {
            failures.add(name + " does not hurt, " + Reach.gap(creature, victim) + " away at the end");
        }
    }

    private static boolean isHurt(LivingEntity victim) {
        return victim.getHealth() < victim.getMaxHealth();
    }

    private void tickOthers(Mob creature) {
        for (Entity other : level.getEntities(creature, new AABB(pos).inflate(40.0D, 24.0D, 40.0D))) tick(other, 1);
    }

    private static void face(Mob creature, float yaw) {
        creature.setYRot(yaw);
        creature.yBodyRot = creature.yBodyRotO = yaw;
        creature.setYHeadRot(yaw);
    }
}
