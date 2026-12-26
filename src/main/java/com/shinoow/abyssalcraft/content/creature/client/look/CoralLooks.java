package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.boss.EliteMob;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.equipment.client.MonsterArmorVisuals;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.VanillaSkins;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import net.minecraft.resources.ResourceLocation;

import java.util.Set;

/** The creatures of the Abyssal Wasteland that coralium has changed. The dragons are elsewhere. */
final class CoralLooks {

    private CoralLooks() {}

    static void register(CreatureLooks looks) {
        looks.add(CommonEntities.ABYSSAL_ZOMBIE, VanillaSkins.zombie(skin("abyssal_zombie"), skin("abyssal_zombie_eyes")));
        looks.add(CommonEntities.CORALIUM_SQUID, VanillaSkins.squid(skin("coraliumsquid"), skin("coraliumsquid_eyes")));
        looks.add(BossEntities.SKELETON_GOLIATH, skeletonGoliath());
    }

    private static CreatureLook<EliteMob> skeletonGoliath() {
        return CreatureLook.<EliteMob>of("gskeleton", skin("elite/skeletongoliath"))
            .pose((bones, goliath, partialTick) -> {
                Motion motion = Motion.of(goliath, partialTick);
                motion.look(bones, "head");
                motion.swingArms(bones, "rightarm", "leftarm");
                motion.swingLegs(bones, "rightleg", "leftleg", 1.4F);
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

    private static ResourceLocation skin(String path) {
        return ACRef.id("textures/model/" + path + ".png");
    }
}
