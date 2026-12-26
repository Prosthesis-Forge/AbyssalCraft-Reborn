package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.boss.EliteMob;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** The dark offspring of Shub-Niggurath. */
final class OffspringLooks {

    private OffspringLooks() {}

    static void register(CreatureLooks looks) {
        looks.add(BossEntities.SHUB_OFFSPRING, darkOffspring());
    }

    private static CreatureLook<EliteMob> darkOffspring() {
        return CreatureLook.<EliteMob>of("shuboffspring", skin("shub_offspring"))
            .pose(OffspringLooks::pose)
            .eyes(skin("shub_offspring_glowmask"))
            .shadow(1.0F);
    }

    /** Three legs, a third of a step apart. Each one is lifted while it moves forwards. */
    private static void pose(Bones bones, EliteMob offspring, float partialTick) {
        Motion motion = Motion.of(offspring, partialTick);
        motion.look(bones, "headJoint");
        String[] legs = {"rLeg01a", "lLeg02a", "lLeg01a"};
        for (int index = 0; index < legs.length; index++) {
            float step = motion.steps() * 0.6662F + index * Mth.TWO_PI / 3.0F;
            bones.turn(legs[index], -Math.max(Mth.sin(step), 0.0F) * 0.5F * motion.stride(),
                Mth.cos(step) * 0.6F * motion.stride(), 0.0F);
        }
        for (int index = 1; index <= 3; index++) {
            for (String side : new String[] {"r", "l"}) {
                String spike = side + "spike0" + index;
                float offset = index * 1.4F + (side.equals("r") ? 0.0F : 0.7F);
                bones.turnY(spike + "a", motion.wave(0.12F, offset) * 0.12F);
                bones.turnX(spike + "b", motion.wave(0.12F, offset - 0.8F) * 0.15F);
            }
        }
    }

    private static ResourceLocation skin(String path) {
        return ACRef.id("textures/model/" + path + ".png");
    }
}
