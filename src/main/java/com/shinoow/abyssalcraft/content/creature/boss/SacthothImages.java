package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Body;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import com.shinoow.abyssalcraft.platform.entity.MobSpawnCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Sacthoth and his false images in the last phase: they stand around their victim, and only one of them is he. */
final class SacthothImages {

    /** Him included. */
    private static final int FIGURES = 4;
    private static final double RING = 5.5D;
    /** After so many blows against the true one he is found out. */
    private static final int BLOWS = 3;
    /** In ticks: how long they stay at most, and how long he waits before he splits again. */
    private static final int LASTING = 700;
    private static final int PAUSE = 500;

    private final SacthothBoss boss;
    private final List<SacthothImage> images = new ArrayList<>();
    private int blows;
    private int ends;
    private int next;

    SacthothImages(SacthothBoss boss) {
        this.boss = boss;
    }

    boolean areThere() {
        return !images.isEmpty();
    }

    boolean mayAppear() {
        return images.isEmpty() && boss.tickCount >= next;
    }

    /** Lets all of them rise around the victim at once, him at one of the places. */
    void scatter() {
        next = boss.tickCount + PAUSE;
        blows = 0;
        ends = boss.tickCount + LASTING;
        if (!(boss.level() instanceof ServerLevel level)) return;
        LivingEntity victim = boss.getTarget();
        Vec3 middle = victim == null ? boss.position() : victim.position();
        float turn = boss.getRandom().nextFloat() * 360.0F;
        int his = boss.getRandom().nextInt(FIGURES);
        for (int index = 0; index < FIGURES; index++) {
            Vec3 place = place(middle, turn + index * 360.0F / FIGURES);
            if (index == his) {
                if (place != null) EntityCompat.blink(boss, place.x, place.y, place.z);
                if (victim != null) Body.turn(boss, victim, 180.0F);
            } else if (place != null) {
                images.add(image(level, place, victim));
            }
        }
        boss.moves().start(SacthothBlade.EMERGE);
        Blows.sound(boss, "entity.illusioner.prepare_mirror", 2.0F, 0.5F);
    }

    private SacthothImage image(ServerLevel level, Vec3 place, @Nullable LivingEntity victim) {
        SacthothImage image = MobSpawnCompat.create(BossEntities.SACTHOTH_IMAGE.get(), level);
        image.absMoveTo(place.x, place.y, place.z, boss.getYRot(), 0.0F);
        image.belongTo(boss);
        level.addFreshEntity(image);
        image.setTarget(victim);
        if (victim != null) Body.turn(image, victim, 180.0F);
        image.moves().start(SacthothBlade.EMERGE);
        return image;
    }

    /** The farthest place in a direction where there is room, or null. */
    @Nullable
    private Vec3 place(Vec3 middle, float turn) {
        for (double distance = RING; distance > 1.5D; distance--) {
            Vec3 place = Reach.onGround(boss.level(), middle.add(Vec3.directionFromRotation(0.0F, turn).scale(distance)));
            if (SacthothBlade.hasRoom(boss, place)) return place;
        }
        return null;
    }

    /** Somebody has hurt the true one. */
    void countBlow() {
        if (areThere()) blows++;
    }

    void tick() {
        if (images.isEmpty()) return;
        images.removeIf(SacthothImage::isRemoved);
        boolean foundOut = images.isEmpty() || blows >= BLOWS;
        if (!foundOut && boss.tickCount < ends) return;
        images.forEach(SacthothImage::burst);
        images.clear();
        next = boss.tickCount + PAUSE;
        if (foundOut) boss.moves().start(SacthothBoss.STUN);
    }
}
