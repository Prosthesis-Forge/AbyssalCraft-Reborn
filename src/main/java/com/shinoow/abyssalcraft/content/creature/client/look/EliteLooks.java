package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.boss.EliteMob;
import com.shinoow.abyssalcraft.content.creature.boss.RemnantMob;
import com.shinoow.abyssalcraft.content.creature.boss.RemnantTrades.Profession;
import com.shinoow.abyssalcraft.content.equipment.client.MonsterArmorVisuals;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** The elites. */
final class EliteLooks {

    private static final Map<Profession, ResourceLocation> REMNANTS = Arrays.stream(Profession.values())
        .collect(Collectors.toMap(profession -> profession, profession -> skin("remnant/" + (profession == Profession.FARMER
            ? "remnant" : "remnant_" + profession.name().toLowerCase(Locale.ROOT)))));

    private EliteLooks() {}

    static CreatureLook<EliteMob> skeletonGoliath() {
        return CreatureLook.<EliteMob>of("gskeleton", skin("elite/skeletongoliath"))
            .pose((bones, goliath, partialTick) -> {
                Motion motion = Motion.of(goliath, partialTick);
                biped(bones, motion, "rightarm", "leftarm", "rightleg", "leftleg", 1.4F);
                motion.strikeRight(bones, "rightarm");
            })
            .scale(1.5F)
            .shadow(0.8F)
            .hands("rightarm", "leftarm", -9.0F, 20.0F, 0.0F, 0.9F)
            .headItem("head", 0.0F, 42.0F, -2.5F, 1.4F)
            .armor("skeleton_goliath", Set.of("head"), Set.of("spine", "rightarm", "leftarm"),
                Set.of("spine", "rightleg", "leftleg"), Set.of("rightleg", "leftleg"),
                MonsterArmorVisuals.of("skeleton_goliath"));
    }

    static CreatureLook<EliteMob> remnant() {
        return CreatureLook.<EliteMob>of("remnant", remnant ->
                REMNANTS.get(((RemnantMob) remnant).getProfession()))
            .pose((bones, remnant, partialTick) -> {
                Motion motion = Motion.of(remnant, partialTick);
                biped(bones, motion, "rightarm", "leftarm", "rightLegJoint", "leftLegJoint", 0.7F);
                motion.strikeBoth(bones, "rightarm", "leftarm");
                beard(bones, motion);
                for (String side : new String[] {"right", "left"}) {
                    motion.sway(bones, side + "LegB1", 0.08F, 0.0F, 3.0F, 1.0F);
                    motion.sway(bones, side + "LegB2", 0.08F, 2.0F, 3.0F, 1.0F);
                }
            })
            .headItem("head", 0.0F, 28.0F, -0.5F, 1.15F);
    }

    static CreatureLook<EliteMob> gatekeeperMinion() {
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

    static CreatureLook<EliteMob> darkOffspring() {
        return CreatureLook.<EliteMob>of("shuboffspring", skin("shub_offspring"))
            .pose(EliteLooks::darkOffspring)
            .eyes(skin("shub_offspring_glowmask"))
            .shadow(1.0F);
    }

    static CreatureLook<EliteMob> dreadguard() {
        return CreatureLook.<EliteMob>of("dreadguard", skin("elite/dreadguard"))
            .pose((bones, guard, partialTick) -> {
                Motion motion = Motion.of(guard, partialTick);
                biped(bones, motion, "rightArm", "leftArm", "rightLeg", "leftLeg", 1.4F);
                motion.strikeBoth(bones, "rightArm", "leftArm");
            })
            .overlay(skin("elite/dreadguard_overlay"))
            .scale(1.5F)
            .growth("body", -2.5F, 22.0F, 2.5F, DreadTentacle.CARRIED, guard -> true);
    }

    static CreatureLook<EliteMob> fistOfChagaroth() {
        return CreatureLook.<EliteMob>of("chagarothfist", skin("chagarothfist"))
            .pose((bones, fist, partialTick) -> {
                Motion motion = Motion.of(fist, partialTick);
                bones.turn("eye", Mth.clamp(motion.headPitch(), -0.35F, 0.35F),
                    Mth.clamp(motion.headYaw(), -0.35F, 0.35F), 0.0F);
                float grip = Mth.sin(motion.blow() * Mth.PI);
                bones.turnX("arm1", grip * 0.5F);
                for (int index = 1; index <= 4; index++) {
                    bones.turnX("finger" + index, motion.wave(0.08F, index) * 0.1F + grip * 0.5F);
                    bones.turnX("finger" + index + "2", motion.wave(0.08F, index - 0.5F) * 0.15F + grip * 0.8F);
                }
            });
    }

    static CreatureLook<EliteMob> spawnOfChagaroth() {
        return CreatureLook.<EliteMob>of("chagarothspawn", skin("spawn_of_chagaroth"))
            .pose((bones, spawn, partialTick) -> crawlOnFourLegs(bones, Motion.of(spawn, partialTick)));
    }

    /** Four legs that stand out to the sides and step in diagonal pairs. */
    static void crawlOnFourLegs(Bones bones, Motion motion) {
        float step = motion.swing(1.0F);
        bones.turnY("frontleg1", -step);
        bones.turnY("leftleg1", step);
        bones.turnY("rightleg1", -step * 1.4F);
        bones.turnY("backleg1", step * 1.4F);
    }

    private static void biped(Bones bones, Motion motion, String rightArm, String leftArm, String rightLeg,
                              String leftLeg, float legs) {
        motion.look(bones, "head");
        motion.swingArms(bones, rightArm, leftArm);
        motion.swingLegs(bones, rightLeg, leftLeg, legs);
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

    /** Three legs, a third of a step apart. Each one is lifted while it moves forwards. */
    private static void darkOffspring(Bones bones, EliteMob offspring, float partialTick) {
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
