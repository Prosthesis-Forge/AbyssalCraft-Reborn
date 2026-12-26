package com.shinoow.abyssalcraft.content.creature.demon;

import com.shinoow.abyssalcraft.content.creature.misc.Omen;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Scrapes the ground, lowers its head and runs down whatever stands in a straight line before it. Whoever steps aside
 * lets it run on, best of all into a wall.
 */
public final class DemonCow extends DemonAnimal {

    private static final String TOSS = "attack.toss";
    private static final String STUN = "misc.stun";
    private static final int SCRAPE = 24;
    private static final int CHARGE = 18;
    /** The tick of the scraping from which on it no longer turns to its target. */
    private static final int AIMED = 14;
    /** In blocks per tick. */
    private static final double SPEED = 0.55D;
    private static final int LANE_COLOR = 0xB184FF;

    private final List<Omen> lane = new ArrayList<>();

    public DemonCow(EntityType<? extends Monster> type, Level level) {
        super(type, level, AnimalKind.COW, 56);
        moves().add("attack.butt").lasts(9, 2, 10).reach(1.0D).turning(20.0F, 0.0F)
            .hits(() -> {
                Blows.sound(this, "entity.goat.ram_impact", 0.8F, 0.7F);
                Blows.strikeTarget(this, 1.7D, 1.0F);
            });
        moves().add("attack.charge").lasts(SCRAPE, CHARGE, 16).cooldown(140).reach(3.0D, 9.0D).turning(0.0F, 0.0F)
            .when(target -> onGround() && Math.abs(target.getY() - getY()) < 1.5D)
            .windingUp(this::scrape).acting(this::charge).onEnd(this::clearLane);
        moves().add(TOSS).lasts(0, 4, 22).onCommand();
        moves().add(STUN).lasts(0, 0, 40).onCommand();
    }

    private void scrape(int tick) {
        LivingEntity target = getTarget();
        if (tick < AIMED && target != null) Body.turn(this, target, 14.0F);
        if (tick == 2) Blows.sound(this, "entity.goat.screaming.prepare_ram", 1.0F, 0.4F);
        if (tick % 6 == 4 && tick < 18) {
            Blows.sound(this, "block.gravel.break", 0.8F, 0.6F);
            Blows.crumbs(this, Reach.before(this, 0.4D), 10);
        }
        if (tick != AIMED || !(level() instanceof ServerLevel server)) return;
        for (int step = 1; step <= 4; step++) {
            double way = step * CHARGE * SPEED / 4.0D;
            lane.add(Omen.mark(server, Reach.before(this, way), 0.8D, SCRAPE - AIMED + (int) (way / SPEED), LANE_COLOR));
        }
    }

    private void charge(int tick) {
        List<LivingEntity> victims = Reach.ahead(this, 0.6D, 110.0D);
        if (!victims.isEmpty()) {
            boolean tossed = false;
            for (LivingEntity victim : victims) {
                if (!Blows.strike(this, victim, 1.5F)) continue;
                Body.knock(victim, position(), 0.6D, 0.75D);
                tossed = true;
            }
            Blows.sound(this, "entity.goat.ram_impact", 1.4F, 0.5F);
            moves().start(tossed ? TOSS : STUN);
        } else if (horizontalCollision && tick > 1) {
            Blows.sound(this, "entity.zombie.attack_wooden_door", 0.8F, 0.5F);
            Blows.crumbs(this, Reach.before(this, 0.6D), 20);
            moves().start(STUN);
        } else {
            Body.lunge(this, SPEED, getDeltaMovement().y);
            if (tick % 3 != 0) return;
            Blows.sound(this, "entity.horse.gallop", 0.9F, 0.6F);
            Blows.crumbs(this, position(), 6);
        }
    }

    private void clearLane() {
        lane.forEach(Omen::discard);
        lane.clear();
    }

    /** It grazes, but what it chews is dust. */
    @Override
    protected void showHabit(int tick) {
        if (tick < 12 || tick > 32 || tick % 6 != 0) return;
        Blows.sound(this, "entity.generic.eat", 0.5F, 0.5F);
        Blows.crumbs(this, Reach.before(this, 0.9D), 5);
    }
}
