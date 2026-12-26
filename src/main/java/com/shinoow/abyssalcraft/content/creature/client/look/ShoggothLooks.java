package com.shinoow.abyssalcraft.content.creature.client.look;

import com.shinoow.abyssalcraft.content.creature.shoggoth.Shoggoth;
import com.shinoow.abyssalcraft.content.creature.shoggoth.ShoggothEntities;
import com.shinoow.abyssalcraft.content.creature.shoggoth.ShoggothKind;
import com.shinoow.abyssalcraft.core.config.ACConfig;
import com.shinoow.abyssalcraft.platform.ACRef;
import com.shinoow.abyssalcraft.platform.client.geo.Bones;
import com.shinoow.abyssalcraft.platform.client.geo.CreatureLook;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.List;
import java.util.stream.Stream;

/** The shoggoths, whose skin depends on the dimension they come from. */
final class ShoggothLooks {

    private static final List<ResourceLocation> SKINS = skins("");
    private static final List<ResourceLocation> EYES = skins("_eyes");

    private ShoggothLooks() {}

    static void register(CreatureLooks looks) {
        looks.add(ShoggothEntities.LESSER_SHOGGOTH, shoggoth(0.75F));
        looks.add(ShoggothEntities.SHOGGOTH, shoggoth(1.0F));
        looks.add(ShoggothEntities.GREATER_SHOGGOTH, shoggoth(1.5F));
    }

    private static CreatureLook<Shoggoth> shoggoth(float scale) {
        return CreatureLook.<Shoggoth>of("shoggoth", shoggoth -> SKINS.get(shoggoth.kind().ordinal()))
            .pose(ShoggothLooks::pose)
            .scale(scale)
            .shadow(0.7F * scale)
            .opacity((shoggoth, partialTick) -> shoggoth.kind() == ShoggothKind.SHADOW ? Shade.opacity(shoggoth, partialTick) : 1.0F)
            .eyes(shoggoth -> ACConfig.shoggothGlowingEyes.get() ? EYES.get(shoggoth.kind().ordinal()) : null);
    }

    /** In the order of the kinds. */
    private static List<ResourceLocation> skins(String part) {
        return Stream.of("lesser", "abyssal", "dreaded", "omothol", "shadow")
            .map(kind -> ACRef.id("textures/model/shoggoth/" + kind + "shoggoth" + part + ".png")).toList();
    }

    private static void pose(Bones bones, Shoggoth shoggoth, float partialTick) {
        Motion motion = Motion.of(shoggoth, partialTick);
        float shake = Mth.sin((motion.steps() * 0.4F + 2.0F) * 1.5F) * 0.09F * motion.stride();
        float flap = Mth.sin(motion.age() * 0.2F) * 0.3F;
        float bend = Mth.cos(motion.age() * 0.2F) * -0.4F;

        motion.look(bones, "headJoint");
        mouth(bones, "mouth01", motion.age() * 0.25F);
        mouth(bones, "mouth02", motion.age() * 0.23F);
        mouth(bones, "mouth03", motion.age() * 0.27F);

        float hind = flap * 0.05F + shake * 0.4F;
        whip(bones, "HindTentacle01", "abcde", hind, hind);
        whip(bones, "HindTentacle02", "abc", hind, hind);
        whip(bones, "tail01", "abcd", flap * 0.1F + shake * 0.4F);

        whip(bones, "BackTentacle01", "abc", -flap * 0.2F + shake * 0.5F, flap * 0.2F + shake * 0.5F);
        whip(bones, "BackTentacle02", "ab", -flap * 0.2F + shake * 0.5F, flap * 0.2F + shake * 0.5F);
        for (String side : new String[] {"r", "l"}) {
            bones.turnX(side + "BackTentacle01a", bend * 0.5F);
            bones.turnX(side + "BackTentacle01b", bend * 0.75F);
            bones.turnX(side + "BackTentacle01c", bend);
            bones.turnX(side + "BackTentacle02a", bend * 0.5F);
            bones.turnX(side + "BackTentacle02b", bend * 0.75F);
        }

        whip(bones, "Arm01", "abcd", -flap * 0.1F, flap * 0.1F);
        whip(bones, "BodyTentacle01", "abc", -flap * 0.1F, flap * 0.1F);
        whip(bones, "BodyTentacle02", "abc", -flap * 0.2F + shake, flap * 0.2F + shake);
        whip(bones, "BodyTentacle03", "ab", flap * 0.3F + shake, -flap * 0.3F + shake);

        // Half the swing of an arm, or the tentacles would reach into the ground.
        float swing = motion.swing(0.5F);
        bones.turnX("rArm01a", -swing);
        bones.turnX("lArm01a", swing);
        bones.turnX("rBodyTentacle01a", -swing);
        bones.turnX("lBodyTentacle01a", swing);
        motion.strikeBoth(bones, "rArm01a", "lArm01a");
        motion.strikeBoth(bones, "rBodyTentacle01a", "lBodyTentacle01a");
    }

    private static void mouth(Bones bones, String mouth, float time) {
        bones.turnX(mouth + "Upper", Mth.cos(time) * -0.2F);
        bones.turnX(mouth + "Lower", Mth.cos(time) * 0.4F);
    }

    /** Bends the right and the left tentacle of a pair. */
    private static void whip(Bones bones, String tentacle, String segments, float right, float left) {
        whip(bones, "r" + tentacle, segments, right);
        whip(bones, "l" + tentacle, segments, left);
    }

    /** Turns the segments of a tentacle to the side, each one further than the one it hangs on. */
    private static void whip(Bones bones, String tentacle, String segments, float angle) {
        for (int index = 0; index < segments.length(); index++) {
            bones.turnY(tentacle + segments.charAt(index), angle);
            angle *= 1.5F + index * 0.25F;
        }
    }
}
