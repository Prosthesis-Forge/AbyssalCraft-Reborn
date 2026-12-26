package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.boss.EliteMob;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.creature.mob.DreadMob;
import com.shinoow.abyssalcraft.content.creature.mob.DreadSpawn;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** The creatures of the dread, up to the guards and the brood of Cha'garoth. */
final class DreadLooks {

    private DreadLooks() {}

    static void register(CreatureLooks looks) {
        looks.add(CommonEntities.DREADLING, dreadling());
        looks.add(CommonEntities.DREAD_SPAWN, dreadSpawn("dread_spawn", 1.0F));
        looks.add(CommonEntities.GREATER_DREAD_SPAWN, dreadSpawn("greater_dread_spawn", 2.0F));
        looks.add(CommonEntities.LESSER_DREADBEAST, lesserDreadbeast());
        looks.add(BossEntities.DREADGUARD, dreadguard());
        looks.add(BossEntities.CHAGAROTH_FIST, fistOfChagaroth());
        looks.add(BossEntities.CHAGAROTH_SPAWN, spawnOfChagaroth());
    }

    private static CreatureLook<DreadMob> dreadling() {
        return CreatureLook.<DreadMob>of("dreadling", skin("dreadling"))
            .pose((bones, dreadling, partialTick) -> {
                Motion motion = Motion.of(dreadling, partialTick);
                motion.look(bones, "head");
                motion.swingArms(bones, "rightarm", "leftarm");
                motion.swingLegs(bones, "rightleg", "leftleg", 1.4F);
                motion.strikeBoth(bones, "rightarm", "leftarm");
            })
            .headItem("head", 0.0F, 18.0F, -7.0F, 1.0F)
            .growth("body", 2.0F, 17.0F, 2.0F, DreadTentacle.CARRIED, dreadling -> true);
    }

    private static CreatureLook<DreadSpawn> dreadSpawn(String skin, float scale) {
        return CreatureLook.<DreadSpawn>of("dread_spawn", skin(skin))
            .pose(DreadLooks::pose)
            .scale(scale)
            .shadow(0.3F * scale)
            .growth("body", 0.0F, 6.5F, -0.5F, DreadTentacle.CARRIED, spawn -> true);
    }

    private static CreatureLook<DreadSpawn> lesserDreadbeast() {
        return CreatureLook.<DreadSpawn>of("lesser_dreadbeast", skin("elite/lesser_dreadbeast"))
            .pose((bones, beast, partialTick) -> crawlOnFourLegs(bones, Motion.of(beast, partialTick)))
            .scale(3.0F)
            .shadow(0.9F)
            .growth("body", 0.0F, 8.5F, 0.0F, DreadTentacle.CARRIED, beast -> true);
    }

    private static CreatureLook<EliteMob> dreadguard() {
        return CreatureLook.<EliteMob>of("dreadguard", skin("elite/dreadguard"))
            .pose((bones, guard, partialTick) -> {
                Motion motion = Motion.of(guard, partialTick);
                motion.look(bones, "head");
                motion.swingArms(bones, "rightArm", "leftArm");
                motion.swingLegs(bones, "rightLeg", "leftLeg", 1.4F);
                motion.strikeBoth(bones, "rightArm", "leftArm");
            })
            .overlay(skin("elite/dreadguard_overlay"))
            .scale(1.5F)
            .growth("body", -2.5F, 22.0F, 2.5F, DreadTentacle.CARRIED, guard -> true);
    }

    private static CreatureLook<EliteMob> fistOfChagaroth() {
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

    private static CreatureLook<EliteMob> spawnOfChagaroth() {
        return CreatureLook.<EliteMob>of("chagarothspawn", skin("spawn_of_chagaroth"))
            .pose((bones, spawn, partialTick) -> crawlOnFourLegs(bones, Motion.of(spawn, partialTick)));
    }

    /** Four legs that stand out to the sides and step in diagonal pairs. */
    private static void crawlOnFourLegs(Bones bones, Motion motion) {
        float step = motion.swing(1.0F);
        bones.turnY("frontleg1", -step);
        bones.turnY("leftleg1", step);
        bones.turnY("rightleg1", -step * 1.4F);
        bones.turnY("backleg1", step * 1.4F);
    }

    private static void pose(Bones bones, DreadSpawn spawn, float partialTick) {
        Motion motion = Motion.of(spawn, partialTick);
        bones.turnY("head", motion.headYaw());
        bones.turnX("jaw", (motion.wave(0.12F, 0.0F) + 1.0F) * 0.06F + Mth.sin(motion.blow() * Mth.PI) * 0.5F);
        bones.turnY("arm", -motion.swing(1.0F));
        bones.turnY("arm1", motion.wave(0.1F, 0.0F) * 4.5F * Motion.DEGREE);
        bones.turnY("arm2", motion.wave(0.1F, -0.8F) * 4.5F * Motion.DEGREE);
        bones.turnZ("thing", motion.swing(1.4F));
        for (int index = 1; index <= 3; index++) {
            String tentacle = "t" + index;
            float angle = motion.wave(0.08F, index * 2.1F) * 6.0F * Motion.DEGREE;
            bones.turnZ(tentacle, angle);
            bones.turnZ(tentacle + "1", angle);
            bones.turnZ(tentacle + "2", angle);
        }
    }

    private static ResourceLocation skin(String path) {
        return ACRef.id("textures/model/" + path + ".png");
    }
}
