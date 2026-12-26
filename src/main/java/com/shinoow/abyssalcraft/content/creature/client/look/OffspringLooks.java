package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.boss.EliteMob;
import com.shinoow.abyssalcraft.content.creature.move.RestGoal;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** The dark offspring of Shub-Niggurath: a dead tree whose knots are eyes. */
final class OffspringLooks {

    private static final int EYES = 6;
    /** How far the lids of the knots stand open in the animations, in radians. */
    private static final float OPEN = 116.0F * Mth.DEG_TO_RAD;
    /** The share of the time in which an eye blinks. */
    private static final float BLINK = 0.06F;

    private OffspringLooks() {}

    static void register(CreatureLooks looks) {
        looks.add(BossEntities.SHUB_OFFSPRING, darkOffspring());
    }

    private static CreatureLook<EliteMob> darkOffspring() {
        return CreatureLook.<EliteMob>of("shuboffspring", skin("shub_offspring"))
            .animated("shuboffspring")
            .pose(OffspringLooks::pose)
            .diesUpright()
            .eyes(skin("shub_offspring_glowmask"))
            .shadow(1.0F);
    }

    /** Turns the skull to whom it looks at, and lets the knots blink one by one. A resting one does neither. */
    private static void pose(Bones bones, EliteMob offspring, float partialTick) {
        if (offspring.moves().is(RestGoal.REST) || offspring.moves().is(RestGoal.RISE) || offspring.isDeadOrDying()) return;
        Motion motion = Motion.of(offspring, partialTick);
        motion.look(bones, "headJoint");
        for (int eye = 1; eye <= EYES; eye++) {
            float time = Mth.frac(motion.age() / (70.0F + eye * 17.0F) + eye * 0.37F + motion.phase() * 0.1F);
            if (time >= BLINK) continue;
            float shut = OPEN * Mth.sin(time / BLINK * Mth.PI);
            bones.turnX("upper" + eye, shut);
            bones.turnX("lower" + eye, -shut);
        }
    }

    private static ResourceLocation skin(String path) {
        return ACRef.id("textures/model/" + path + ".png");
    }
}
