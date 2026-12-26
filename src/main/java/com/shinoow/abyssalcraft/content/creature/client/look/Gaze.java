package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.move.Performer;
import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import net.minecraft.world.entity.LivingEntity;

/** The look of creatures whose moves need their heads. */
final class Gaze {

    /** So many ticks a creature takes to look straight ahead when it begins a move. */
    private static final float COMPOSURE = 4.0F;

    private Gaze() {}

    /** Turns a head to whatever the creature sees, except in a move and in death. */
    static <T extends LivingEntity & Performer> void follow(Bones bones, String head, T creature, float partialTick) {
        if (!creature.isAlive()) return;
        float free = creature.moves().current() == null ? 1.0F
            : Math.max(0.0F, 1.0F - creature.moves().time(partialTick) / COMPOSURE);
        Motion motion = Motion.of(creature, partialTick);
        bones.turn(head, motion.headPitch() * free, motion.headYaw() * free, 0.0F);
    }
}
