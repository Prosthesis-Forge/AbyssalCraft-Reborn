package com.shinoow.abyssalcraft.content.creature.boss;

import com.shinoow.abyssalcraft.content.creature.move.Blows;
import com.shinoow.abyssalcraft.platform.entity.EntityCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/** Lets J'zahar go back to his seat when nobody is left to fight. If there is no way he steps through a gate. */
final class JzaharHomeGoal extends Goal {

    /** He waits so many ticks for somebody to come back. */
    private static final int WAITING = 300;
    private static final int LOST = 300;

    private final JzaharBoss master;
    private int alone;
    private int walking;

    JzaharHomeGoal(JzaharBoss master) {
        this.master = master;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        // Asked every other tick.
        alone = master.getTarget() == null ? alone + 2 : 0;
        return alone >= WAITING && master.home() != null && master.moves().current() == null && !master.isHome();
    }

    @Override
    public boolean canContinueToUse() {
        return master.getTarget() == null && master.moves().current() == null && !master.isHome();
    }

    @Override
    public void start() {
        walking = 0;
    }

    @Override
    public void stop() {
        master.getNavigation().stop();
    }

    @Override
    public void tick() {
        BlockPos home = master.home();
        if (home == null) return;
        // Called every other tick.
        walking += 2;
        if (walking > LOST) {
            walking = 0;
            Blows.sound(master, "entity.enderman.teleport", 2.0F, 0.5F);
            EntityCompat.blink(master, home.getX() + 0.5D, home.getY() + 1.0D, home.getZ() + 0.5D);
        } else if (walking % 20 == 2) {
            master.getNavigation().moveTo(home.getX() + 0.5D, home.getY(), home.getZ() + 0.5D, 1.0D);
        }
    }
}
