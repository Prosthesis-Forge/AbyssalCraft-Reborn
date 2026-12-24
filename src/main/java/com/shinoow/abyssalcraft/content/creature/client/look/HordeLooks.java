package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.mob.DreadMob;
import com.shinoow.abyssalcraft.content.creature.mob.DreadSpawn;
import com.shinoow.abyssalcraft.content.creature.mob.Golem;
import com.shinoow.abyssalcraft.content.creature.mob.ShadowMob;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** The common creatures of the dread and of the shadow, and the golems. */
final class HordeLooks {

    private HordeLooks() {}

    static CreatureLook<DreadMob> dreadling() {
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

    static CreatureLook<DreadSpawn> dreadSpawn(String skin, float scale) {
        return CreatureLook.<DreadSpawn>of("dread_spawn", skin(skin))
            .pose(HordeLooks::dreadSpawn)
            .scale(scale)
            .shadow(0.3F * scale)
            .growth("body", 0.0F, 6.5F, -0.5F, DreadTentacle.CARRIED, spawn -> true);
    }

    static CreatureLook<DreadSpawn> lesserDreadbeast() {
        return CreatureLook.<DreadSpawn>of("lesser_dreadbeast", skin("elite/lesser_dreadbeast"))
            .pose((bones, beast, partialTick) ->
                EliteLooks.crawlOnFourLegs(bones, Motion.of(beast, partialTick)))
            .scale(3.0F)
            .shadow(0.9F)
            .growth("body", 0.0F, 8.5F, 0.0F, DreadTentacle.CARRIED, beast -> true);
    }

    static CreatureLook<ShadowMob> shadowCreature() {
        return shadow("shadow_creature", "shadowcreature", (bones, motion) -> {
            motion.look(bones, "Head1");
            motion.swingArms(bones, "RightArm2", "LeftArm2");
            motion.strikeBoth(bones, "RightArm2", "LeftArm2");
            bones.turnY("Tail1", motion.wave(0.15F, 0.0F) * 0.2F);
            bones.turnY("Tail2", motion.wave(0.15F, -0.8F) * 0.3F);
        }).headItem("Head1", 0.0F, 13.5F, -1.5F, 0.75F);
    }

    static CreatureLook<ShadowMob> shadowMonster() {
        return shadow("shadow_monster", "shadowmonster", (bones, motion) -> {
            motion.look(bones, "Head");
            motion.swingArms(bones, "Rarm1", "Larm1");
            motion.strikeBoth(bones, "Rarm1", "Larm1");
            bones.turnX("Rarm2", -motion.swing(0.1F));
            bones.turnX("Larm2", motion.swing(0.1F));
            bones.turnY("Body3", motion.wave(0.1F, 0.0F) * 0.12F);
        }).headItem("Head", 0.0F, 25.0F, -4.5F, 0.8F);
    }

    static CreatureLook<ShadowMob> shadowBeast() {
        return shadow("shadow_beast", "elite/shadowbeast", (bones, motion) -> {
            motion.look(bones, "head");
            // A large beast takes slow steps.
            float step = Mth.cos(motion.steps() * 0.3331F) * motion.stride();
            bones.turnX("rightleg", step * 0.7F);
            bones.turnX("leftleg", -step * 0.7F);
            float raise = Mth.sin(motion.blow() * Mth.PI);
            float follow = Mth.sin((1.0F - (1.0F - motion.blow()) * (1.0F - motion.blow())) * Mth.PI);
            float reach = follow * 0.4F - raise * 1.2F;
            float hang = motion.wave(0.067F, 0.0F) * 0.05F;
            float spread = (motion.wave(0.09F, Mth.HALF_PI) + 1.0F) * 0.05F;
            bones.turn("rarm1", reach - step * 0.4F + hang, raise * 0.6F, spread);
            bones.turn("larm1", reach + step * 0.4F - hang, raise * -0.6F, -spread);
        }).headItem("head", 0.0F, 35.0F, -13.0F, 1.25F);
    }

    static <T extends Golem> CreatureLook<T> golem(String name) {
        return CreatureLook.<T>of(name, skin(name))
            .animated(name)
            .pose((bones, golem, partialTick) -> Motion.of(golem, partialTick).look(bones, "head"))
            .shadow(0.7F);
    }

    private static CreatureLook<ShadowMob> shadow(String model, String texture, Gait gait) {
        return CreatureLook.<ShadowMob>of(model, skin(texture))
            .pose((bones, creature, partialTick) -> gait.apply(bones, Motion.of(creature, partialTick)))
            .eyes(skin(texture + "_eyes"))
            .opacity(Shade::opacity)
            .shadow(0.0F);
    }

    private static void dreadSpawn(Bones bones, DreadSpawn spawn, float partialTick) {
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

    @FunctionalInterface
    private interface Gait {
        void apply(Bones bones, Motion motion);
    }
}
