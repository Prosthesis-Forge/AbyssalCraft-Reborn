package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.misc.LifeLink;
import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The ghosts of dragons that give their life to Asorah. Each one is tied to her by a beam of light. If a blow kills one of
 * them or hits it hard, all beams break, and she falls out of the sky.
 */
final class DragonLinks {

    private static final double REACH = 32.0D;
    private static final int MOST = 3;
    private static final int HEALING_PACE = 10;
    /** So much damage in one tick is a hard blow for a minion, which has 30 health. */
    private static final float HARD_BLOW = 6.0F;
    /** A minion loses its life slowly while it gives. If it had no more than this it has died of that. */
    private static final float SPENT = 1.5F;
    /** So many ticks nobody can help her after a link is broken. */
    private static final int LONELY = 400;
    /** How long she waits at least before she calls others. */
    private static final int CALL_COOLDOWN = 1400;

    private static final class Link {

        private final DragonMinion minion;
        private final LifeLink light;
        private float health;

        private Link(DragonMinion minion, LifeLink light) {
            this.minion = minion;
            this.light = light;
            this.health = minion.getHealth();
        }
    }

    private final DragonBoss dragon;
    private final List<Link> links = new ArrayList<>();
    private int lonelyUntil;
    private int callsAt = CALL_COOLDOWN;

    DragonLinks(DragonBoss dragon) {
        this.dragon = dragon;
    }

    /** Whether a minion gives its life to her now. */
    boolean contains(DragonMinion minion) {
        return links.stream().anyMatch(link -> link.minion == minion);
    }

    /** Runs in every tick on the server. Returns whether somebody has broken a link. */
    boolean tick() {
        for (Link link : links) {
            float lost = link.health - link.minion.getHealth();
            if (lost >= HARD_BLOW || link.minion.isDeadOrDying() && link.health > SPENT) {
                cut();
                lonelyUntil = dragon.tickCount + LONELY;
                return true;
            }
            link.health = link.minion.getHealth();
        }
        links.removeIf(link -> {
            boolean over = link.minion.isRemoved() || !link.minion.isAlive() || link.minion.distanceTo(dragon) > REACH * 1.5D;
            if (over) link.light.discard();
            return over;
        });
        if (dragon.tickCount % HEALING_PACE == 0) {
            if (links.size() < MOST && dragon.tickCount >= lonelyUntil) tie();
            if (!links.isEmpty() && dragon.getHealth() < dragon.getMaxHealth()) dragon.heal(0.5F + 0.5F * links.size());
        }
        return false;
    }

    private void tie() {
        List<DragonMinion> free = minions();
        free.removeIf(this::contains);
        free.sort(Comparator.comparingDouble(minion -> minion.distanceToSqr(dragon)));
        for (DragonMinion minion : free) {
            if (links.size() == MOST) return;
            links.add(new Link(minion, LifeLink.tie((ServerLevel) dragon.level(), minion, dragon)));
            Blows.sound(minion, "block.beacon.power_select", 2.0F, 1.4F);
        }
    }

    /** Ends all links without any harm to her. */
    void cut() {
        links.forEach(link -> link.light.discard());
        links.clear();
    }

    private List<DragonMinion> minions() {
        return dragon.level().getEntitiesOfClass(DragonMinion.class, dragon.getBoundingBox().inflate(REACH), LivingEntity::isAlive);
    }

    /** Whether it is time to call new minions, because all others are gone. */
    boolean mayCall() {
        return dragon.phase() > 1 && dragon.tickCount >= callsAt && dragon.getTarget() instanceof Player && minions().isEmpty();
    }

    /** Calls minions out of the air around her, so that there are so many of them. */
    void call(int count) {
        callsAt = dragon.tickCount + CALL_COOLDOWN;
        ServerLevel level = (ServerLevel) dragon.level();
        for (int index = minions().size(); index < Math.min(count, MOST); index++) {
            EliteMob minion = MobSpawnCompat.create(BossEntities.DRAGON_MINION.get(), level);
            if (minion == null) return;
            float angle = dragon.getYRot() + 100.0F + index * 80.0F;
            Vec3 place = dragon.position().add(Vec3.directionFromRotation(0.0F, angle).scale(11.0D))
                .add(0.0D, Mth.nextDouble(dragon.getRandom(), 2.0D, 5.0D), 0.0D);
            minion.absMoveTo(place.x, place.y, place.z, dragon.getYRot(), 0.0F);
            MobSpawnCompat.finalizeSpawn(level, minion, MobSpawnType.MOB_SUMMONED);
            minion.setTarget(dragon.getTarget());
            level.addFreshEntity(minion);
        }
    }
}
