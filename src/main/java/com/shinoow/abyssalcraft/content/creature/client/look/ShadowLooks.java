package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.mob.CommonEntities;
import com.shinoow.abyssalcraft.content.creature.mob.ShadowMob;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.ShaderCompat;
import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** The creatures of the shadow. */
final class ShadowLooks {

    private ShadowLooks() {}

    static void register(CreatureLooks looks) {
        looks.add(CommonEntities.SHADOW_CREATURE, shadowCreature());
        looks.add(CommonEntities.SHADOW_MONSTER, shadowMonster());
        looks.add(CommonEntities.SHADOW_BEAST, shadowBeast());
    }

    private static CreatureLook<ShadowMob> shadowCreature() {
        return shadow("shadow_creature", "shadowcreature", (bones, motion) -> {
            motion.look(bones, "Head1");
            motion.swingArms(bones, "RightArm2", "LeftArm2");
            motion.strikeBoth(bones, "RightArm2", "LeftArm2");
            bones.turnY("Tail1", motion.wave(0.15F, 0.0F) * 0.2F);
            bones.turnY("Tail2", motion.wave(0.15F, -0.8F) * 0.3F);
        }).headItem("Head1", 0.0F, 13.5F, -1.5F, 0.75F);
    }

    private static CreatureLook<ShadowMob> shadowMonster() {
        return shadow("shadow_monster", "shadowmonster", (bones, motion) -> {
            motion.look(bones, "Head");
            motion.swingArms(bones, "Rarm1", "Larm1");
            motion.strikeBoth(bones, "Rarm1", "Larm1");
            bones.turnX("Rarm2", -motion.swing(0.1F));
            bones.turnX("Larm2", motion.swing(0.1F));
            bones.turnY("Body3", motion.wave(0.1F, 0.0F) * 0.12F);
        }).headItem("Head", 0.0F, 25.0F, -4.5F, 0.8F);
    }

    private static CreatureLook<ShadowMob> shadowBeast() {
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

    private static CreatureLook<ShadowMob> shadow(String model, String texture, Gait gait) {
        return CreatureLook.<ShadowMob>of(model, skin(texture))
            .pose((bones, creature, partialTick) -> gait.apply(bones, Motion.of(creature, partialTick)))
            .eyes(skin(texture + "_eyes"))
            .opacity(Shade::opacity)
            .shader(ShaderCompat.SHADOW, Shade::opacity)
            .shadow(0.0F);
    }

    @FunctionalInterface
    private interface Gait {
        void apply(Bones bones, Motion motion);
    }

    private static ResourceLocation skin(String path) {
        return ACRef.id("textures/model/" + path + ".png");
    }
}
