package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.boss.BossEntities;
import com.shinoow.abyssalcraft.content.creature.boss.EliteMob;
import com.shinoow.abyssalcraft.content.creature.mob.AbyssalZombie;
import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.creature.mob.CoraliumSquid;
import com.shinoow.abyssalcraft.content.creature.move.Move;
import com.shinoow.abyssalcraft.content.equipment.client.MonsterArmorVisuals;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import net.minecraft.resources.ResourceLocation;

import java.util.Set;

/** The creatures of the Abyssal Wasteland that coralium has changed. The dragons are elsewhere. */
final class CoralLooks {

    private static final float ZOMBIE_SIZE = 0.9F;
    private static final float SQUID_SIZE = 0.9F;
    /** The lamp of the squid lights up once in so many ticks, and for so many of them. */
    private static final int PULSE = 36;
    private static final int LIGHT = 14;

    private CoralLooks() {}

    static void register(CreatureLooks looks) {
        looks.add(CommonEntities.ABYSSAL_ZOMBIE, abyssalZombie());
        looks.add(CommonEntities.CORALIUM_SQUID, coraliumSquid());
        looks.add(BossEntities.SKELETON_GOLIATH, skeletonGoliath());
    }

    private static CreatureLook<AbyssalZombie> abyssalZombie() {
        return CreatureLook.<AbyssalZombie>of("abyssal_zombie", skin("abyssal_zombie"))
            .animated("abyssal_zombie")
            .eyes(skin("abyssal_zombie_eyes"))
            .pose((bones, zombie, partialTick) -> Gaze.follow(bones, "head", zombie, partialTick))
            .diesUpright()
            .scale((zombie, partialTick) -> zombie.isBaby() ? ZOMBIE_SIZE * 0.5F : ZOMBIE_SIZE)
            .hands("rightItem", "leftItem", -5.5F, 12.5F, 0.0F, 0.95F)
            .headItem("head", 0.0F, 28.0F, -0.5F, 1.0F)
            .armor("abyssal_zombie", Set.of("head"), Set.of("body", "right_arm", "left_arm"),
                Set.of("body", "right_leg", "left_leg"), Set.of("right_leg", "left_leg"),
                MonsterArmorVisuals.of("abyssal_zombie"));
    }

    /** Its club is part of its body, so what it holds is not shown. */
    private static CreatureLook<EliteMob> skeletonGoliath() {
        return CreatureLook.<EliteMob>of("gskeleton", skin("elite/skeletongoliath"))
            .animated("gskeleton")
            .eyes(skin("elite/skeletongoliath_eyes"))
            .pose((bones, goliath, partialTick) -> Gaze.follow(bones, "head", goliath, partialTick))
            .diesUpright()
            .shadow(1.0F)
            .headItem("head", 0.0F, 70.0F, -3.0F, 1.75F)
            .armor("skeleton_goliath", Set.of("head"), Set.of("chest", "right_arm", "left_arm", "right_fore"),
                Set.of("pelvis", "right_leg", "left_leg"), Set.of("right_shin", "right_foot", "left_shin", "left_foot"),
                MonsterArmorVisuals.of("skeleton_goliath"));
    }

    private static CreatureLook<CoraliumSquid> coraliumSquid() {
        ResourceLocation bright = skin("coraliumsquid_eyes");
        ResourceLocation dim = skin("coraliumsquid_eyes_dim");
        return CreatureLook.<CoraliumSquid>of("coraliumsquid", skin("coraliumsquid"))
            .animated("coraliumsquid")
            .eyes(squid -> isLit(squid) ? bright : dim)
            .pose((bones, squid, partialTick) -> {
                if (squid.isAlive()) bones.turnX("root", Motion.of(squid, partialTick).headPitch());
            })
            .diesUpright()
            .scale(SQUID_SIZE)
            .shadow(0.6F);
    }

    /** The lamp pulses, and burns steadily while the squid attacks. */
    private static boolean isLit(CoraliumSquid squid) {
        if (!squid.isAlive()) return false;
        Move move = squid.moves().current();
        return move != null && !move.isEndless() || (squid.tickCount + squid.getId() * 7) % PULSE < LIGHT;
    }

    private static ResourceLocation skin(String path) {
        return ACRef.id("textures/model/" + path + ".png");
    }
}
