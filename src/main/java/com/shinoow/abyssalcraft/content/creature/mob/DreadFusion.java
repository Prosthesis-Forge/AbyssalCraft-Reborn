package com.shinoow.abyssalcraft.content.creature.mob;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.content.creature.move.Reach;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Several dread spawn on their way to become one. They gather around the first of them, melt into a heap, and something
 * larger rises from it. Whoever hurts one of them or gets it away from the heap stops that.
 */
final class DreadFusion {

    static final String MERGE = "misc.merge";
    static final int MELTING_TICKS = 60;
    static final int PARTS = 5;
    /** How many ticks they wait for those who do not find the way. */
    private static final int PATIENCE = 200;
    private static final double TOUCHING = 1.0D;
    private static final double TORN_OFF = 1.8D;

    private final List<DreadSpawn> parts = new ArrayList<>();
    private final DreadSpawn core;
    private final EntityType<DreadSpawn> result;
    private int time;
    private boolean melting;

    DreadFusion(DreadSpawn core, List<DreadSpawn> others, EntityType<DreadSpawn> result) {
        this.core = core;
        this.result = result;
        parts.add(core);
        parts.addAll(others);
        parts.forEach(part -> part.join(this));
    }

    DreadSpawn core() {
        return core;
    }

    boolean isMelting() {
        return melting;
    }

    /** Runs in every tick of each of them. */
    void tick(DreadSpawn part) {
        if (!core.isAlive() || melting && Reach.gap(core, part) > TORN_OFF) stop();
        else if (part == core) lead();
        else if (melting) sink(part);
    }

    private void lead() {
        time++;
        if (parts.stream().anyMatch(part -> !part.isAlive()) || !melting && time > PATIENCE) stop();
        else if (melting) throb();
        else if (parts.stream().allMatch(part -> Reach.gap(core, part) <= TOUCHING && part.moves().current() == null)) melt();
    }

    private void melt() {
        melting = true;
        time = 0;
        parts.forEach(part -> part.moves().start(MERGE));
        Blows.sound(core, "entity.slime.squish", 1.2F, 0.5F);
    }

    private void throb() {
        // The heap throbs faster and faster.
        if (time % (time < MELTING_TICKS / 2 ? 10 : 5) == 0) {
            Blows.sound(core, "entity.warden.heartbeat", 1.0F, 0.8F + 0.5F * time / MELTING_TICKS);
            core.shred(core.position().add(0.0D, core.getBbHeight() * 0.5D, 0.0D), 6, core.getBbWidth() * 0.5D);
        }
        if (time < MELTING_TICKS) return;
        for (DreadSpawn part : parts) if (part != core) part.vanish();
        core.riseAs(result);
    }

    /** Pulls a part into the heap. */
    private void sink(DreadSpawn part) {
        Vec3 way = core.position().subtract(part.position()).multiply(1.0D, 0.0D, 1.0D);
        double speed = way.length() > core.getBbWidth() * 0.5D ? 0.12D : 0.0D;
        part.setDeltaMovement(way.x * speed, part.getDeltaMovement().y, way.z * speed);
    }

    void stop() {
        parts.forEach(DreadSpawn::breakOff);
    }
}
