package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.boss.EliteMob;
import com.shinoow.abyssalcraft.content.creature.boss.RemnantMob;
import com.shinoow.abyssalcraft.content.creature.boss.RemnantTrades.Profession;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import net.minecraft.resources.ResourceLocation;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/** The people of J'zahar in Omothol. */
final class OmotholLooks {

    private static final Map<Profession, ResourceLocation> REMNANTS = Arrays.stream(Profession.values())
        .collect(Collectors.toMap(profession -> profession, profession -> skin("remnant/" + (profession == Profession.FARMER
            ? "remnant" : "remnant_" + profession.name().toLowerCase(Locale.ROOT)))));

    private OmotholLooks() {}

    static void register(CreatureLooks looks) {
        looks.add(BossEntities.REMNANT, remnant());
        looks.add(BossEntities.GATEKEEPER_MINION, gatekeeperMinion());
    }

    private static CreatureLook<EliteMob> remnant() {
        return CreatureLook.<EliteMob>of("remnant", remnant ->
                REMNANTS.get(((RemnantMob) remnant).getProfession()))
            .pose((bones, remnant, partialTick) -> {
                Motion motion = Motion.of(remnant, partialTick);
                motion.look(bones, "head");
                motion.swingArms(bones, "rightarm", "leftarm");
                motion.swingLegs(bones, "rightLegJoint", "leftLegJoint", 0.7F);
                motion.strikeBoth(bones, "rightarm", "leftarm");
                beard(bones, motion);
                for (String side : new String[] {"right", "left"}) {
                    motion.sway(bones, side + "LegB1", 0.08F, 0.0F, 3.0F, 1.0F);
                    motion.sway(bones, side + "LegB2", 0.08F, 2.0F, 3.0F, 1.0F);
                }
            })
            .headItem("head", 0.0F, 28.0F, -0.5F, 1.15F);
    }

    private static CreatureLook<EliteMob> gatekeeperMinion() {
        return CreatureLook.<EliteMob>of("jzaharminion", skin("elite/gatekeeperminion"))
            .pose((bones, minion, partialTick) -> {
                Motion motion = Motion.of(minion, partialTick);
                motion.look(bones, "head");
                motion.swingArms(bones, "rightarm1", "leftarm1");
                motion.strikeBoth(bones, "rightarm1", "leftarm1");
                beard(bones, motion);
                float step = motion.swing(1.0F);
                crawl(bones, motion, "rltentacle1", step);
                crawl(bones, motion, "rltentacle2", -step);
                crawl(bones, motion, "rltentacle4", step);
                crawl(bones, motion, "lltentacle1", -step);
                crawl(bones, motion, "lltentacle2", step);
                crawl(bones, motion, "lltentacle4", -step);
            })
            .eyes(skin("elite/gatekeeperminion_glowmask"))
            .headItem("head", 0.0F, 39.0F, -1.0F, 1.0F);
    }

    /** The four tentacles on the face of J'zahar's people. */
    private static void beard(Bones bones, Motion motion) {
        for (int index = 1; index <= 4; index++) {
            motion.sway(bones, "tentacle" + index, 0.1F, index * 1.3F, 10.5F, 6.5F);
        }
    }

    private static void crawl(Bones bones, Motion motion, String leg, float step) {
        bones.turnX(leg, step);
        motion.sway(bones, leg, 0.07F, leg.charAt(leg.length() - 1), 3.0F, 3.0F);
    }

    private static ResourceLocation skin(String path) {
        return ACRef.id("textures/model/" + path + ".png");
    }
}
